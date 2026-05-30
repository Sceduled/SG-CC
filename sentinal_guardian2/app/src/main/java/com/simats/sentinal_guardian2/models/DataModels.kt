package com.simats.sentinal_guardian2.models

data class LoginRequest(val email: String, val password: String)
data class SignupRequest(val name: String, val email: String, val password: String, val phone: String)
data class AuthResponse(val access_token: String, val user: User)
data class User(val id: Int, val name: String, val email: String, val phone: String?)
data class MessageResponse(val message: String)
data class Contact(val id: Int, val name: String, val phone: String, val relation: String?)
data class ContactRequest(val name: String, val phone: String, val relation: String?)
data class LocationRequest(val location_lat: Double, val location_lng: Double)
data class HistoryLog(val id: Int, val event_type: String, val description: String?, val timestamp: String, val location_lat: Double?, val location_lng: Double?)
