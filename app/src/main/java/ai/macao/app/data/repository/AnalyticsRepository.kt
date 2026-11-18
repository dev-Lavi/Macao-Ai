package ai.macao.app.data.repository

import ai.macao.app.data.network.AnalyticsResponse
import ai.macao.app.data.network.MacaoApiClient
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository providing Daily Streak, Progress, and Fluency Score analytics.
 */
class AnalyticsRepository {

    suspend fun getAnalyticsSummary(languageCode: String? = null): Result<AnalyticsResponse> =
        withContext(Dispatchers.IO) {
            try {
                val tzOffset = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / -60000
                val response = MacaoApiClient.apiService.getAnalyticsSummary(languageCode, tzOffset)
                if (response.success && response.data != null) {
                    val sanitizedData = AnalyticsSanitizer.sanitize(response.data)
                    Result.success(sanitizedData)
                } else {
                    Result.failure(Exception(response.error?.message ?: "Failed to fetch analytics summary."))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
