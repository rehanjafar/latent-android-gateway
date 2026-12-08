package study.focus.core

// This contract describes UI-visible availability, not Latent's actual API.
enum class SocialCapability { ACCOUNT_SIGN_IN, SELF_PROFILE, FRIENDS, SHARED_ACTIVITY, SESSION_WRITE, MEDIA, MESSAGES, NOTIFICATIONS, STATS, LEADERBOARDS, SYNC }

sealed interface IntegrationAvailability {
    data class Unavailable(val reason: String) : IntegrationAvailability
}

interface IntegrationBoundary {
    fun availability(capability: SocialCapability): IntegrationAvailability
}

object DisconnectedIntegration : IntegrationBoundary {
    override fun availability(capability: SocialCapability): IntegrationAvailability =
        IntegrationAvailability.Unavailable("No authorized Latent connection is configured.")
}
