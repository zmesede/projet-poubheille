import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.projet_poubheille.View.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PoubelleViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("prefs", Context.MODE_PRIVATE)

    private val _trashNames = MutableStateFlow(
        loadList("trashNames") ?: listOf("Poubelle 1", "Poubelle 2", "Poubelle 3")
    )
    val trashNames: StateFlow<List<String>> = _trashNames.asStateFlow()

    private val _trashTypes = MutableStateFlow(
        loadList("trashTypes") ?: listOf(
            "Recyclable - Plastique",
            "Recyclable - Verre",
            "Recyclable - Métal",
            "Recyclable - Carton/Papier",
            "Déchet Ménager",
            "Compost",
            "À Vérifier")
    )
    val trashTypes: StateFlow<List<String>> = _trashTypes.asStateFlow()

    private val _history = MutableStateFlow<List<ScannedProduct>>(emptyList())
    val history: StateFlow<List<ScannedProduct>> = _history.asStateFlow()

    fun addScan(product: Product) {
        _history.value = listOf(ScannedProduct(product)) + _history.value
    }

    fun updateTrash(index: Int, newName: String, newType: String) {
        val updatedNames = _trashNames.value.toMutableList()
        val updatedTypes = _trashTypes.value.toMutableList()

        updatedNames[index] = newName
        updatedTypes[index] = newType

        _trashNames.value = updatedNames
        _trashTypes.value = updatedTypes

        saveList("trashNames", updatedNames)
        saveList("trashTypes", updatedTypes)
    }

    private fun saveList(key: String, list: List<String>) {
        prefs.edit().putString(key, list.joinToString("|")).apply()
    }

    private fun loadList(key: String): List<String>? {
        return prefs.getString(key, null)?.split("|")
    }
}
data class ScannedProduct(
    val product: Product,
    val timestamp: Long = System.currentTimeMillis()
)
