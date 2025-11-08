package com.aly_yoryo.moreliatips

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aly_yoryo.moreliatips.ui.theme.MoreliaTIPSTheme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


// Define una categoría (ej. Cafeterías, Parques).
data class Category(
    val id: Int,
    val name: String,
    // La imagen se gestionaría con un Drawable/URL en una app real.
    // Aquí usamos un marcador de posición.
    val imageUrl: String = "placeholder"
)

// Define un lugar o recomendación dentro de una categoría.
data class Place(
    val id: Int,
    val categoryId: Int, // Para saber a qué categoría pertenece.
    val name: String,
    val details: String, // La descripción detallada del lugar.
    val imageUrl: String = "placeholder"
)

// ====================================================================================
// --- 2. DATOS DE PRUEBA (MOCK DATA) ---
// Datos estáticos para que la app tenga contenido inicial.
// ====================================================================================

object LocalDataProvider {
    val allCategories = listOf(
        Category(1, "Category 1: Cafeterías"),
        Category(2, "Category 2: Museos"),
        Category(3, "Category 3: Parques"),
        Category(4, "Category 4: Restaurantes")
    )

    val allPlaces = listOf(
        Place(101, 1, "Recommendation 1", "Un lugar con café increíble y donas. ¡Prueba los scones de jengibre!"),
        Place(102, 1, "Recommendation 2", "El mejor lugar para trabajar a distancia con WiFi gratis."),
        Place(103, 2, "Recommendation 3", "Un museo pequeño con arte local."),
        Place(104, 2, "Recommendation 4", "Museo de historia de la ciudad, ideal para familias."),
        Place(105, 3, "Recommendation 5", "El parque central de la ciudad, perfecto para picnics."),
        Place(106, 3, "Recommendation 6", "Zona de senderismo con vistas espectaculares."),
    )

    // Función para obtener lugares filtrados por CategoryId
    fun getPlacesByCategoryId(categoryId: Int): List<Place> {
        return allPlaces.filter { it.categoryId == categoryId }
    }

    // Función para obtener una categoría por Id
    fun getCategoryById(categoryId: Int): Category? {
        return allCategories.find { it.id == categoryId }
    }
}

// ====================================================================================
// --- 3. GESTIÓN DEL ESTADO Y NAVEGACIÓN ---
// Usaremos un Enum para representar las 3 pantallas de la aplicación.
// ====================================================================================

enum class Screen {
    CATEGORY_LIST,      // Pantalla 1: Lista de categorías ("My City")
    PLACE_LIST,         // Pantalla 2: Lista de recomendaciones (ej. "Category 2")
    PLACE_DETAIL        // Pantalla 3: Detalle del lugar ("Recommended Place")
}

// Define el estado de la aplicación: qué pantalla se muestra y qué datos están seleccionados.
data class AppState(
    val currentScreen: Screen = Screen.CATEGORY_LIST,
    val selectedCategoryId: Int? = null,
    val selectedPlaceId: Int? = null
)

// ====================================================================================
// --- 4. MAIN ACTIVITY (PUNTO DE ENTRADA) ---
// ====================================================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent es donde empieza la magia de Jetpack Compose.
        // Aquí le decimos a Android qué dibujar.
        setContent {
            // Aplicamos un tema básico (lo mantendremos simple por ahora).
            MaterialTheme {
                // Llamamos a la función principal que contendrá toda nuestra UI.
                CityGuideApp()
            }
        }
    }
}

// ====================================================================================
// --- 5. COMPOSABLE PRINCIPAL (CITY GUIDE APP) ---
// Aquí se gestiona la navegación entre las pantallas.
// ====================================================================================

