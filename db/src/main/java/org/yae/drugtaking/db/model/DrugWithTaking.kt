package org.yae.drugtaking.db.model

import java.util.Date

data class DrugWithTaking(var name:String? = null,
                          var lastTakingDate: Date? = null)