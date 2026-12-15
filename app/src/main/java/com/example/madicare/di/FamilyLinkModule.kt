package com.example.madicare.di

import com.example.madicare.data.repository.FamilyLinkRepositoryImpl
import com.example.madicare.domain.repository.FamilyLinkRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FamilyLinkModule {

    @Binds
    @Singleton
    abstract fun bindFamilyLinkRepository(
        impl: FamilyLinkRepositoryImpl
    ): FamilyLinkRepository
}
