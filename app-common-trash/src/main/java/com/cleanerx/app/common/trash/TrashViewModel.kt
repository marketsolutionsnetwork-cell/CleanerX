package com.cleanerx.app.common.trash

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cleanerx.app.common.trash.db.TrashDatabase
import com.cleanerx.app.common.trash.models.TrashEntry
import com.cleanerx.app.common.trash.models.TrashManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TrashViewModel(
    private val app: Application,
    private val db: TrashDatabase,
    private val trashManager: TrashManager
) : AndroidViewModel(app) {

    private val _entries = MutableLiveData<List<TrashEntry>>(emptyList())
    val entries: LiveData<List<TrashEntry>> = _entries

    fun load() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = db.trashDao().getAll()
            _entries.postValue(list)
        }
    }

    fun restore(entry: TrashEntry, onDone: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = trashManager.restore(entry.id)
            if (ok) load()
            onDone(ok)
        }
    }

    fun delete(entry: TrashEntry, onDone: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = trashManager.deletePermanently(entry.id)
            if (ok) load()
            onDone(ok)
        }
    }

    fun emptyAll(onDone: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val all = db.trashDao().getAll()
                all.forEach { trashManager.deletePermanently(it.id) }
                load()
                onDone(true)
            } catch (t: Throwable) {
                onDone(false)
            }
        }
    }
}

class TrashViewModelFactory(
    private val app: Application, private val db: TrashDatabase, private val manager: TrashManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrashViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return TrashViewModel(app, db, manager) as T
        }
        throw IllegalArgumentException("Unknown VM class")
    }
}
