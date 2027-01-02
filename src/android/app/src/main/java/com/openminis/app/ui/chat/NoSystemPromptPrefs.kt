package com.openminis.app.ui.chat

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * "No system prompt" composer toggle (button left of the mic button).
 *
 * Default OFF: chat requests carry the full system prompt exactly as
 * before. When ON, the main chat sends no system prompt at all — see
 * ChatViewModel.buildSystemPrompt, which returns null while this is on
 * (identity/SOUL, tool/skill/MCP/memory fragments and the runtime-context
 * suffix are all part of that one string), and the per-message
 * [Current time: ...] stamp and the long-context persona reminder are
 * suppressed too, so nothing app-written rides along with the user's text.
 *
 * Global (not per-session) and persisted, so the choice survives an app
 * restart. Sub-agent/helper sessions ignore it: their system prompt is
 * their task instructions, not a persona the user opted out of.
 */
object NoSystemPromptPrefs {

    private const val PREFS = "no_system_prompt_prefs"
    private const val KEY_ENABLED = "no_system_prompt_enabled"

    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    @Volatile
    private var initialized = false

    /** Load the persisted value once; safe to call from anywhere. */
    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            _enabled.value = context.applicationContext
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, false)
            initialized = true
        }
    }

    /** Current value, loading from disk first if needed. Default false. */
    fun isEnabled(context: Context): Boolean {
        init(context)
        return _enabled.value
    }

    fun setEnabled(context: Context, value: Boolean) {
        init(context)
        _enabled.value = value
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, value)
            .apply()
    }
}
