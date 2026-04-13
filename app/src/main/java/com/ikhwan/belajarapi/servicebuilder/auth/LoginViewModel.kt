package com.ikhwan.belajarapi.servicebuilder.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ikhwan.belajarapi.model.UserResponse
import com.ikhwan.belajarapi.repository.LoginRepository
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginViewModel : ViewModel() {
    private val repository = LoginRepository()

    private val _loginResponse = MutableLiveData<UserResponse?>()
    val loginResponse: LiveData<UserResponse?> = _loginResponse

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun performLogin(email: String, pass: String) {
        _isLoading.value = true
        repository.loginuser(email, pass, object : Callback<UserResponse> {
            override fun onResponse(call: Call<UserResponse>, response: Response<UserResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    _loginResponse.value = response.body()
                } else {
                    _error.value = "Login Gagal: ${response.message()}"
                }
            }

            override fun onFailure(call: Call<UserResponse>, t: Throwable) {
                _isLoading.value = false
                _error.value = t.message
            }
        })
    }
}
