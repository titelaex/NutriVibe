package com.unitbv.fmi.fitnessapp.ui.common

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.unitbv.fmi.fitnessapp.NutriVibeApp
import com.unitbv.fmi.fitnessapp.di.AppContainer

/** Scurtatura folosita in factory-urile ViewModel-urilor pentru a lua AppContainer-ul. */
fun CreationExtras.appContainer(): AppContainer =
    (checkNotNull(this[APPLICATION_KEY]) { "Application lipsa din CreationExtras" } as NutriVibeApp).container
