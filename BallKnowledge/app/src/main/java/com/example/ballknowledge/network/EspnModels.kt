package com.example.ballknowledge.network

import com.google.gson.annotations.SerializedName

data class ScoreboardResponse(
    @SerializedName("events") val events: List<Event>
)

data class Event(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("shortName") val shortName: String,
    @SerializedName("date") val date: String,
    @SerializedName("competitions") val competitions: List<Competition>
)

data class Competition(
    @SerializedName("status") val status: Status,
    @SerializedName("competitors") val competitors: List<Competitor>
)

data class Status(
    @SerializedName("type") val type: StatusType,
    @SerializedName("period") val period: Int,
    @SerializedName("clock") val clock: Double?
)

data class StatusType(
    @SerializedName("shortDetail") val shortDetail: String,
    @SerializedName("state") val state: String // e.g. "pre", "in", "post"
)

data class Competitor(
    @SerializedName("id") val id: String,
    @SerializedName("homeAway") val homeAway: String,
    @SerializedName("score") val score: String?,
    @SerializedName("winner") val winner: Boolean?,
    @SerializedName("team") val team: ApiTeam,
    @SerializedName("leaders") val leaders: List<ApiLeaderCategory>?
)

data class ApiLeaderCategory(
    @SerializedName("name") val name: String,          // "points", "rebounds", "assists"
    @SerializedName("leaders") val leaders: List<ApiLeader>
)

data class ApiLeader(
    @SerializedName("displayValue") val displayValue: String,
    @SerializedName("value") val value: Float,
    @SerializedName("athlete") val athlete: ApiAthlete?
)

data class ApiAthlete(
    @SerializedName("id") val id: String?,
    @SerializedName("displayName") val displayName: String?,
    @SerializedName("headshot") val headshot: String?,   // scoreboard = plain URL
    @SerializedName("jersey") val jersey: String?,
    @SerializedName("position") val position: ApiPosition?
)

data class ApiHeadshot(
    @SerializedName("href") val href: String?,
    @SerializedName("alt") val alt: String?
)

data class ApiPosition(
    @SerializedName("abbreviation") val abbreviation: String?
)

// Separate model for the /summary boxscore endpoint where headshot is a nested object
data class BoxscoreAthlete(
    @SerializedName("id") val id: String?,
    @SerializedName("displayName") val displayName: String?,
    @SerializedName("headshot") val headshot: ApiHeadshot?,   // summary = {href, alt}
    @SerializedName("jersey") val jersey: String?,
    @SerializedName("position") val position: ApiPosition?
)

data class ApiTeam(
    @SerializedName("id") val id: String?,
    @SerializedName("abbreviation") val abbreviation: String?,
    @SerializedName("displayName") val displayName: String?,
    @SerializedName("shortDisplayName") val shortDisplayName: String?,
    @SerializedName("logo") val logo: String?,
    @SerializedName("color") val color: String?
)

data class GameSummaryResponse(
    @SerializedName("boxscore") val boxscore: Boxscore?
)

data class Boxscore(
    @SerializedName("players") val players: List<BoxscorePlayerTeam>?
)

data class BoxscorePlayerTeam(
    @SerializedName("team") val team: ApiTeam?,
    @SerializedName("statistics") val statistics: List<BoxscoreStatistics>?
)

data class BoxscoreStatistics(
    @SerializedName("athletes") val athletes: List<BoxscoreAthleteContainer>?
)

data class BoxscoreAthleteContainer(
    @SerializedName("starter") val starter: Boolean?,
    @SerializedName("athlete") val athlete: BoxscoreAthlete?
)
