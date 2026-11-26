package com.example.tp6_persistancelocale.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class Patient(val id: String, val nom: String, val prenom: String, val age: Int)
interface PatientApiService { @GET("patients") suspend fun getPatients(): List<Patient> }
object ApiClient {
    // Android Emulator: 10.0.2.2 pointe vers le PC hôte.
    val service: PatientApiService by lazy {
        Retrofit.Builder().baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create()).build()
            .create(PatientApiService::class.java)
    }
}
