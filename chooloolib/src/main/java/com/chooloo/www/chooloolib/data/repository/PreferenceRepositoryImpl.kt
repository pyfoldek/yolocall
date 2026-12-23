package com.chooloo.www.chooloolib.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.chooloo.www.chooloolib.domain.model.Settings
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class PreferenceRepositoryImpl @Inject constructor(private val dataStore: DataStore<Preferences>) :
    PreferenceRepository {
    override val settings: Flow<Settings> = dataStore.data.map(::read).distinctUntilChanged()

    override suspend fun update(change: (Settings) -> Settings) {
        dataStore.edit { write(it, change(read(it))) }
    }

    private fun read(from: Preferences): Settings {
        val defaults = Settings()
        return Settings(
            defaultPage = from.enum(DEFAULT_PAGE, defaults.defaultPage),
            isGroupRecentsEnabled = from[GROUP_RECENTS] ?: defaults.isGroupRecentsEnabled,
            isDialpadTonesEnabled = from[DIALPAD_TONES] ?: defaults.isDialpadTonesEnabled,
            isDialpadVibrateEnabled = from[DIALPAD_VIBRATE] ?: defaults.isDialpadVibrateEnabled,
            areSwipeActionsEnabled = from[SWIPE_ACTIONS] ?: defaults.areSwipeActionsEnabled,
            themeMode = from.enum(THEME_MODE, defaults.themeMode),
            accent = from.enum(ACCENT, defaults.accent),
            isAmoled = from[AMOLED] ?: defaults.isAmoled,
            density = from.enum(DENSITY, defaults.density),
            corners = from.enum(CORNERS, defaults.corners),
            avatarShape = from.enum(AVATAR_SHAPE, defaults.avatarShape),
            callBackground = from.enum(CALL_BACKGROUND, defaults.callBackground),
            answerStyle = from.enum(ANSWER_STYLE, defaults.answerStyle),
            isFlipToSilenceEnabled = from[FLIP_TO_SILENCE] ?: defaults.isFlipToSilenceEnabled,
            isAppLockEnabled = from[APP_LOCK] ?: defaults.isAppLockEnabled,
            isScreenSecure = from[SCREEN_SECURE] ?: defaults.isScreenSecure,
            isCallerHiddenWhenLocked = from[HIDE_CALLER] ?: defaults.isCallerHiddenWhenLocked,
            historyRetention = from.enum(HISTORY_RETENTION, defaults.historyRetention),
            strangers = from.enum(STRANGERS, defaults.strangers),
            hiddenNumbers = from.enum(HIDDEN_NUMBERS, defaults.hiddenNumbers),
            isRepeatedCallAllowed = from[REPEATED_CALL] ?: defaults.isRepeatedCallAllowed,
            blockedPrefixes = from[BLOCKED_PREFIXES] ?: defaults.blockedPrefixes,
        )
    }

    private fun write(to: MutablePreferences, settings: Settings) {
        to.enum(DEFAULT_PAGE, settings.defaultPage)
        to[GROUP_RECENTS] = settings.isGroupRecentsEnabled
        to[DIALPAD_TONES] = settings.isDialpadTonesEnabled
        to[DIALPAD_VIBRATE] = settings.isDialpadVibrateEnabled
        to[SWIPE_ACTIONS] = settings.areSwipeActionsEnabled
        to.enum(THEME_MODE, settings.themeMode)
        to.enum(ACCENT, settings.accent)
        to[AMOLED] = settings.isAmoled
        to.enum(DENSITY, settings.density)
        to.enum(CORNERS, settings.corners)
        to.enum(AVATAR_SHAPE, settings.avatarShape)
        to.enum(CALL_BACKGROUND, settings.callBackground)
        to.enum(ANSWER_STYLE, settings.answerStyle)
        to[FLIP_TO_SILENCE] = settings.isFlipToSilenceEnabled
        to[APP_LOCK] = settings.isAppLockEnabled
        to[SCREEN_SECURE] = settings.isScreenSecure
        to[HIDE_CALLER] = settings.isCallerHiddenWhenLocked
        to.enum(HISTORY_RETENTION, settings.historyRetention)
        to.enum(STRANGERS, settings.strangers)
        to.enum(HIDDEN_NUMBERS, settings.hiddenNumbers)
        to[REPEATED_CALL] = settings.isRepeatedCallAllowed
        to[BLOCKED_PREFIXES] = settings.blockedPrefixes
    }

    // Names are stored in lower case, so R8 must keep the constants: see consumer-rules.pro.
    private inline fun <reified T : Enum<T>> Preferences.enum(
        key: Preferences.Key<String>,
        default: T,
    ): T = this[key]?.let { stored ->
        enumValues<T>().firstOrNull { it.name.equals(stored, ignoreCase = true) }
    } ?: default

    private fun MutablePreferences.enum(key: Preferences.Key<String>, value: Enum<*>) {
        this[key] = value.name.lowercase()
    }

    private companion object {
        val DEFAULT_PAGE = stringPreferencesKey("default_page")
        val GROUP_RECENTS = booleanPreferencesKey("group_recents")
        val DIALPAD_TONES = booleanPreferencesKey("dialpad_tones")
        val DIALPAD_VIBRATE = booleanPreferencesKey("dialpad_vibrate")
        val SWIPE_ACTIONS = booleanPreferencesKey("swipe_actions")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent")
        val AMOLED = booleanPreferencesKey("amoled")
        val DENSITY = stringPreferencesKey("density")
        val CORNERS = stringPreferencesKey("corners")
        val AVATAR_SHAPE = stringPreferencesKey("avatar_shape")
        val CALL_BACKGROUND = stringPreferencesKey("call_background")
        val ANSWER_STYLE = stringPreferencesKey("answer_style")
        val FLIP_TO_SILENCE = booleanPreferencesKey("flip_to_silence")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val SCREEN_SECURE = booleanPreferencesKey("screen_secure")
        val HIDE_CALLER = booleanPreferencesKey("hide_caller")
        val HISTORY_RETENTION = stringPreferencesKey("history_retention")
        val STRANGERS = stringPreferencesKey("strangers")
        val HIDDEN_NUMBERS = stringPreferencesKey("hidden_numbers")
        val REPEATED_CALL = booleanPreferencesKey("repeated_call")
        val BLOCKED_PREFIXES = stringSetPreferencesKey("blocked_prefixes")
    }
}