@Composable
fun CityGuideApp() {
    // Definimos el estado de la aplicación.
    // 'remember' asegura que el estado se mantenga vivo a través de recomposiciones.
    // 'mutableStateOf' hace que la UI reaccione cuando este valor cambie.
    var appState by remember { mutableStateOf(AppState()) }

    // Función que se pasa a las pantallas para navegar a la siguiente.
    val navigateTo: (Screen, Int?) -> Unit = { screen, id ->
        appState = when (screen) {
            Screen.PLACE_LIST -> appState.copy(
                currentScreen = Screen.PLACE_LIST,
                selectedCategoryId = id,
                selectedPlaceId = null // Reinicia el ID de lugar si vamos a la lista.
            )
            Screen.PLACE_DETAIL -> appState.copy(
                currentScreen = Screen.PLACE_DETAIL,
                selectedPlaceId = id
            )
            else -> appState.copy(currentScreen = screen, selectedCategoryId = null, selectedPlaceId = null)
        }
    }

    // Función para manejar el botón de retroceso de la UI.
    val onBack: () -> Unit = {
        appState = when (appState.currentScreen) {
            Screen.PLACE_LIST -> appState.copy(currentScreen = Screen.CATEGORY_LIST)
            Screen.PLACE_DETAIL -> appState.copy(currentScreen = Screen.PLACE_LIST, selectedPlaceId = null)
            else -> appState // No hace nada si ya estamos en la lista principal.
        }
    }

    // Elige qué pantalla mostrar basándose en el estado actual.
    when (appState.currentScreen) {
        Screen.CATEGORY_LIST -> {
            CategoryListScreen(
                onCategoryClick = { categoryId -> navigateTo(Screen.PLACE_LIST, categoryId) }
            )
        }
        Screen.PLACE_LIST -> {
            val categoryId = appState.selectedCategoryId ?: return // Si no hay ID, no hacemos nada.
            PlaceListScreen(
                categoryId = categoryId,
                onBack = onBack,
                onPlaceClick = { placeId -> navigateTo(Screen.PLACE_DETAIL, placeId) }
            )
        }
        Screen.PLACE_DETAIL -> {
            val placeId = appState.selectedPlaceId ?: return // Si no hay ID, no hacemos nada.
            PlaceDetailScreen(
                placeId = placeId,
                onBack = onBack
            )
        }
    }
}

// ====================================================================================
// --- 6. PANTALLA 1: LISTA DE CATEGORÍAS (My City) ---
// ====================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryListScreen(
    onCategoryClick: (Int) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My City") }
            )
        }
    ) { paddingValues ->
        // LazyColumn es la forma de Compose de crear listas eficientes (como RecyclerView).
        LazyColumn(contentPadding = paddingValues, modifier = Modifier.fillMaxSize()) {
            items(LocalDataProvider.allCategories) { category ->
                CategoryItem(
                    category = category,
                    onClick = { onCategoryClick(category.id) }
                )
            }
        }
    }
}

@Composable
fun CategoryItem(category: Category, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Placeholder para la imagen (la X grande en el wireframe).
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.LightGray)
            )
            Spacer(modifier = Modifier.width(16.dp))
            // Título de la categoría
            Text(text = category.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ====================================================================================
// --- 7. PANTALLA 2: LISTA DE LUGARES (Category 2) ---
// ====================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceListScreen(
    categoryId: Int,
    onBack: () -> Unit,
    onPlaceClick: (Int) -> Unit
) {
    val category = LocalDataProvider.getCategoryById(categoryId)
    val places = LocalDataProvider.getPlacesByCategoryId(categoryId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category?.name ?: "Recomendaciones") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(contentPadding = paddingValues, modifier = Modifier.fillMaxSize()) {
            items(places) { place ->
                PlaceItem(
                    place = place,
                    onClick = { onPlaceClick(place.id) }
                )
            }
        }
    }
}

@Composable
fun PlaceItem(place: Place, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Placeholder para la imagen (la X grande en el wireframe).
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.LightGray)
            )
            Spacer(modifier = Modifier.width(16.dp))
            // Título de la recomendación
            Text(text = place.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ====================================================================================
// --- 8. PANTALLA 3: DETALLE DEL LUGAR (Recommended Place) ---
// ====================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailScreen(
    placeId: Int,
    onBack: () -> Unit
) {
    // Buscar el lugar por ID
    val place = LocalDataProvider.allPlaces.find { it.id == placeId }
    // Si el lugar no existe, volvemos a la lista para evitar errores.
    if (place == null) {
        onBack()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recommended Place") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
        ) {
            // Placeholder para la imagen grande.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.LightGray)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Nombre del Lugar
            Text(
                text = place.name,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Detalles del Lugar
            Text(
                text = place.details,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

// ====================================================================================
// --- 9. PREVIEW (VISUALIZACIÓN EN ANDROID STUDIO) ---
// ====================================================================================

@Preview(showBackground = true)
@Composable
fun CityGuideAppPreview() {
    MaterialTheme {
        CityGuideApp()
    }
}