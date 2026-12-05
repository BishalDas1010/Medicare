package com.example.madicare.encryption

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Dependency Injection Module for Security & Encryption components.
 *
 * WHY: Hilt needs to know how to instantiate classes that don't use @Inject constructor
 * or require external parameters (like Android Context). This module provides the
 * singleton instance of [EncryptionManager] across the entire app lifecycle.
 */
@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    /**
     * Provides a singleton instance of [EncryptionManager].
     *
     * @param context The application context provided safely by Hilt via @ApplicationContext.
     * @return A shared singleton [EncryptionManager] used by [com.example.madicare.DATABASE.MedicareRepository].
     */
    @Provides
    @Singleton
    fun provideEncryptionManager(
        @ApplicationContext context: Context
    ): EncryptionManager {
        return EncryptionManager(context)
    }
}
