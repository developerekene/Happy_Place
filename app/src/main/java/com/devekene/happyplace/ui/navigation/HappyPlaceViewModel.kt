package com.devekene.happyplace.ui.navigation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.devekene.happyplace.data.local.DecryptedMessage
import com.devekene.happyplace.data.remote.FirestoreHappyPlaceRepository
import com.devekene.happyplace.store.AppAction
import com.devekene.happyplace.store.AppState
import com.devekene.happyplace.store.HappyPlaceReduxStore
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Per-authenticated-user ViewModel hosting the Cloud Firestore-backed HappyPlaceReduxStore.
 * Instantiated inside `key(firebaseUser.uid)` so switching accounts or signing out guarantees
 * clean Firestore listener teardown and fresh state isolation.
 */
class HappyPlaceViewModel(
    repository: FirestoreHappyPlaceRepository,
    firebaseUser: FirebaseUser
) : ViewModel() {

    val store = HappyPlaceReduxStore(
        repository = repository,
        firebaseUser = firebaseUser,
        scope = viewModelScope
    )

    val state: StateFlow<AppState> = store.state

    fun dispatch(action: AppAction) {
        store.dispatch(action)
    }

    fun observeThreadMessages(threadId: String): Flow<List<DecryptedMessage>> =
        store.observeThreadMessages(threadId)

    fun prepareForSignOut() {
        store.cancelListeners()
    }

    override fun onCleared() {
        store.cancelListeners()
        super.onCleared()
    }

    class Factory(
        private val context: Context,
        private val firebaseUser: FirebaseUser
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repository = FirestoreHappyPlaceRepository(context.applicationContext)
            return HappyPlaceViewModel(repository, firebaseUser) as T
        }
    }
}
