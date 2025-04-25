import android.app.Application
import android.content.Context
import androidx.lifecycle.*
import com.example.projet_poubheille.PoubelleDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PoubelleViewModel(application: Application) : AndroidViewModel(application) {
        private val _trashNames = MutableStateFlow(
            loadTrashNames() ?: mutableListOf("Poubelle 1", "Poubelle 2", "Poubelle 3")
        )
        val trashNames: StateFlow<List<String>> = _trashNames.asStateFlow()

        fun updateTrashName(index: Int, newName: String) {
            val updated = _trashNames.value.toMutableList()
            updated[index] = newName
            _trashNames.value = updated
            saveTrashNames(updated)
        }

        private fun saveTrashNames(list: List<String>) {
            val prefs = getApplication<Application>().getSharedPreferences("prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("trashNames", list.joinToString("|")).apply()
        }

        private fun loadTrashNames(): MutableList<String>? {
            val prefs = getApplication<Application>().getSharedPreferences("prefs", Context.MODE_PRIVATE)
            return prefs.getString("trashNames", null)?.split("|")?.toMutableList()
        }
    }

