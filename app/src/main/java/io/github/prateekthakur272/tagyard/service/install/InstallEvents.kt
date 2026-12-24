package io.github.prateekthakur272.tagyard.service.install

import android.content.Intent
import io.github.prateekthakur272.tagyard.domain.model.InstallState
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Process-wide meeting point of the installer and the system's status receiver. */
@Singleton
class InstallEvents @Inject constructor() {
    private val mutableStates = MutableStateFlow<Map<String, InstallState>>(emptyMap())
    val states = mutableStates.asStateFlow()

    /** The system's confirmation screen, per app id, until the UI shows it. */
    val confirmations = ConcurrentHashMap<String, Intent>()

    /** Completed when the session with that id reaches a final status. */
    val sessions = ConcurrentHashMap<Int, CompletableDeferred<Unit>>()

    fun set(appId: String, state: InstallState?) {
        mutableStates.update { if (state == null) it - appId else it + (appId to state) }
        if (state != InstallState.AwaitingConfirmation) confirmations.remove(appId)
    }
}
