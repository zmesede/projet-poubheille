package com.example.poubelle.views

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeView(
    navController: NavController
){
    Button(onClick = { navController.navigate("CameraPage") },
        modifier = Modifier.fillMaxWidth()
        .padding(6.dp),
        ){

    }
}