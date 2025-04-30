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
        Spacer(modifier = Modifier.height(8.dp))

        val members = listOf(
            "https://www.linkedin.com/in/r%C3%A9mi-hoched%C3%A9-6a2666217/",
            "https://www.linkedin.com/in/ilan-hoquidant-b7a1a632b/",
            "https://www.linkedin.com/in/nathan-maillard5/",
            "https://www.linkedin.com/in/zacharie-sede-09b7a422a/"
        )

        val membersName = listOf(
            "Rémi HOCHEDE",
            "Ilan HOQUIDANT",
            "Nathan MAILLARD",
            "Zacharie SEDE"
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isDarkTheme) {
                members.forEach { url ->
                    Image(
                        painter = painterResource(id = R.drawable.linkedin_logo_w),
                        contentDescription = "LinkedIn",
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                    )
                }
            } else {
                members.forEach { url ->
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
            }
        }
    }}
