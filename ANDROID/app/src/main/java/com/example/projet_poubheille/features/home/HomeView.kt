package com.example.projet_poubheille.features.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.projet_poubheille.features.products.list.Product
import com.example.projet_poubheille.data.api.TrashStatusService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeView(
    navController: NavController,
    isDarkTheme: Boolean,
    onScanClick: () -> Unit,
    scannedProducts: List<Product> = emptyList(),
    trashNames: List<String>,
    trashTypes: List<String>,
    onTrashUpdated: (Int, String, String) -> Unit,
    onProductScanned: (Product) -> Unit
) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    var selectedBox by remember { mutableStateOf(0) }
    var showDialogInfoPoubelle by remember { mutableStateOf(false) }
    var editedName by remember { mutableStateOf("") }
    var editedType by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    // États pour la vérification du statut des poubelles
    var isCheckingStatus by remember { mutableStateOf(false) }
    var binStatus by remember { mutableStateOf<String?>(null) }
    var showStatusSnackbar by remember { mutableStateOf(false) }
    var showFullBinDialog by remember { mutableStateOf(false) }


    val trashContents = remember(scannedProducts) {
        val contents = List(3) { mutableListOf<Product>() }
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

    val targetFillLevels = remember(trashContents) {
        trashContents.map { products ->
            if (products.isEmpty()) 0.1f
            else minOf(0.1f + products.size * 0.1f, 0.9f)
        }
    }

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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.height(8.dp))
            // Bouton de vérification de l'état des poubelles
            Button(
                onClick = {
                    coroutineScope.launch {
                        isCheckingStatus = true
                        try {
                            val isFull = TrashStatusService.checkIfBinIsFull()
                            if (isFull) {
                                showFullBinDialog = true
                            } else {
                                binStatus = "La poubelle n'est pas pleine"
                                showStatusSnackbar = true
                                delay(5000)
                                showStatusSnackbar = false
                            }
                        } catch (e: Exception) {
                            binStatus = "Erreur: Impossible de vérifier l'état"
                            showStatusSnackbar = true
                            delay(5000)
                            showStatusSnackbar = false
                        } finally {
                            isCheckingStatus = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isCheckingStatus) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Vérifier",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                    Text(text = "Vérifier l'état des poubelles")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Affichage des 3 derniers produits scannés
            if (scannedProducts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Derniers produits scannés:",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                // Prendre les 3 derniers produits (ou moins s'il y en a moins)
                val recentProducts = scannedProducts.takeLast(minOf(3, scannedProducts.size))

                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    recentProducts.forEach { product ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                product.imageUrl?.let {
                                    AsyncImage(
                                        model = it,
                                        contentDescription = "Image du produit",
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = product.type,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.weight(0.65f)) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 8.dp),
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
                            "Compost" -> Color(0xFF8B4513)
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
                            textColor = textColor
                        )
                    }
                }
            }

            Button(
                onClick = { onScanClick() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(text = "Scanner un code-barres")
            }
        }

        // Affichage du snackbar avec le statut
        if (showStatusSnackbar && binStatus != null) {
            Snackbar(
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Text(text = binStatus!!)
            }
        }
        if (showFullBinDialog) {
            AlertDialog(
                onDismissRequest = { showFullBinDialog = false },
                icon = { Icon(Icons.Default.Warning, contentDescription = "Alerte") },
                title = { Text("Poubelle pleine") },
                text = { Text("Une poubelle est pleine et nécessite d'être vidée.") },
                confirmButton = {
                    Button(onClick = { showFullBinDialog = false }) {
                        Text("Compris")
                    }
                }
            )
        }

    }

    if (showDialogInfoPoubelle) {
        var isEditing by remember { mutableStateOf(false) }
        var showAddItemDialog by remember { mutableStateOf(false) }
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

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = { showAddItemDialog = true }) {
                        Text("Ajouter un déchet")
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
                                onTrashUpdated(
                                    selectedBox,
                                    editedName,
                                    trashTypeOptions[selectedTypeIndex]
                                )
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
        if (showAddItemDialog) {
            var itemName by remember { mutableStateOf("") }
            var itemDescription by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAddItemDialog = false },
                title = { Text("Ajouter un déchet") },
                text = {
                    Column {
                        TextField(
                            value = itemName,
                            onValueChange = { itemName = it },
                            label = { Text("Nom du déchet") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        TextField(
                            value = itemDescription,
                            onValueChange = { itemDescription = it },
                            label = { Text("Description (optionnelle)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Sera ajouté à : ${trashNames[selectedBox]} (${trashTypes[selectedBox]})",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (itemName.isNotEmpty()) {
                                // Créer un nouveau produit et l'ajouter à la liste
                                val manualProduct = Product(
                                    barcode = "manual-${System.currentTimeMillis()}",
                                    name = itemName,
                                    description = itemDescription.ifEmpty { "Ajouté manuellement" },
                                    type = trashTypes[selectedBox],
                                    imageUrl = null
                                )
                                onProductScanned(manualProduct)
                                showAddItemDialog = false
                            }
                        }
                    ) {
                        Text("Ajouter")
                    }
                },
                dismissButton = {
                    Button(onClick = { showAddItemDialog = false }) {
                        Text("Annuler")
                    }
                }
            )
        }
    }
}

@Composable
fun TrashCan(
    fillLevel: Float,
    color: Color,
    name: String,
    itemCount: Int,
    onClick: () -> Unit,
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

        // Corps de la poubelle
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

            if (itemCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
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

        Box(
            modifier = Modifier
                .height(50.dp) // Hauteur fixe (ajuste si besoin)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Row { }
            Text(
                text = name,
                color = textColor,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3
            )
        }
    }
}