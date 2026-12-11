package com.example.emailpopup.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

class EmailAutocompleteViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    fun onQueryChange(value: String) {
        savedStateHandle[QUERY_KEY] = value
    }

    fun onSuggestionSelected(email: String) {
        savedStateHandle[QUERY_KEY] = email
    }

    fun onClear() {
        savedStateHandle[QUERY_KEY] = ""
    }

    private companion object {
        const val QUERY_KEY = "email_query"
    }
}
