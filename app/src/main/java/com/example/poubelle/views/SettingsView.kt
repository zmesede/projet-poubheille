package com.example.poubelle.views


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp

@Composable
fun SettingsView(
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit

) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 8.dp)

    ) {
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
                text = "Afficher la liste des appareils enregistrés",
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