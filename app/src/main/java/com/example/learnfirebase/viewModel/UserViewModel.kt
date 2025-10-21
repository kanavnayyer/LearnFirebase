
package com.example.learnfirebase.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.learnfirebase.model.User
import com.example.learnfirebase.repo.UserRepository
import com.example.learnfirebase.util.AppMessages
import kotlinx.coroutines.launch

class UserViewModel(
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    // LiveData for a single user
    private val _user = MutableLiveData<User>() // no nullable
    val user: LiveData<User> get() = _user

    // LiveData for status messages
    private val _statusMessage = MutableLiveData<String>()
    val statusMessage: LiveData<String> get() = _statusMessage

    // LiveData for loading state
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun fetchUser(uid: String) {
        _isLoading.postValue(true)
        viewModelScope.launch {
            try {
                val docRef = userRepository.getUser(uid)
                docRef.get()
                    .addOnSuccessListener { snapshot ->
                        if (snapshot.exists()) {
                            snapshot.toObject(User::class.java)?.let { userData ->
                                _user.postValue(userData)
                            } ?: run {
                                _statusMessage.postValue(AppMessages.USER_NOT_FOUND)
                            }
                        } else {
                            _statusMessage.postValue(AppMessages.USER_NOT_FOUND)
                        }
                        _isLoading.postValue(false)
                    }
                    .addOnFailureListener { e ->
                        _statusMessage.postValue("${AppMessages.USER_FETCH_FAILED}: ${e.message}")
                        _isLoading.postValue(false)
                    }
            } catch (e: Exception) {
                _statusMessage.postValue("${AppMessages.USER_FETCH_FAILED}: ${e.message}")
                _isLoading.postValue(false)
            }
        }
    }

    // Add or update user
    fun addUser(user: User) {
        _isLoading.postValue(true)
        viewModelScope.launch {
            try {
                userRepository.addUser(user)
                _statusMessage.postValue(AppMessages.USER_ADDED_SUCCESS)
                _isLoading.postValue(false)
            } catch (e: Exception) {
                _statusMessage.postValue("${AppMessages.USER_ADD_FAILED}: ${e.message}")
                _isLoading.postValue(false)
            }
        }
    }

    // Optional: clear status after showing to user
    fun clearStatusMessage() {
        _statusMessage.postValue("")
    }
}
