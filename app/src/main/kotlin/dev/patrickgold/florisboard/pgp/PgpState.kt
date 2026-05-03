package dev.patrickgold.florisboard.pgp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object PgpState {
    private val _isEnabled = MutableStateFlow(false)
    val isEnabled = _isEnabled.asStateFlow()

    private val _selectedRecipients = MutableStateFlow<List<String>>(emptyList())
    val selectedRecipients = _selectedRecipients.asStateFlow()

    fun toggle() {
        _isEnabled.value = !_isEnabled.value
        if (!_isEnabled.value) _selectedRecipients.value = emptyList()
    }

    fun addRecipient(email: String) {
        if (email !in _selectedRecipients.value) {
            _selectedRecipients.value = _selectedRecipients.value + email
        }
    }

    fun removeRecipient(email: String) {
        _selectedRecipients.value = _selectedRecipients.value - email
    }

    fun clearRecipients() {
        _selectedRecipients.value = emptyList()
    }

    fun isActive() = _isEnabled.value
    fun hasRecipients() = _selectedRecipients.value.isNotEmpty()
    fun getRecipients() = _selectedRecipients.value
}
