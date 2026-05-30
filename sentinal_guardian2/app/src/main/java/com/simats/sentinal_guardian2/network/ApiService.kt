package com.simats.sentinal_guardian2.network

import com.simats.sentinal_guardian2.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<MessageResponse>

    @GET("profile")
    suspend fun getProfile(@Header("Authorization") token: String): Response<User>

    // GET CONTACTS
    @GET("contacts")
    suspend fun getContacts(
        @Header("Authorization") token: String
    ): Response<List<Contact>>

    // ADD CONTACT
    @POST("contacts")
    suspend fun addContact(
        @Header("Authorization") token: String,
        @Body contact: ContactRequest
    ): Response<MessageResponse>

    @DELETE("contacts/{id}")
    suspend fun deleteContact(
        @Header("Authorization") token: String,
        @Path("id") contactId: Int
    ): Response<MessageResponse>

    @POST("alert/send")
    suspend fun sendAlert(@Header("Authorization") token: String, @Body location: LocationRequest): Response<MessageResponse>

    @GET("history")
    suspend fun getHistory(@Header("Authorization") token: String): Response<List<HistoryLog>>
}
