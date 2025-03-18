package com.example.projet_poubheille.View

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeView(navController: NavController, isDarkTheme: Boolean)
{
    val textColor = if (isDarkTheme) Color.White else Color.Black
    var selectedBox by remember { mutableStateOf(0) }
    var showDialogInfoPoubelle by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
        ,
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
                        .border(
                            3.dp,
                            when (index) {
                                1 -> Color.Red
                                2 -> Color.Green
                                else -> Color.Blue
                            }
                        )
                        .clickable {
                            selectedBox = index
                            showDialogInfoPoubelle = true
                        }
                )
            }
        }
        Button(
            onClick = onScanClick,
            modifier = Modifier.align(Alignment.End).fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(text = "Scanner un code-barres")
            }
        }
    }

    // Affichage du pop-up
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
