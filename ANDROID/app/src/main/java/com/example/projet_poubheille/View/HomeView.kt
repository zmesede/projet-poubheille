package com.example.projet_poubheille.View

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@Composable
fun HomeView(
    navController: NavController,
    isDarkTheme: Boolean,
    onScanClick: () -> Unit,
    scannedProducts: List<Product> = emptyList() // Ajouter ce paramètre
) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    var selectedBox by remember { mutableStateOf(0) }
    var showDialogInfoPoubelle by remember { mutableStateOf(false) }
    val trashNames = remember { mutableStateListOf("Poubelle 1", "Poubelle 2", "Poubelle 3") }
    var editedName by remember { mutableStateOf("") }

    // Répartir les produits scannés entre les 3 poubelles (pour test)
    val trashContents = remember(scannedProducts) {
        List(3) { _ -> scannedProducts.toList() }
    }

    // Recalculer le niveau de remplissage en fonction du nombre de produits
    val targetFillLevels = remember(scannedProducts) {
        if (scannedProducts.isEmpty()) {
            listOf(0.1f, 0.1f, 0.1f)
        } else {
            // Minimum 0.1, maximum 0.9, croît avec le nombre de produits
            val baseLevel = (0.1f + minOf(scannedProducts.size * 0.1f, 0.8f))
            listOf(baseLevel, baseLevel, baseLevel)
        }
    }

    // Animation du remplissage
    val animatedFillLevels = targetFillLevels.map { target ->
        var animatedValue by remember { mutableStateOf(0f) }
        val animation = animateFloatAsState(
            targetValue = animatedValue,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )

        LaunchedEffect(target) {
            delay(300) // Petit délai avant le début
            animatedValue = target
        }

        animation.value
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Ajouter une zone pour voir combien de produits ont été scannés
        if (scannedProducts.isNotEmpty()) {
            Text(
                text = "${scannedProducts.size} produit(s) scanné(s) et ajouté(s) aux poubelles",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            // Poubelles avec animation
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 32.dp),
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
                        name = "${trashNames[index]} (${trashContents[index].size})", // Afficher le nombre d'articles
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
                                tint = Color.DarkGray
                            )
                        }
                    )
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

    if (showDialogInfoPoubelle) {
        var isEditing by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showDialogInfoPoubelle = false },
            title = { Text("Options pour ${trashNames[selectedBox]}") },
            text = {
                Column {
                    TextButton(onClick = { navController.navigate("ListProductView") }) {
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
                            trashNames[selectedBox] = editedName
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
    icon: @Composable (() -> Unit)? = null
) {
    // Utilisation d'une colonne pour placer la poubelle et le nom sous elle
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(120.dp)  // La largeur de la poubelle
            .clickable { onClick() }
            .padding(bottom = 16.dp)  // Espacement sous chaque poubelle
    ) {
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(200.dp)
                .border(4.dp, Color.Black, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
        ) {
            // Dessin de la poubelle avec un remplissage
            Canvas(modifier = Modifier.matchParentSize()) {
                val fillHeight = size.height * fillLevel
                drawRoundRect(
                    color = color,
                    size = androidx.compose.ui.geometry.Size(size.width, fillHeight),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - fillHeight),
                )
            }

            // Ajout de l'icône au centre de la poubelle
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                ) {
                    icon()
                }
            }
        }

        Text(
            text = name,
            color = Color.Black,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
