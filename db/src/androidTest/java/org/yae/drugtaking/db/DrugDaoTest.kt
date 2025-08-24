package org.yae.drugtaking.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.yae.drugtaking.db.dao.DrugDao
import org.yae.drugtaking.db.model.Drug
import java.io.IOException
import kotlin.jvm.Throws
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class DrugDaoTest {
    private lateinit var drugDao: DrugDao
    private lateinit var drugDb: DrugDb

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        drugDb = Room.inMemoryDatabaseBuilder(context, DrugDb::class.java).build()
        drugDao = drugDb.drugDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        drugDb.close()
    }

    @Test
    fun testInsertDrug() = runBlocking {
        val drug = Drug("simple drug")
        val drugId = drugDao.addDrug(drug)

        assertTrue(drugId > 0)

        val drugFromDb = drugDao.getDrug(drugId)
        assertEquals(drugId, drugFromDb.id)
        assertEquals(drug.name, drugFromDb.name)
    }
}