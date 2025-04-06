package org.yae.drugtaking.db.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.yae.drugtaking.db.DRUG_DB_NAME
import org.yae.drugtaking.db.DrugDb
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DbModule {

    @Provides
    @Singleton
    fun provideDrugDb(@ApplicationContext context:Context):DrugDb
        = Room.databaseBuilder(context,DrugDb::class.java, DRUG_DB_NAME).build()
}