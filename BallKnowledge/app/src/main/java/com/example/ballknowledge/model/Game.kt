package com.example.ballknowledge.model

data class Team(
    val id: Int,
    val name: String,
    val alias: String, // e.g. "LAL", "GSW"
    val logoUrl: String = "",
    val color: String = "000000"
)

data class PlayerLeader(
    val name: String,          // e.g. "Jaylen Brown"
    val headshotUrl: String,
    val statLine: String,      // e.g. "32 PTS"
    val statValue: Float,
    val teamAlias: String
)

data class GameLeaders(
    val points: PlayerLeader?,
    val rebounds: PlayerLeader?,
    val assists: PlayerLeader?
)

data class Starter(
    val name: String,
    val position: String,
    val headshotUrl: String,
    val jersey: String
)

data class Game(
    val id: Int,
    val eventId: String = "",  // raw ESPN event ID for API calls
    val homeTeam: Team,
    val awayTeam: Team,
    val homeScore: Int,
    val awayScore: Int,
    val status: String,
    val isLive: Boolean = false,
    val date: String = "",
    val time: String = "",
    val rawDate: Long = 0L,
    val homeLeaders: GameLeaders? = null,
    val awayLeaders: GameLeaders? = null,
    val homeStarters: List<Starter>? = null,
    val awayStarters: List<Starter>? = null,
    val homeBench: List<Starter>? = null,
    val awayBench: List<Starter>? = null
)

object MockData {
    val games = emptyList<Game>()
}
