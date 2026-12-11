package com.example.data.persistence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.fashion.FitPreferences
import com.example.data.fashion.PreferredFit
import com.example.data.i18n.AppLanguage
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.slickoDataStore: DataStore<Preferences> by preferencesDataStore(name = "slicko_prefs")

data class PersistedSettings(
    val isDarkMode: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val isAuthenticated: Boolean = false,
    val authToken: String = "",
    val selectedPinCode: String = "560041",
    val selectedCity: String = "Bengaluru",
    val useOfflineFallback: Boolean = true,
    val userProfile: UserProfile = UserProfile(),
    val wishlistSlugs: Set<String>? = null,
    val recentSearches: List<String> = listOf("Nike Air Force 1", "boAt Airdopes", "Sneakers", "Terracotta Shirt"),
    val appLanguage: AppLanguage = AppLanguage.EN,
    val isLiteMode: Boolean = false,
    val fitPreferences: FitPreferences = FitPreferences()
)

class SlickoPreferencesStore(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val IS_AUTHENTICATED = booleanPreferencesKey("is_authenticated")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val SELECTED_PIN = stringPreferencesKey("selected_pin")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val OFFLINE_FALLBACK = booleanPreferencesKey("offline_fallback")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val WISHLIST_CSV = stringPreferencesKey("wishlist_csv")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val LITE_MODE = booleanPreferencesKey("lite_mode")
        val FIT_HEIGHT_CM = intPreferencesKey("fit_height_cm")
        val FIT_WEIGHT_KG = intPreferencesKey("fit_weight_kg")
        val FIT_PREFERRED = stringPreferencesKey("fit_preferred")
    }

    val settingsFlow: Flow<PersistedSettings> = context.slickoDataStore.data.map { prefs ->
        val wishlistRaw = prefs[Keys.WISHLIST_CSV]
        val wishlist = wishlistRaw?.split(",")?.filter { it.isNotBlank() }?.toSet()
        val recentRaw = prefs[Keys.RECENT_SEARCHES]
        val recents = if (recentRaw.isNullOrBlank()) {
            listOf("Nike Air Force 1", "boAt Airdopes", "Sneakers", "Terracotta Shirt")
        } else {
            recentRaw.split("|").filter { it.isNotBlank() }
        }
        val fitPrefEnum = PreferredFit.entries.firstOrNull { it.name == prefs[Keys.FIT_PREFERRED] } ?: PreferredFit.REGULAR
        val savedToken = prefs[Keys.AUTH_TOKEN].orEmpty()
        val savedName = prefs[Keys.USER_NAME].orEmpty()
        val savedEmail = prefs[Keys.USER_EMAIL].orEmpty()
        // Never restore legacy demo sessions as authenticated
        val isLegacyDemo = savedToken.startsWith("demo_jwt_")
        val isAuth = (prefs[Keys.IS_AUTHENTICATED] ?: false) && !isLegacyDemo && savedName.isNotBlank()

        PersistedSettings(
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            hasCompletedOnboarding = (prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: false) && !isLegacyDemo,
            isAuthenticated = isAuth,
            authToken = if (isAuth) savedToken else "",
            selectedPinCode = prefs[Keys.SELECTED_PIN] ?: "560041",
            selectedCity = prefs[Keys.SELECTED_CITY] ?: "Bengaluru",
            useOfflineFallback = prefs[Keys.OFFLINE_FALLBACK] ?: true,
            userProfile = if (isAuth) {
                UserProfile(
                    name = savedName,
                    email = savedEmail,
                    phone = prefs[Keys.USER_PHONE].orEmpty()
                )
            } else {
                UserProfile()
            },
            wishlistSlugs = wishlist,
            recentSearches = recents,
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]),
            isLiteMode = prefs[Keys.LITE_MODE] ?: false,
            fitPreferences = FitPreferences(
                heightCm = prefs[Keys.FIT_HEIGHT_CM] ?: 170,
                weightKg = prefs[Keys.FIT_WEIGHT_KG] ?: 66,
                preferredFit = fitPrefEnum
            )
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.slickoDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.slickoDataStore.edit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun setOfflineFallback(enabled: Boolean) {
        context.slickoDataStore.edit { it[Keys.OFFLINE_FALLBACK] = enabled }
    }

    suspend fun setSelectedPin(pin: String, city: String) {
        context.slickoDataStore.edit {
            it[Keys.SELECTED_PIN] = pin
            it[Keys.SELECTED_CITY] = city
        }
    }

    suspend fun setAuthenticated(authenticated: Boolean, token: String) {
        context.slickoDataStore.edit {
            it[Keys.IS_AUTHENTICATED] = authenticated
            it[Keys.AUTH_TOKEN] = token
        }
    }

    suspend fun updateProfile(profile: UserProfile) {
        context.slickoDataStore.edit {
            it[Keys.USER_NAME] = profile.name
            it[Keys.USER_EMAIL] = profile.email
            it[Keys.USER_PHONE] = profile.phone
        }
    }

    suspend fun saveWishlist(slugs: Set<String>) {
        context.slickoDataStore.edit {
            it[Keys.WISHLIST_CSV] = slugs.joinToString(",")
        }
    }

    suspend fun saveRecentSearches(queries: List<String>) {
        context.slickoDataStore.edit {
            it[Keys.RECENT_SEARCHES] = queries.take(8).joinToString("|")
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.slickoDataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setLiteMode(enabled: Boolean) {
        context.slickoDataStore.edit { it[Keys.LITE_MODE] = enabled }
    }

    suspend fun setFitPreferences(prefs: FitPreferences) {
        context.slickoDataStore.edit {
            it[Keys.FIT_HEIGHT_CM] = prefs.heightCm
            it[Keys.FIT_WEIGHT_KG] = prefs.weightKg
            it[Keys.FIT_PREFERRED] = prefs.preferredFit.name
        }
    }
}
