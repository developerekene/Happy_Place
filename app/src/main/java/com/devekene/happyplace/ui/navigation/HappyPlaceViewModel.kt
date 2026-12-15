package com.devekene.happyplace.ui.navigation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.devekene.happyplace.data.local.DecryptedMessage
import com.devekene.happyplace.data.local.HappyPlaceDatabase
import com.devekene.happyplace.data.local.HappyPlaceRepository
import com.devekene.happyplace.data.local.PreferencesManager
import com.devekene.happyplace.security.CryptoManager
import com.devekene.happyplace.store.AppAction
import com.devekene.happyplace.store.AppState
import com.devekene.happyplace.store.HappyPlaceReduxStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * ViewModel hosting the single HappyPlaceReduxStore for lifecycle survival.
 */
class HappyPlaceViewModel(
    repository: HappyPlaceRepository
) : ViewModel() {

    val store = HappyPlaceReduxStore(
        repository = repository,
        scope = viewModelScope
    )

    val state: StateFlow<AppState> = store.state

    fun dispatch(action: AppAction) {
        store.dispatch(action)
    }

    fun observeThreadMessages(threadId: String): Flow<List<DecryptedMessage>> =
        store.observeThreadMessages(threadId)

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val db = HappyPlaceDatabase.getInstance(appContext)
            val prefs = PreferencesManager(appContext)
            val crypto = CryptoManager()
            return HappyPlaceViewModel(HappyPlaceRepository(db, prefs, crypto)) as T
        }
    }
}
