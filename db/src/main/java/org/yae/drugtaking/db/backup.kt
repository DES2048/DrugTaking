package org.yae.drugtaking.db

import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import org.yae.drugtaking.db.model.Drug
import org.yae.drugtaking.db.model.DrugTakingEntity
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DrugDbBackupService @Inject constructor(private val drugDb: DrugDb) {
    private val dateFormat = SimpleDateFormat("y-M-d H:m:s")
    suspend fun backup(out: OutputStream) {
        // create  root json object
        val root = JSONObject()
        // write header
        root.put("version", 1)

        // get list of drugs
        val drugsArray = JSONArray()
        drugDb.drugDao().getDrugs().first().also { drugs ->
            for (drug in drugs) {
                val obj = JSONObject()
                obj.put("id", drug.id)
                obj.put("name", drug.name)
                if (drug.lastTakingDate != null) {
                    //obj.put("last_taking_date", dateFormat.format(drug.lastTakingDate))
                    obj.put("last_taking_date", drug.lastTakingDate!!.time)
                }

                drugsArray.put( obj)
            }
        }
        // write drugs to json object
        root.put("drugs", drugsArray)

        // get list of drug takings
        val takingsArray = JSONArray()
        val drugTakings = drugDb.drugTakingDao().listDrugTakings()
        for (taking in drugTakings) {
            val obj = JSONObject()
            obj.put("id", taking.id)
            obj.put("drug_id", taking.drugId)
            //obj.put("taking_date", dateFormat.format(taking.getTakingDate()))
            obj.put("taking_date", taking.getTakingDate().time)
            takingsArray.put( obj)
        }
        // write takings to json
        root.put("takings", takingsArray)

        // write json object to file
        out.write(root.toString().toByteArray())
    }

    suspend fun restore(source:String) {
        // delete all drugs
        drugDb.drugDao().deleteAll()

        // create json object
        // TODO catch err
        val json = JSONObject(source)
        // TODO create map for drugs
        val jsonDrugs = json.getJSONArray("drugs")
        for (i in 0 until jsonDrugs.length())
        {
            val obj = jsonDrugs.getJSONObject(i)
            val drug = Drug(obj.getString("name"))
            drug.id = obj.getLong("id")
            val lastTakingDateStr = obj.optLong("last_taking_date")
            if (lastTakingDateStr != 0L) {
                drug.lastTakingDate = Date(lastTakingDateStr) //dateFormat.parse(lastTakingDateStr)
            }
            drugDb.drugDao().addDrug(drug)
        }

        // read drug takings if any
            val jsonDrugTakings = json.getJSONArray("takings")
            for (i in 0 until jsonDrugTakings.length()) {
                val obj = jsonDrugTakings.getJSONObject(i)
                val drugTaking = DrugTakingEntity(
                    drugId = obj.getLong("drug_id"),
                    takingDate = Date(obj.getLong("taking_date")) //dateFormat.parse(obj.getString("taking_date"))
                )
                drugTaking.id = obj.getLong("id")
                drugDb.drugTakingDao().addDrugTaking(drugTaking)
            }
    }
}

