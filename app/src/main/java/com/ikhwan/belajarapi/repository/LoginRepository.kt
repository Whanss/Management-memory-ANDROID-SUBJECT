package com.ikhwan.belajarapi.repository

import com.ikhwan.belajarapi.model.UserResponse
import com.ikhwan.belajarapi.servicebuilder.RetrofitClient
import retrofit2.Callback

class LoginRepository {
    private val api = RetrofitClient.instance

    fun loginuser(email: String, password: String, callback: Callback<UserResponse>) {
        val params = hashMapOf("email" to email, "password" to password)
        api.login(params).enqueue(callback)
    }
}
