package ai.macao.app.data.network

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Objects for GET /api/v1/leaderboard
 */

data class LeaderboardResponse(
    @SerializedName("timeframe")
    val timeframe: String = "today",

    @SerializedName("topThree")
    val topThree: List<LeaderboardUserItem> = emptyList(),

    @SerializedName("leaderboard")
    val leaderboard: List<LeaderboardUserItem> = emptyList(),

    @SerializedName("currentUser")
    val currentUser: LeaderboardUserItem? = null,
)

data class LeaderboardUserItem(
    @SerializedName("userId")
    val userId: String = "",

    @SerializedName("rank")
    val rank: Int = 0,

    @SerializedName("displayName")
    val displayName: String = "",

    @SerializedName("photoUrl")
    val photoUrl: String = "",

    @SerializedName("points")
    val points: Int = 0,

    @SerializedName("country")
    val country: String = "US",

    @SerializedName("countryFlag")
    val countryFlag: String = "🇺🇸",

    @SerializedName("rankChange")
    val rankChange: Int = 0,

    @SerializedName("isCurrentUser")
    val isCurrentUser: Boolean = false,
)

enum class LeaderboardTimeframe(val apiKey: String, val label: String) {
    Today("today", "Today"),
    ThisWeek("week", "This week"),
    AllTime("allTime", "All time")
}

