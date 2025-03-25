package com.example.projet_poubheille.View

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalDensity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(
    navController: NavController,
    isDarkTheme: Boolean,
    onScanClick: () -> Unit
) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    var selectedBox by remember { mutableStateOf(0) }
    var showDialogInfoPoubelle by remember { mutableStateOf(false) }
    var isSheetVisible by remember { mutableStateOf(false) }

    // Pourcentages pour la hauteur des poubelles
    val pourcentage1 = 0.3f // 30% pour la première Box
    val pourcentage2 = 0.5f // 50% pour la deuxième Box
    val pourcentage3 = 0.7f // 70% pour la troisième Box

    // Shape personnalisée pour la poubelle
    val TrashCanShape = GenericShape { size, _ ->
        val width = size.width
        val height = size.height
        val lidHeight = height * 0.15f // Hauteur du couvercle
        val bodyTop = lidHeight + 10f // Début du corps
        val path = Path().apply {
            moveTo(0f, lidHeight)
            lineTo(width, lidHeight)
            lineTo(width * 0.9f, 0f)
            lineTo(width * 0.1f, 0f)
            close()
            moveTo(0f, bodyTop)
            lineTo(width, bodyTop)
            lineTo(width * 0.9f, height)
            lineTo(width * 0.1f, height)
            close()
        }
        addPath(path)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // TopAppBar
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.secondary),
            title = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isSheetVisible = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Sélectionner", color = Color.Black)
                }
            },
            actions = {
                IconButton(onClick = { navController.navigate("SettingsPage") }) {
                    Icon(Icons.Default.Settings, contentDescription = "Paramètres", tint = Color.Black)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Affichage de la feuille dynamique (Sheet)
        AnimatedVisibility(
            visible = isSheetVisible,
            enter = androidx.compose.animation.slideInVertically(
                initialOffsetY = { -it },
                animationSpec = tween(durationMillis = 300)
            ),
            exit = androidx.compose.animation.slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = tween(durationMillis = 300)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.Gray, shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.align(alignment = Alignment.TopCenter)) {
                    Text("Option 1", color = Color.White, modifier = Modifier.clickable { isSheetVisible = false })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Option 2", color = Color.White, modifier = Modifier.clickable { isSheetVisible = false })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Option 3", color = Color.White, modifier = Modifier.clickable { isSheetVisible = false })
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.clickable { isSheetVisible = false }) {
                        Row {
                            Text("Fermer")
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Fermer", tint = Color.White)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Row contenant les 3 Box
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // BoxWithConstraints pour obtenir les dimensions parent
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)  // La hauteur globale de la Row
            ) {
                val rowHeight = maxHeight // Récupère la hauteur disponible pour la Row

                // Conversion de rowHeight en pixels
                with(LocalDensity.current) {
                    // Row contenant les Box colorées
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Dynamisation des Box en fonction de la hauteur parent
                        listOf(pourcentage1, pourcentage2, pourcentage3).forEachIndexed { index, pourcentage ->
                            Box(
                                modifier = Modifier
                                    .size(120.dp, (rowHeight.value * pourcentage).dp)  // Calcul de la hauteur dynamique
                                    .background(color = when (index) {
                                        0 -> Color.Red
                                        1 -> Color.Green
                                        else -> Color.Blue
                                    })
                                    .border(
                                        width = 4.dp,
                                        color = when (index) {
                                            0 -> Color.Black
                                            1 -> Color.Green
                                            else -> Color.Blue
                                        },
                                        shape = TrashCanShape
                                    )
                                    .clip(TrashCanShape)
                                    .clickable {
                                        selectedBox = index + 1
                                        showDialogInfoPoubelle = true
                                    }.align(alignment = Alignment.Bottom)
                            )
                        }
                    }
                }
            }

            // Bouton pour scanner un code-barres
            Button(
                onClick = { onScanClick() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(text = "Scanner un code-barres")
            }
        }
    }

    // Affichage du pop-up de la poubelle sélectionnée
    if (showDialogInfoPoubelle) {
        AlertDialog(
            onDismissRequest = { showDialogInfoPoubelle = false },
            title = { Text("Options pour la poubelle $selectedBox") },
            text = {
                Column {
                    TextButton(onClick = { showDialogInfoPoubelle = false }) {
                        Text("Afficher le contenu de la poubelle")
                    }
                    TextButton(onClick = { showDialogInfoPoubelle = false }) {
                        Text("Option 2")
                    }
                    TextButton(onClick = { showDialogInfoPoubelle = false }) {
                        Text("Option 3")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showDialogInfoPoubelle = false }) {
                    Text("Fermer")
                }
            }
        )
    }
}

