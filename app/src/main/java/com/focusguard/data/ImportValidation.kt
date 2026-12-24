package com.focusguard.data

import org.json.JSONArray
import org.json.JSONObject

private fun JSONArray?.objects() = if (this == null) emptyList() else List(length()) { getJSONObject(it) }

/** Throws before anything is written if the file is too large, the wrong version or holds bad records. */
fun validateBackup(text: String): JSONObject {
    require(text.length <= 5_000_000) { "File too large" }
    val o = JSONObject(text)
    require(o.getInt("version") == 1) { "Unsupported version" }
    val starts = o.optJSONArray("sessions").objects().map {
        require(it.getLong("start") > 0 && it.getLong("end") >= 0)
        require(it.getLong("focused") in 0..it.getLong("planned"))
        it.getLong("start")
    }
    require(starts.size == starts.toSet().size) { "Duplicate sessions" }
    o.optJSONArray("attempts").objects().forEach { require(it.getString("pkg").isNotBlank() && it.getLong("time") > 0) }
    o.optJSONArray("unlocks")?.let { a -> repeat(a.length()) { require(a.getLong(it) > 0) } }
    return o
}
