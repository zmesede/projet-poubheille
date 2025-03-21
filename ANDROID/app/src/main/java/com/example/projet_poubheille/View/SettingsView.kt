package com.example.projet_poubheille.View

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun SettingsView(
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit,
    navController: NavController

) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 8.dp)

    ) {
        Row (verticalAlignment = Alignment.CenterVertically){
              Box(modifier = Modifier.padding(8.dp).clickable { navController.navigate("HomePage") })
            Icon(Icons.Default.ArrowBack, "Retour", tint = textColor)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Mode sombre",
                modifier = Modifier.weight(1f),
                color = textColor)
            Switch(
                checked = isDarkTheme,
                onCheckedChange = onThemeUpdated
            )
        }
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
        )
        {
            Text(
                text = "Gérer la liste des appareils enregistrés",
                modifier = Modifier.weight(1f),
                color = textColor)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        )
        {
            Text(
                text = " Se déconnecter",
                modifier = Modifier.weight(1f),
                color = Color.Red)
        }
    }
}