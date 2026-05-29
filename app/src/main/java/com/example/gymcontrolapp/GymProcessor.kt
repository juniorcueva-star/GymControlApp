package com.example.gymcontrolapp

import android.os.Handler
import android.os.Looper

class GymProcessor {

    private val mainHandler = Handler(Looper.getMainLooper())

    fun sinHilo(actualizar: (GymState) -> Unit) {
        val inicio = System.currentTimeMillis()

        actualizar(
            GymState(
                estado = "Validando asistencia...",
                progreso = 0.3f,
                procesoActivo = true
            )
        )

        // No hay Thread.
        // Esto bloquea el hilo principal.
        val resultado = validarAsistencia()

        val fin = System.currentTimeMillis()

        actualizar(
            GymState(
                estado = resultado,
                tiempo = calcularTiempo(inicio, fin),
                progreso = 1f,
                procesoActivo = false
            )
        )
    }

    fun conHilo(actualizar: (GymState) -> Unit) {
        actualizar(
            GymState(
                estado = "Validando asistencia en segundo plano...",
                progreso = 0.3f,
                procesoActivo = true
            )
        )

        Thread {
            val inicio = System.currentTimeMillis()

            val resultado = validarAsistencia()

            val fin = System.currentTimeMillis()

            enviarMain {
                actualizar(
                    GymState(
                        estado = resultado,
                        tiempo = calcularTiempo(inicio, fin),
                        progreso = 1f,
                        procesoActivo = false
                    )
                )
            }
        }.start()
    }

    fun sinConcurrencia(actualizar: (GymState) -> Unit) {
        actualizar(
            GymState(
                estado = "Procesando en orden...",
                progreso = 0.2f,
                procesoActivo = true
            )
        )

        Thread {
            val inicio = System.currentTimeMillis()

            val membresia = validarMembresia()

            enviarMain {
                actualizar(
                    GymState(
                        estado = membresia,
                        progreso = 0.5f,
                        procesoActivo = true
                    )
                )
            }

            val asistencia = registrarAsistencia()

            val fin = System.currentTimeMillis()

            enviarMain {
                actualizar(
                    GymState(
                        estado = "$membresia\n$asistencia",
                        tiempo = calcularTiempo(inicio, fin),
                        progreso = 1f,
                        procesoActivo = false
                    )
                )
            }
        }.start()
    }

    fun conConcurrencia(actualizar: (GymState) -> Unit) {
        actualizar(
            GymState(
                estado = "Procesando en paralelo...",
                progreso = 0.2f,
                procesoActivo = true
            )
        )

        Thread {
            val inicio = System.currentTimeMillis()

            var membresia = ""
            var asistencia = ""

            val hiloMembresia = Thread {
                membresia = validarMembresia()
            }

            val hiloAsistencia = Thread {
                asistencia = registrarAsistencia()
            }

            hiloMembresia.start()
            hiloAsistencia.start()

            hiloMembresia.join()
            hiloAsistencia.join()

            val fin = System.currentTimeMillis()

            enviarMain {
                actualizar(
                    GymState(
                        estado = "$membresia\n$asistencia",
                        tiempo = calcularTiempo(inicio, fin),
                        progreso = 1f,
                        procesoActivo = false
                    )
                )
            }
        }.start()
    }

    private fun validarAsistencia(): String {
        Thread.sleep(3000)
        return "Asistencia validada"
    }

    private fun validarMembresia(): String {
        Thread.sleep(2000)
        return "Membresía activa"
    }

    private fun registrarAsistencia(): String {
        Thread.sleep(2000)
        return "Asistencia registrada"
    }

    private fun calcularTiempo(inicio: Long, fin: Long): String {
        return "${(fin - inicio) / 1000.0} s"
    }

    private fun enviarMain(accion: () -> Unit) {
        mainHandler.post {
            accion()
        }
    }
}