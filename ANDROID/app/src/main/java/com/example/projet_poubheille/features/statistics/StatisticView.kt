package com.example.projet_poubheille.features.statistics

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.view.drawToBitmap
import androidx.navigation.NavController
import com.example.projet_poubheille.features.products.list.Product
import java.io.File
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun StatisticView(
    navController: NavController,
    scannedProducts: List<Product> = emptyList()
) {
    val scrollState = rememberScrollState()
    var selectedPeriod by remember { mutableStateOf("Tous") }

    val filteredProducts = when (selectedPeriod) {
        "7 derniers jours" -> scannedProducts.filter { it.date?.isAfter(LocalDate.now().minusDays(8)) == true }
        "30 derniers jours" -> scannedProducts.filter { it.date?.isAfter(LocalDate.now().minusDays(31)) == true }

        else -> scannedProducts
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Statistiques de tri",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aucun produit scanné.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            StatCard(title = "Répartition par type de déchet") {
                PieChart(
                    data = getWasteTypeDistribution(filteredProducts),
                    colors = getWasteTypeColors()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StatCard(title = "Évolution du recyclage") {
                PieChart(
                    data = mapOf(
                        "Recyclés" to filteredProducts.count { it.type.contains("Recyclable", true) }.toFloat(),
                        "Non recyclés" to filteredProducts.count { !it.type.contains("Recyclable", true) }.toFloat()
                    ),
                    colors = mapOf(
                        "Recyclés" to Color(0xFF4CAF50),
                        "Non recyclés" to Color(0xFFE53935)
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val recycledCount = filteredProducts.count { it.type.contains("Recyclable", true) }
            EnvironmentalImpactView(recycledCount)

            Spacer(modifier = Modifier.height(16.dp))

            ChallengeView(filteredProducts.size, recycledCount)

            Spacer(modifier = Modifier.height(16.dp))

            ShareButton {
                Text("Capture d'écran de vos statistiques")
            }
        }
    }
}

@Composable
fun EnvironmentalImpactView(recycledCount: Int) {
    val impactKg = recycledCount * 0.5f
    Column {
        Text("Vous avez économisé $impactKg kg de CO₂", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text("🌳 Équivalent à ${impactKg / 2} km en voiture évités")
        Text("🔌 Équivalent à ${(impactKg / 0.15).toInt()} heures de frigo éteint")
    }
}

@Composable
fun ChallengeView(scannedCount: Int, recycledCount: Int) {
    val challenges = listOf(
        "10 produits triés" to (scannedCount >= 10),
        "25 recyclables" to (recycledCount >= 25),
        "50 scans" to (scannedCount >= 50)
    )
    Column {
        Text("Défis accomplis", style = MaterialTheme.typography.titleLarge)
        challenges.forEach { (label, achieved) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (achieved) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = null,
                    tint = if (achieved) Color.Green else Color.Gray
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = label)
            }
        }
    }
}

@Composable
fun ShareButton(contentToShare: @Composable () -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current

    Button(onClick = {
        val bitmap = view.drawToBitmap()
        val uri = saveBitmapToCache(context, bitmap)
        shareImage(context, uri)
    }) {
        contentToShare()
    }
}

fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri {
    val file = File(context.cacheDir, "share_image.png")
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    return FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
}

fun shareImage(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Partager via"))
}

@Composable
fun StatCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }
    }
}

@Composable
fun PieChart(
    data: Map<String, Float>,
    colors: Map<String, Color>,
    modifier: Modifier = Modifier
) {
    val total = data.values.sum()
    val proportions = data.mapValues { it.value / total }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Camembert
        Canvas(modifier = Modifier.size(150.dp)) {
            var startAngle = 0f
            proportions.forEach { (label, proportion) ->
                val sweepAngle = proportion * 360f
                drawArc(
                    color = colors[label] ?: Color.Gray,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true
                )
                startAngle += sweepAngle
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Légendes
        Column {
            data.keys.forEach { label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(colors[label] ?: Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(label)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}


fun getWasteTypeDistribution(products: List<Product>): Map<String, Float> {
    val typeCount = mutableMapOf<String, Float>()

    products.forEach { product ->
        val type = simplifyWasteType(product.type)
        typeCount[type] = (typeCount[type] ?: 0f) + 1f
    }

    return typeCount
}

fun simplifyWasteType(type: String): String {
    return when {
        type.contains("Plastique", ignoreCase = true) -> "Plastique"
        type.contains("Verre", ignoreCase = true) -> "Verre"
        type.contains("Métal", ignoreCase = true) -> "Métal"
        type.contains("Carton", ignoreCase = true) || type.contains("Papier", ignoreCase = true) -> "Carton/Papier"
        type.contains("Ménager", ignoreCase = true) -> "Ménager"
        type.contains("Compost", ignoreCase = true) -> "Compost"
        else -> "Autre"
    }
}

fun getWasteTypeColors(): Map<String, Color> {
    return mapOf(
        "Plastique" to Color(0xFFFFEB3B),
        "Verre" to Color(0xFF4CAF50),
        "Métal" to Color(0xFFF44336),
        "Carton/Papier" to Color(0xFF2196F3),
        "Ménager" to Color(0xFF9E9E9E),
        "Compost" to Color(0xFF795548),
        "Autre" to Color(0xFF673AB7)
    )
}

@Composable
fun Canvas(
    modifier: Modifier = Modifier,
    content: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        content()
    }
}