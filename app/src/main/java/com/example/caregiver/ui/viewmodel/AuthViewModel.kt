package com.example.caregiver.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caregiver.data.model.UserProfile
import com.example.caregiver.data.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: FirebaseRepository = FirebaseRepository()) : ViewModel() {
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    init {
        checkUser()
    }

    private fun checkUser() {
        viewModelScope.launch {
            _userProfile.value = repository.getUserProfile()
        }
    }

    fun logout() {
        // auth.signOut() implementation in repository would be better
        // For now just clearing state
        _userProfile.value = null
    }
}
