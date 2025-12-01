package com.example.catalogovideojuegos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.catalogovideojuegos.data.Videojuego
import com.example.catalogovideojuegos.data.VideojuegoDao
import com.example.catalogovideojuegos.data.VideojuegoDatabase
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = VideojuegoDatabase.getDatabase(this)
        val dao = db.videojuegoDao()

        setContent {
            CatalogoVideojuegosApp(dao)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoVideojuegosApp(dao: VideojuegoDao) {
    val navController = rememberNavController()
    var oscuro by remember { mutableStateOf(true) }

    val darkColors = darkColorScheme(
        primary = Color(0xFF00E676),
        background = Color(0xFF1B1B1B),
        surface = Color(0xFF121212),
        onPrimary = Color.Black,
        onBackground = Color.White,
        onSurface = Color.White
    )

    val lightColors = lightColorScheme(
        primary = Color(0xFF00E676),
        background = Color.White,
        surface = Color(0xFFEFEFEF),
        onPrimary = Color.Black,
        onBackground = Color.Black,
        onSurface = Color.Black
    )

    MaterialTheme(colorScheme = if (oscuro) darkColors else lightColors) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("🎮 Catálogo de Videojuegos") },
                    actions = {
                        IconButton(onClick = { oscuro = !oscuro }) {
                            Icon(Icons.Default.Brightness4, contentDescription = "Toggle dark")
                        }
                    }
                )
            },
            bottomBar = { BarraNavegacionInferior(navController) }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "inicio",
                modifier = Modifier.padding(padding)
            ) {
                composable("inicio") { PantallaInicio() }
                composable("catalogo") { PantallaCatalogo(dao) }
                composable("registro") { PantallaRegistroJuego(dao) }
            }
        }
    }
}

@Composable
fun BarraNavegacionInferior(navController: NavController) {
    val items = listOf(
        PantallaItem("Inicio", Icons.Default.Home, "inicio"),
        PantallaItem("Catálogo", Icons.Default.SportsEsports, "catalogo"),
        PantallaItem("Registro", Icons.Default.Settings, "registro")
    )

    NavigationBar(containerColor = Color(0xFF121212)) {
        val actual by navController.currentBackStackEntryAsState()
        val rutaActual = actual?.destination?.route

        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = rutaActual == item.ruta,
                onClick = { navController.navigate(item.ruta) }
            )
        }
    }
}

data class PantallaItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val ruta: String
)

@Composable
fun PantallaInicio() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF263238)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = null,
                tint = Color(0xFF00E676),
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Bienvenido al Catálogo Gamer",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Explora tus videojuegos favoritos",
                color = Color.LightGray,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun PantallaCatalogo(dao: VideojuegoDao) {
    val lista by dao.obtenerTodos().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    var juegoSeleccionado by remember { mutableStateOf<Videojuego?>(null) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var nombreEditar by remember { mutableStateOf("") }
    var descripcionEditar by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E1E))
            .padding(16.dp)
    ) {
        Text(
            text = "Catálogo de Videojuegos",
            fontSize = 22.sp,
            color = Color(0xFF00E676),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
            items(lista) { juego ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            // Abrir diálogo al hacer clic
                            juegoSeleccionado = juego
                            nombreEditar = juego.nombre
                            descripcionEditar = juego.descripcion
                            mostrarDialogo = true
                        },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = Color(0xFF00E676)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(juego.nombre, color = Color.White, fontSize = 18.sp)
                    }
                }
            }
        }
    }

    // Diálogo para ver, editar y eliminar
    if (mostrarDialogo && juegoSeleccionado != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Editar Videojuego") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nombreEditar,
                        onValueChange = { nombreEditar = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = descripcionEditar,
                        onValueChange = { descripcionEditar = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    coroutineScope.launch {
                        dao.actualizar(
                            juegoSeleccionado!!.copy(
                                nombre = nombreEditar,
                                descripcion = descripcionEditar
                            )
                        )
                        mostrarDialogo = false
                    }
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                Button(onClick = {
                    coroutineScope.launch {
                        dao.eliminar(juegoSeleccionado!!)
                        mostrarDialogo = false
                    }
                }) {
                    Text("Eliminar")
                }
            }
        )
    }
}



@Composable
fun PantallaRegistroJuego(dao: VideojuegoDao) {
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Registro de Videojuego", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del videojuego") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (nombre.isNotBlank() && descripcion.isNotBlank()) {
                    coroutineScope.launch {
                        dao.insertar(Videojuego(nombre = nombre, descripcion = descripcion))
                        nombre = ""
                        descripcion = ""
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }

    }
}
