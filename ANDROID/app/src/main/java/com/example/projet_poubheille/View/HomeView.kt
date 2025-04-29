package com.example.projet_poubheille.View

import PoubelleViewModel
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.projet_poubheille.Navigation
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel




@Composable
fun HomeView(
    navController: NavController,
    isDarkTheme: Boolean,
    onScanClick: () -> Unit,
    viewModel: PoubelleViewModel = viewModel()
) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    var selectedBox by remember { mutableStateOf(0) }
    var showDialogInfoPoubelle by remember { mutableStateOf(false) }
    val trashNames by viewModel.trashNames.collectAsState()
    var editedName by remember { mutableStateOf("") }

    val recentHistory = listOf(
        HistoryItem("28/04/2025", "Bouteille en plastique", 3),
        HistoryItem("27/04/2025", "Restes alimentaires", 2),
        HistoryItem("27/04/2025", "Canette", 3)
    )
    // Remplissage des poubelles (entre 0f et 1f)
    val targetFillLevels = listOf(0.3f, 0.5f, 0.7f)

    // Animation du remplissage
    val animatedFillLevels = targetFillLevels.map { target ->
        var animatedValue by remember { mutableStateOf(0f) }
        val animation = animateFloatAsState(
            targetValue = animatedValue,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )

        LaunchedEffect(Unit) {
            delay(300) // Petit délai avant le début
            animatedValue = target
        }

        animation.value
    }
    Column(modifier = Modifier.fillMaxSize()) {
        TextButton(onClick = {navController.navigate("HistoryView")}){
            Text("Historique", modifier = Modifier.weight(1f).fillMaxWidth())
            Icon(Icons.Default.ArrowForwardIos, "Historyview")
        }
        // Historique récent (mocké)
        Spacer(modifier = Modifier.height(8.dp))

        recentHistory.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Produit : ${item.productName}", style = MaterialTheme.typography.bodyLarge)
                    Text(text = "Poubelle : ${trashNames[item.trashType-1]}", style = MaterialTheme.typography.bodySmall)
                    Text(text = "Date : ${item.date}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.weight(0.65f)) {
            // Poubelles avec animation
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                animatedFillLevels.forEachIndexed { index, fillLevel ->
                    TrashCan(
                        fillLevel = fillLevel,
                        color = when (index) {
                            0 -> Color.Red
                            1 -> Color.Green
                            else -> Color.Blue
                        },
                        name = trashNames[index],
                        onClick = {
                            selectedBox = index
                            editedName = trashNames[index]
                            showDialogInfoPoubelle = true
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Poubelle",
                                modifier = Modifier.size(24.dp),
                                tint = Color.Black
                            )
                        },
                        textColor = textColor
                    )
                }
            }
        }


        // Bouton pour scanner un code-barres
        Button(
            onClick = { onScanClick() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(text = "Scanner un code-barres")
        }
    }

    if (showDialogInfoPoubelle) {
        var isEditing by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showDialogInfoPoubelle = false },
            title = { Text("Options pour ${trashNames[selectedBox]}") },
            text = {
                Column {
                    TextButton(onClick = {
                        navController.navigate("ListProductView/$selectedBox")
                        showDialogInfoPoubelle = false}) {
                        Text("Afficher le contenu de la poubelle")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = { isEditing = true }) {
                        Text("Renommer la poubelle")
                    }

                    if (isEditing) {
                        TextField(
                            value = editedName,
                            onValueChange = { editedName = it },
                            label = { Text("Nom") }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(onClick = {
                            viewModel.updateTrashName(selectedBox, editedName)
                            isEditing = false
                        }) {
                            Text("Sauvegarder")
                        }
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

@Composable
fun TrashCan(
    fillLevel: Float,
    color: Color,
    name: String,
    onClick: () -> Unit,
    icon: @Composable (() -> Unit)? = null,
    textColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() }
            .padding(bottom = 16.dp)
    ) {
        // Couvercle bombé avec poignée
        Box(
            modifier = Modifier
                .width(110.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color(0xFF444444))
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(4.dp)
                    .background(Color.Gray, RoundedCornerShape(2.dp))
                    .align(Alignment.TopCenter)
                    .offset(y = 4.dp)
            )
        }

        // Corps
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(260.dp)
                .border(2.dp, textColor, RoundedCornerShape(6.dp))
                .clip(RoundedCornerShape(6.dp))
                .background(Color.LightGray)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val fillHeight = size.height * fillLevel
                drawRoundRect(
                    color = color,
                    size = androidx.compose.ui.geometry.Size(size.width, fillHeight),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - fillHeight)
                )
            }

            icon?.let {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(8.dp)
                ) {
                    it()
                }
            }
        }

        // Pied de la poubelle
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(8.dp)
                .background(Color(0xFF444444), RoundedCornerShape(4.dp))
        )

        // Pédale
        Box(
            modifier = Modifier
                .offset(y = (-4).dp)
                .width(32.dp)
                .height(10.dp)
                .background(Color.LightGray, RoundedCornerShape(4.dp))
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Nom de la poubelle
        Text(
            text = name,
            color = textColor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


