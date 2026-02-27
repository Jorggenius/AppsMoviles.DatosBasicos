@file:OptIn(ExperimentalMaterial3Api::class)
package com.appmoviles.datosbasicosyedad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.appmoviles.datosbasicosyedad.ui.theme.DatosBasicosYEdadTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.ui.tooling.preview.Preview


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DatosBasicosYEdadTheme {
                DatosBasicosYEdadScreen()
            }
        }
    }
}

@Composable
fun DatosBasicosYEdadScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var nombreAMostrar by remember { mutableStateOf("") }

    var fechaNacimiento by remember { mutableStateOf("") }
    var fechaActual by remember { mutableStateOf("") }

    var edad by remember { mutableStateOf<Int?>(null) }
    var errorFecha by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mi Primera App") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Blue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    nombreAMostrar = nombre
                    val edadCalc = calcularEdad(fechaNacimiento, fechaActual)

                    if (edadCalc == null) {
                        edad = null
                        errorFecha = "Fechas inválidas. Usa DD/MM/AAAA y que la actual sea mayor."
                        scope.launch {
                            snackbarHostState.showSnackbar("Revisa las fechas (DD/MM/AAAA)")
                        }
                    } else {
                        edad = edadCalc
                        errorFecha = null
                        scope.launch {
                            snackbarHostState.showSnackbar("Datos guardados")
                        }
                    }
                },
                containerColor = Color.Blue,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { innerPadding ->
        FormularioContenido(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            nombre = nombre,
            onNombreChange = { nombre = it },
            fechaNacimiento = fechaNacimiento,
            onFechaNacimientoChange = { fechaNacimiento = it },
            fechaActual = fechaActual,
            onFechaActualChange = { fechaActual = it },
            nombreAMostrar = nombreAMostrar,
            edad = edad,
            errorFecha = errorFecha
        )
    }
}

@Composable
fun FormularioContenido(
    modifier: Modifier = Modifier,
    nombre: String,
    onNombreChange: (String) -> Unit,
    fechaNacimiento: String,
    onFechaNacimientoChange: (String) -> Unit,
    fechaActual: String,
    onFechaActualChange: (String) -> Unit,
    nombreAMostrar: String,
    edad: Int?,
    errorFecha: String?
) {
    Column(modifier = modifier) {

        CampoTexto(
            label = "Ingrese su nombre",
            valor = nombre,
            onValueChange = onNombreChange,
            keyboardType = KeyboardType.Text
        )

        LoginSpacer(8)

        CampoTexto(
            label = "Fecha nacimiento (DD/MM/AAAA)",
            valor = fechaNacimiento,
            onValueChange = onFechaNacimientoChange,
            keyboardType = KeyboardType.Number
        )

        LoginSpacer(8)

        CampoTexto(
            label = "Fecha actual (DD/MM/AAAA)",
            valor = fechaActual,
            onValueChange = onFechaActualChange,
            keyboardType = KeyboardType.Number
        )

        LoginSpacer(8)

        Text(text = "Hola $nombreAMostrar")

        if (edad != null) {
            LoginSpacer(8)
            Text(text = "Tu edad es: $edad años")
        }

        if (errorFecha != null) {
            LoginSpacer(8)
            Text(text = errorFecha, color = Color.Red)
        }
    }
}

@Composable
fun CampoTexto(
    label: String,
    valor: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
fun LoginSpacer(size: Int) {
    Spacer(modifier = Modifier.height(size.dp))
}

fun calcularEdad(fechaNacimientoStr: String, fechaActualStr: String): Int? {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    sdf.isLenient = false

    return try {
        val nacimientoDate = sdf.parse(fechaNacimientoStr) ?: return null
        val actualDate = sdf.parse(fechaActualStr) ?: return null

        if (actualDate.before(nacimientoDate)) return null

        val nacCal = Calendar.getInstance().apply { time = nacimientoDate }
        val actCal = Calendar.getInstance().apply { time = actualDate }

        var edad = actCal.get(Calendar.YEAR) - nacCal.get(Calendar.YEAR)

        val actDayOfYear = actCal.get(Calendar.DAY_OF_YEAR)
        val nacDayOfYear = nacCal.get(Calendar.DAY_OF_YEAR)
        if (actDayOfYear < nacDayOfYear) edad--

        edad
    } catch (e: Exception) {
        null
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DatosBasicosYEdadScreenPreview() {
    DatosBasicosYEdadTheme {
        DatosBasicosYEdadScreen()
    }
}