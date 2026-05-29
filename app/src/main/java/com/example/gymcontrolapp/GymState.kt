package com.example.gymcontrolapp

data class GymState(
    val estado: String = "Esperando acción",
    val alumno: String = "Alumno: DNI 78451236",
    val tiempo: String = "0.0 s",
    val progreso: Float = 0f,
    val procesoActivo: Boolean = false
)