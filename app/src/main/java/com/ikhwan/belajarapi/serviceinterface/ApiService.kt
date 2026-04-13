package com.ikhwan.belajarapi.serviceinterface

import com.ikhwan.belajarapi.model.UserResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("login")
    fun login(@Body params: HashMap<String, String>): Call<UserResponse>
}
