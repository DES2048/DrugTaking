package org.yae.drugtaking.utils

import org.ocpsoft.prettytime.PrettyTime

import java.text.SimpleDateFormat
import java.util.Date

private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

fun Date?.toPretty():String {
    return if( this !=null) PrettyTime().format(this) else ""
}
fun Date?.formatDate():String {
        return if (this != null) dateFormat.format(this) else ""
}