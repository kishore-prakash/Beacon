package kishore.beacon.data

import kishore.beacon.domain.Alert
import kishore.beacon.domain.Severity
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
internal data class PushAlert(
    val id: String,
    val title: String,
    val area: String,
    val latitude: Double,
    val longitude: Double,
    val severity: Severity,
    val issued: String,
    val summary: String,
    val update: String,
) {
    fun toAlert() = Alert("push.$id", title, area, latitude, longitude, severity, issued, summary, update)

    companion object {
        private val identifier = Regex("[A-Za-z0-9_-]{1,64}")
        private val json = Json { ignoreUnknownKeys = true }

        fun parse(payload: String): PushAlert? {
            if (payload.length > 4096) return null
            val message = try {
                json.decodeFromString<PushAlert>(payload)
            } catch (_: SerializationException) {
                return null
            }
            return message.takeIf {
                identifier.matches(it.id) && it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0 &&
                    listOf(it.title, it.area, it.issued, it.summary, it.update).none(String::isBlank)
            }
        }
    }
}
