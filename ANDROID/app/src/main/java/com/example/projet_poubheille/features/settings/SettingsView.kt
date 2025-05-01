import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.projet_poubheille.R

@Composable
fun SettingsView(
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit,
) {
    val textColor = if (isDarkTheme) Color.White else Color.Black
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Toggle sombre
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mode sombre",
                modifier = Modifier.weight(1f),
                color = textColor
            )
            Switch(
                checked = isDarkTheme,
                onCheckedChange = onThemeUpdated
            )
        }

        // Icône GitHub
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(vertical = 8.dp)
                .clickable {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/HEI-ITI4-Android/projet-poubheille")
                    )
                    context.startActivity(intent)
                }
        ) { if (isDarkTheme){
            Image(
                painter = painterResource(id = R.drawable.github_logo),
                contentDescription = "GitHub",
                modifier = Modifier
                    .size(40.dp)
                    .padding(end = 8.dp)
            )} else {
                Image(
                painter = painterResource(id = R.drawable.github_logo_b),
                contentDescription = "GitHub",
                modifier = Modifier
                    .size(40.dp)
                    .padding(end = 8.dp)
            )
        }
            Text("Voir le projet sur GitHub", color = textColor)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Liens LinkedIn des membres
        Text("Membres de l’équipe :", color = textColor)
        Spacer(modifier = Modifier.height(24.dp))

        val members = listOf(
            Pair("https://www.linkedin.com/in/r%C3%A9mi-hoched%C3%A9-6a2666217/","Rémi HOCHEDE"),
            Pair("https://www.linkedin.com/in/ilan-hoquidant-b7a1a632b/", "Ilan HOQUIDANT"),
            Pair("https://www.linkedin.com/in/nathan-maillard5/","Nathan MAILLARD"),
            Pair("https://www.linkedin.com/in/zacharie-sede-09b7a422a/","Zacharie SEDE")
        )


        Row (
            modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            members.forEach { (url,nom) ->
                val nameParts = nom.split(" ", limit = 2)
                val displayName = if (nameParts.size == 2) {
                    "${nameParts[0]}\n${nameParts[1]}"
                } else {
                    nom
                }
                Column (
                    horizontalAlignment = Alignment.CenterHorizontally,
                    ){
                        Spacer(modifier = Modifier.height(4.dp))
                        if (isDarkTheme) {
                        Image(
                        painter = painterResource(id = R.drawable.linkedin_logo_w),
                        contentDescription = "LinkedIn",
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                    ) } else {

                    Image(
                        painter = painterResource(id = R.drawable.linkedin_logo_b),
                        contentDescription = "LinkedIn",
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                    )

            }
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(displayName, color = textColor, textAlign = TextAlign.Center)
        }
            }
        }
    }
}
