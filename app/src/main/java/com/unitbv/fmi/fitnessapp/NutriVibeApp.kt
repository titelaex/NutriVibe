package com.unitbv.fmi.fitnessapp

import android.app.Application
import com.unitbv.fmi.fitnessapp.di.AppContainer

/** Clasa Application: se creeaza o singura data per proces, inaintea oricarei Activity. */
class NutriVibeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
