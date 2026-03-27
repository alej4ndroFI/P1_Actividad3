package com.example.practica1.ViewModel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Act1(mainVM: MainViewModel, modifier: Modifier = Modifier) {

    var changeColor by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Actividad 3: Sincronización", fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(20.dp))

        // Botón para probar que la UI no se bloquea en ningún momento
        Button(
            onClick = { changeColor = !changeColor },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (changeColor) Color.Blue else Color.Red
            )
        ) {
            Text(text = "Cambiar Color (Prueba de UI)")
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Feedback del proceso
        Text(
            text = mainVM.resultState,
            fontWeight = FontWeight.Bold,
            color = if(mainVM.resultState.contains("Error")) Color.Red else Color.Black
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Visualizador del Archivo Simulado
        Column(modifier = Modifier
            .fillMaxWidth()
            .background(Color.LightGray, RoundedCornerShape(8.dp))
            .padding(16.dp)) {
            Text(text = "Contenido del Archivo:", fontWeight = FontWeight.SemiBold)
            Text(text = mainVM.fileContent.ifEmpty { "[Vacío]" }, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(20.dp))

        // PRUEBA 1: SIN SINCRONIZACIÓN
        Button(
            onClick = { mainVM.testUnsafeAccess() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
        ) {
            Text(text = "1. Escribir SIN Sincronizar")
        }
        Text("Genera colisión y lanza el error de acceso", fontSize = 12.sp)

        Spacer(modifier = Modifier.height(10.dp))

        // PRUEBA 2: CON SINCRONIZACIÓN
        Button(
            onClick = { mainVM.testSafeAccess() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
        ) {
            Text(text = "2. Escribir CON Sincronizar (Mutex)")
        }
        Text("Los hilos se encolan y escriben en orden", fontSize = 12.sp)

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { mainVM.resetearEstado() },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
        ) {
            Text(text = "Reiniciar / Limpiar Archivo")
        }
    }
}