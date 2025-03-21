package com.example.projet_poubheille.View

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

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

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary),
            title = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isSheetVisible = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Sélectionner", color = Color.White)
                }
            },
            actions = {
                IconButton(onClick = { navController.navigate("SettingsPage") }) {
                    Icon(Icons.Default.Settings, contentDescription = "Paramètres", tint = Color.White)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = isSheetVisible,
            enter = androidx.compose.animation.slideInVertically(
                initialOffsetY = { -it }, // Slide du haut vers le bas
                animationSpec = tween(durationMillis = 300)
            ),
            exit = androidx.compose.animation.slideOutVertically(
                targetOffsetY = { -it }, // Slide vers le haut pour disparaître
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
                Column (modifier = Modifier.align(alignment = Alignment.TopCenter)){
                    Text("Option 1", color = Color.White, modifier = Modifier.clickable { isSheetVisible = false })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Option 2", color = Color.White, modifier = Modifier.clickable { isSheetVisible = false })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Option 3", color = Color.White, modifier = Modifier.clickable { isSheetVisible = false })
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.clickable {isSheetVisible = false }) {
                        Row {
                            Text("Fermer")
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Fermer", tint = Color.White)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Row contenant les 3 Box colorées
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                (1..3).forEach { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp)
                            .fillMaxHeight()
                            .background(
                                when (index) {
                                    1 -> Color.Red
                                    2 -> Color.Green
                                    else -> Color.Blue
                                },
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable {
                                selectedBox = index
                                showDialogInfoPoubelle = true
                            }
                    )
                }
            }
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

    // Affichage du pop-up des poubelles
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
