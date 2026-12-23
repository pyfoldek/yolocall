package com.chooloo.www.chooloolib.ui.dialpad

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chooloo.www.chooloolib.domain.model.Contact
import com.chooloo.www.chooloolib.domain.repository.AudioRepository
import com.chooloo.www.chooloolib.domain.repository.CallerExtrasRepository
import com.chooloo.www.chooloolib.domain.repository.ContactRepository
import com.chooloo.www.chooloolib.domain.repository.PreferenceRepository
import com.chooloo.www.chooloolib.domain.repository.RecentRepository
import com.chooloo.www.chooloolib.domain.repository.TelecomRepository
import com.chooloo.www.chooloolib.domain.util.T9
import com.chooloo.www.chooloolib.ui.common.UserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

@HiltViewModel
class DialpadViewModel @Inject constructor(
    private val audioRepository: AudioRepository,
    private val recentRepository: RecentRepository,
    private val telecomRepository: TelecomRepository,
    private val preferenceRepository: PreferenceRepository,
    private val callerExtrasRepository: CallerExtrasRepository,
    contactRepository: ContactRepository,
) : ViewModel() {
    data class UiState(
        val value: String = "",
        val isUntraced: Boolean = false,
        val message: UserMessage? = null,
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /** Contacts that fit the typed digits, by name letters or by number. */
    val suggestions: StateFlow<List<Contact>> = combine(
        contactRepository.contacts("").map(::T9).catch { emit(T9(emptyList())) },
        _uiState.map { it.value }.distinctUntilChanged(),
    ) { t9, value -> t9.search(value) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSuggestionClick(number: String) {
        launchCatching { call(number) }
    }

    fun onUntracedClick() {
        _uiState.update { it.copy(isUntraced = !it.isUntraced) }
    }

    fun setNumber(number: String) {
        _uiState.update { it.copy(value = number.filter { it.isDigit() || it in "+#*" }) }
    }

    fun onCallClick() {
        val value = _uiState.value.value
        launchCatching {
            if (value.isNotEmpty()) {
                call(value)
            } else {
                recentRepository.lastOutgoingNumber()?.let(::setNumber)
            }
        }
    }

    fun onDeleteClick() {
        _uiState.update { it.copy(value = it.value.dropLast(1)) }
    }

    fun onDeleteLongClick() {
        _uiState.update { it.copy(value = "") }
    }

    fun onKeyClick(key: Char) {
        viewModelScope.launch {
            val settings = preferenceRepository.settings.first()
            if (settings.isDialpadTonesEnabled) audioRepository.playTone(key)
            if (settings.isDialpadVibrateEnabled) audioRepository.vibrate()
        }
        val value = _uiState.updateAndGet { it.copy(value = it.value + key) }.value
        viewModelScope.launch {
            runCatching { telecomRepository.handleSecretCode(value) }
                .onFailure { Log.e(TAG, "Secret code failed", it) }
        }
    }

    fun onKeyLongClick(key: Char) {
        when (key) {
            '0' -> _uiState.update { it.copy(value = it.value + '+') }
            '1' -> launchCatching { telecomRepository.callVoicemail() }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    private suspend fun call(number: String) {
        // Saved before the call, so the log entry goes away even if the app is killed meanwhile.
        if (_uiState.value.isUntraced) {
            callerExtrasRepository.addPendingTrace(number, System.currentTimeMillis())
        }
        telecomRepository.callNumber(number)
        _uiState.update { it.copy(isUntraced = false) }
    }

    private fun launchCatching(action: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { action() }.onFailure { error ->
                Log.e(TAG, "Call failed", error)
                _uiState.update { it.copy(message = UserMessage.CALL_FAILED) }
            }
        }
    }

    private companion object {
        const val TAG = "DialpadViewModel"
    }
}
