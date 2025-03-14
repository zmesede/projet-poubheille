package com.example.poubelle.views


import android.widget.Toast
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext



@Composable
fun FavouriteView(
    navController: NavController
){
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
   Box( modifier = Modifier.fillMaxSize()
   ){
       Row(
           modifier = Modifier
               .fillMaxWidth()
               .height(300.dp)
               .align(Alignment.BottomCenter)
               .padding(20.dp)
           ,
           horizontalArrangement = Arrangement.spacedBy(16.dp)
       ) {
           Box(
               modifier = Modifier
                   .weight(1f)
                   .fillMaxHeight()
                   .border(3.dp,Color.Red)
                   .clickable {
                       showDialog = true
                   }
           )
           Box(
               modifier = Modifier
                   .weight(1f)
                   .fillMaxHeight()
                   .border(3.dp,Color.Green)
                   .clickable {
                       showDialog = true
                   }
           )
           Box(
               modifier = Modifier
                   .weight(1f)
                   .fillMaxHeight()
                   .border(3.dp,Color.Blue)
                   .clickable {
                       showDialog = true
                   }
           )
       }
   }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Options pour la poubelle ") },
            text = {
                Column {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Afficher le contenue de la poubelle")
                    }
                    TextButton(onClick = { showDialog = false }) {
                        Text("Option 2")
                    }
                    TextButton(onClick = { showDialog = false }) {
                        Text("Option 3")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }
}