package com.example.madicare.di

import com.example.madicare.data.repository.FamilyRepositoryImpl
import com.example.madicare.domain.repository.FamilyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FamilyModule {

    @Binds
    @Singleton
    abstract fun bindFamilyRepository(
        impl: FamilyRepositoryImpl
    ): FamilyRepository
}
