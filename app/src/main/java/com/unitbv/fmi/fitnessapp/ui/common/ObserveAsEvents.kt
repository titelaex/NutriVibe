package com.unitbv.fmi.fitnessapp.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Colecteaza evenimentele "one-shot" (snackbar, navigare) trimise de ViewModel printr-un Channel.
 * - repeatOnLifecycle(STARTED): nu procesam evenimente cand ecranul nu e vizibil;
 * - Dispatchers.Main.immediate: evenimentul nu se pierde intre doua stari ale lifecycle-ului
 *   (ex. in timpul rotirii ecranului).
 */
@Composable
fun <T> ObserveAsEvents(events: Flow<T>, onEvent: suspend (T) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(events, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                events.collect { onEvent(it) }
            }
        }
    }
}
