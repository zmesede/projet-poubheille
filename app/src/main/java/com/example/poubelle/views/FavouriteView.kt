package com.example.poubelle.views


import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController

@Composable
fun FavouriteView(
    navController: NavController
){
    Text(
        text = "Affichage des données sur la poubelle scannée précédement",
        color = Color.White)

}