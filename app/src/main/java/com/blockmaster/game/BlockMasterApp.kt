package com.blockmaster.game

import android.app.Application

/**
 * Application class for Block Master.
 * Provides a global context if needed for future extensions.
 */
class BlockMasterApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: BlockMasterApp
            private set
    }
}
