package org.yae.drugtaking.db.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.yae.drugtaking.db.DrugDb
import org.yae.drugtaking.db.dao.DrugDao
import org.yae.drugtaking.db.dao.DrugTakingDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DaosModule {

    @Provides
    @Singleton
    fun provideDrugDao(drugDb:DrugDb):DrugDao = drugDb.drugDao()

    @Provides
    @Singleton
    fun provideDrugTakingDao(drugDb: DrugDb):DrugTakingDao = drugDb.drugTakingDao()
}