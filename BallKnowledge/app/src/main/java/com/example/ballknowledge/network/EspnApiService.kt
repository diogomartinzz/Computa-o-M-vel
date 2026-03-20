package com.example.ballknowledge.network

import retrofit2.http.GET
import retrofit2.http.Query

interface EspnApiService {
    @GET("sports/basketball/nba/scoreboard")
    suspend fun getScoreboard(
        @Query("dates") dates: String? = null
    ): ScoreboardResponse

    @GET("sports/basketball/nba/summary")
    suspend fun getGameSummary(
        @Query("event") eventId: String
    ): GameSummaryResponse
}
