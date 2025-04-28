package com.example.projet_poubheille.View

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@Composable
fun HomeView(
    navController: NavController,
    isDarkTheme: Boolean,
    onScanClick: () -> Unit,
    scannedProducts: List<Product> = emptyList(),
    trashNames: List<String>,
    trashTypes: List<String>,
    onTrashUpdated: (Int, String, String) -> Unit
) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    var selectedBox by remember { mutableStateOf(0) }
    var showDialogInfoPoubelle by remember { mutableStateOf(false) }


    var editedName by remember { mutableStateOf("") }
    var editedType by remember { mutableStateOf("") }

    // Répartir les produits selon leur type
    val trashContents = remember(scannedProducts) {
        // Créer 3 listes vides
        val contents = List(3) { mutableListOf<Product>() }

        // Pour chaque produit, le mettre dans la poubelle correspondante
        scannedProducts.forEach { product ->
            for (i in 0..2) {
                if (product.type == trashTypes[i]) {
                    contents[i].add(product)
                    break
                }
            }
        }

        contents
    }

    // Calculer le niveau de remplissage en fonction du nombre de produits
    val targetFillLevels = remember(trashContents) {
        trashContents.map { products ->
            if (products.isEmpty()) 0.1f
            else minOf(0.1f + products.size * 0.1f, 0.9f)
        }
    }

    // Le reste de votre animation reste le même
    val animatedFillLevels = targetFillLevels.map { target ->
        var animatedValue by remember { mutableStateOf(0f) }
        val animation = animateFloatAsState(
            targetValue = animatedValue,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )

        LaunchedEffect(target) {
            delay(300)
            animatedValue = target
        }

        animation.value
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Afficher les informations sur les produits scannés
        if (scannedProducts.isNotEmpty()) {
            Text(
                text = "${scannedProducts.size} produit(s) scanné(s)",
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
                    val trashColor = when (trashTypes[index]) {
                        "Recyclable - Plastique" -> Color.Yellow
                        "Recyclable - Verre" -> Color.Green
                        "Recyclable - Métal" -> Color.Red
                        "Recyclable - Carton/Papier" -> Color.Blue
                        "Déchet Ménager" -> Color.Gray
                        "Compost" -> Color(0xFF8B4513) // Marron
                        else -> Color.DarkGray
                    }

                    TrashCan(
                        fillLevel = fillLevel,
                        color = trashColor,
                        name = "${trashNames[index]}\n(${trashTypes[index]})",
                        itemCount = trashContents[index].size,
                        onClick = {
                            selectedBox = index
                            editedName = trashNames[index]
                            editedType = trashTypes[index]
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

        // Bouton pour scanner
        Button(
            onClick = { onScanClick() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(text = "Scanner un code-barres")
        }
    }

    // Dialogue pour modifier les propriétés de la poubelle
    if (showDialogInfoPoubelle) {
        var isEditing by remember { mutableStateOf(false) }
        val trashTypeOptions = listOf(
            "Recyclable - Plastique",
            "Recyclable - Verre",
            "Recyclable - Métal",
            "Recyclable - Carton/Papier",
            "Déchet Ménager",
            "Compost",
            "À Vérifier"
        )
        var selectedTypeIndex by remember { mutableStateOf(trashTypeOptions.indexOf(trashTypes[selectedBox])) }

        AlertDialog(
            onDismissRequest = { showDialogInfoPoubelle = false },
            title = { Text("Options pour ${trashNames[selectedBox]}") },
            text = {
                Column {
                    Text(
                        text = "Type actuel: ${trashTypes[selectedBox]}",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Contient ${trashContents[selectedBox].size} produit(s)",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = {
                        navController.navigate("ListProductView/${selectedBox}")
                    }) {
                        Text("Afficher le contenu de la poubelle")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = { isEditing = true }) {
                        Text("Modifier la poubelle")
                    }

                    if (isEditing) {
                        Spacer(modifier = Modifier.height(8.dp))

                        TextField(
                            value = editedName,
                            onValueChange = { editedName = it },
                            label = { Text("Nom") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Sélectionner le type de déchets:")

                        // Afficher les options de type en liste radio
                        trashTypeOptions.forEachIndexed { index, type ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTypeIndex = index }
                                    .padding(vertical = 8.dp)
                            ) {
                                RadioButton(
                                    selected = index == selectedTypeIndex,
                                    onClick = { selectedTypeIndex = index }
                                )
                                Text(text = type)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                onTrashUpdated(selectedBox, editedName, trashTypeOptions[selectedTypeIndex])
                                isEditing = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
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

// Mise à jour de TrashCan pour afficher le nombre d'éléments
@Composable
fun TrashCan(
    fillLevel: Float,
    color: Color,
    name: String,
    itemCount: Int,
    onClick: () -> Unit,
    icon: @Composable (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() }
            .padding(bottom = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(200.dp)
                .border(4.dp, Color.Black, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val fillHeight = size.height * fillLevel
                drawRoundRect(
                    color = color,
                    size = androidx.compose.ui.geometry.Size(size.width, fillHeight),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - fillHeight),
                )
            }

            if (icon != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                ) {
                    icon()
                }
            }

            // Ajouter le nombre d'éléments dans un cercle
            if (itemCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(24.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = itemCount.toString(),
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Text(
            text = name,
            color = Color.Black,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}
