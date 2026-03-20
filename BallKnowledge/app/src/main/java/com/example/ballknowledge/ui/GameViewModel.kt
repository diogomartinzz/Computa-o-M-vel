package com.example.ballknowledge.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballknowledge.model.Game
import com.example.ballknowledge.model.GameLeaders
import com.example.ballknowledge.model.PlayerLeader
import com.example.ballknowledge.model.Team
import com.example.ballknowledge.network.RetrofitInstance
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class GameViewModel : ViewModel() {
    private val _games = MutableStateFlow<List<Game>>(emptyList())
    val games: StateFlow<List<Game>> = _games

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchLiveGames()
    }

    fun fetchLiveGames() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Build date strings for the last 7 days (inclusive of today)
                val today = ZonedDateTime.now(ZoneId.of("UTC"))
                val dateFmt = DateTimeFormatter.ofPattern("yyyyMMdd")
                val dates = (0..6).map { offset ->
                    today.minusDays(offset.toLong()).format(dateFmt)
                }

                // Fetch all dates in parallel
                val deferredResults = dates.map { dateStr ->
                    async {
                        try {
                            RetrofitInstance.api.getScoreboard(dates = dateStr).events
                        } catch (e: Exception) {
                            emptyList()
                        }
                    }
                }
                val allEvents = deferredResults.awaitAll().flatten()

                // Map events to Game objects
                val seenIds = mutableSetOf<String>()
                val displayFmt = DateTimeFormatter.ofPattern("EEE, MMM d")
                val timeFmt = DateTimeFormatter.ofPattern("h:mm a")

                val mappedGames = allEvents
                    .filter { seenIds.add(it.id) } // deduplicate
                    .mapNotNull { event ->
                        val competition = event.competitions.firstOrNull() ?: return@mapNotNull null
                        val home = competition.competitors.find { it.homeAway == "home" }
                        val away = competition.competitors.find { it.homeAway == "away" }

                        var formattedDate = ""
                        var formattedTime = ""
                        var rawDate = 0L
                        try {
                            val zdt = ZonedDateTime.parse(event.date)
                            rawDate = zdt.toInstant().toEpochMilli()
                            val local = zdt.withZoneSameInstant(ZoneId.systemDefault())
                            formattedDate = local.format(displayFmt)
                            formattedTime = local.format(timeFmt)
                        } catch (e: Exception) {
                            formattedDate = event.date
                        }

                        if (home == null || away == null) return@mapNotNull null

                        // Map player leaders from each side
                        fun mapLeaders(competitor: com.example.ballknowledge.network.Competitor): GameLeaders {
                            val leadersMap = competitor.leaders?.associateBy { it.name } ?: emptyMap()
                            fun pick(key: String): PlayerLeader? {
                                val leader = leadersMap[key]?.leaders?.firstOrNull() ?: return null
                                val athlete = leader.athlete ?: return null
                                return PlayerLeader(
                                    name = athlete.displayName ?: "Unknown",
                                    headshotUrl = athlete.headshot ?: "",
                                    statLine = leader.displayValue,
                                    statValue = leader.value,
                                    teamAlias = competitor.team.abbreviation ?: "UNK"
                                )
                            }
                            return GameLeaders(
                                points = pick("points"),
                                rebounds = pick("rebounds"),
                                assists = pick("assists")
                            )
                        }

                        Game(
                            id = event.id.hashCode(),
                            eventId = event.id,
                            homeTeam = Team(
                                id = home.team.id?.hashCode() ?: 0,
                                name = home.team.displayName ?: "Home",
                                alias = home.team.abbreviation ?: "UNK",
                                logoUrl = home.team.logo ?: "",
                                color = home.team.color ?: "000000"
                            ),
                            awayTeam = Team(
                                id = away.team.id?.hashCode() ?: 0,
                                name = away.team.displayName ?: "Away",
                                alias = away.team.abbreviation ?: "UNK",
                                logoUrl = away.team.logo ?: "",
                                color = away.team.color ?: "000000"
                            ),
                            homeScore = home.score?.toIntOrNull() ?: 0,
                            awayScore = away.score?.toIntOrNull() ?: 0,
                            status = competition.status.type.shortDetail,
                            isLive = competition.status.type.state == "in",
                            date = formattedDate,
                            time = formattedTime,
                            rawDate = rawDate,
                            homeLeaders = mapLeaders(home),
                            awayLeaders = mapLeaders(away)
                        )
                    }
                    .sortedByDescending { it.rawDate } // newest games at top

                _games.value = mappedGames
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchGameStarters(eventId: String, gameId: Int) {
        viewModelScope.launch {
            try {
                val summary = RetrofitInstance.api.getGameSummary(eventId)
                val playersData = summary.boxscore?.players ?: return@launch
                if (playersData.size < 2) return@launch

                // ESPN always returns players[0] = away, players[1] = home
                fun extractRoster(teamData: com.example.ballknowledge.network.BoxscorePlayerTeam):
                    Pair<List<com.example.ballknowledge.model.Starter>, List<com.example.ballknowledge.model.Starter>> {
                    val athletes = teamData.statistics?.firstOrNull()?.athletes ?: return Pair(emptyList(), emptyList())
                    fun toStarter(container: com.example.ballknowledge.network.BoxscoreAthleteContainer): com.example.ballknowledge.model.Starter? {
                        val athlete = container.athlete ?: return null
                        return com.example.ballknowledge.model.Starter(
                            name = athlete.displayName ?: "Unknown",
                            position = athlete.position?.abbreviation ?: "?",
                            headshotUrl = athlete.headshot?.href ?: "",
                            jersey = athlete.jersey ?: ""
                        )
                    }
                    val starters = athletes.filter { it.starter == true }.mapNotNull { toStarter(it) }
                    val bench = athletes.filter { it.starter != true }.mapNotNull { toStarter(it) }
                    return Pair(starters, bench)
                }

                val (awayStarters, awayBench) = extractRoster(playersData[0])
                val (homeStarters, homeBench) = extractRoster(playersData[1])

                // Update the single game in our list with its starters
                _games.value = _games.value.map {
                    if (it.id == gameId) {
                        it.copy(
                            homeStarters = homeStarters,
                            awayStarters = awayStarters,
                            homeBench = homeBench,
                            awayBench = awayBench
                        )
                    } else it
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
