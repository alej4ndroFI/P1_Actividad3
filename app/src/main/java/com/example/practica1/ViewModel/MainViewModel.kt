package com.example.practica1.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class MainViewModel: ViewModel() {

    var resultState by mutableStateOf("Esperando acción...")
        private set
    var fileContent by mutableStateOf("")
        private set

    private var job: Job? = null

    // Variable compartida que simula el estado de uso del archivo físico
    private var isWriting = false

    // Mecanismo de sincronización nativo para Corrutinas
    private val mutex = Mutex()

    // 1. Simulación de Error (Acceso concurrente sin control)
    fun testUnsafeAccess() {
        resetearEstado()
        resultState = "Escribiendo SIN sincronización..."

        job = viewModelScope.launch {
            // Se lanzan 3 corrutinas simultáneas en el pool de hilos de I/O
            List(3) { i ->
                launch(Dispatchers.IO) {
                    try {
                        simulatedWriteUnsafe("Hilo ${i + 1}")
                    } catch (e: Exception) {
                        // Capturamos la excepción y la enviamos a la UI en el hilo principal
                        withContext(Dispatchers.Main) {
                            resultState = "Error de acceso: ${e.message}"
                        }
                    }
                }
            }
        }
    }

    // 2. Simulación Segura (Acceso concurrente sincronizado)
    fun testSafeAccess() {
        resetearEstado()
        resultState = "Escribiendo CON sincronización (Mutex)..."

        job = viewModelScope.launch {
            val jobs = List(3) { i ->
                launch(Dispatchers.IO) {
                    try {
                        simulatedWriteSafe("Hilo ${i + 1}")
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            resultState = "Error de acceso: ${e.message}"
                        }
                    }
                }
            }
            // El hilo padre espera a que los 3 hilos hijos terminen
            jobs.forEach { it.join() }
            if (!resultState.startsWith("Error")) {
                resultState = "Escritura completada sin colisiones."
            }
        }
    }

    private suspend fun simulatedWriteUnsafe(threadName: String) {
        // SECCIÓN CRÍTICA NO PROTEGIDA
        if (isWriting) {
            throw IllegalStateException("El archivo está en uso por otro hilo.")
        }
        isWriting = true // Simula el bloqueo del archivo
        delay(500) // Simula el retardo de escritura en disco

        val current = fileContent
        // Actualizamos el estado
        withContext(Dispatchers.Main) {
            fileContent = current + "Dato guardado por $threadName\n"
        }

        isWriting = false // Libera el archivo
    }

    private suspend fun simulatedWriteSafe(threadName: String) {
        // SECCIÓN CRÍTICA PROTEGIDA
        // Mutex encola a los hilos que lleguen mientras la sección esté ocupada
        mutex.withLock {
            if (isWriting) {
                throw IllegalStateException("El archivo está en uso por otro hilo.")
            }
            isWriting = true
            delay(500)

            val current = fileContent
            withContext(Dispatchers.Main) {
                fileContent = current + "Dato guardado por $threadName\n"
            }

            isWriting = false
        }
    }

    fun resetearEstado() {
        job?.cancel()
        fileContent = ""
        isWriting = false
        resultState = "Procesos reiniciados"
    }
}