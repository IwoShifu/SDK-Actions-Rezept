package de.einkauf

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Item(val id: Long, val name: String, val done: Boolean)

/** Gemeinsamer Speicher für App und Widget. */
object Store {
    private const val PREFS = "einkauf"
    private const val KEY = "items"

    fun load(ctx: Context): List<Item> {
        val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) {
            val o = arr.getJSONObject(it)
            Item(o.getLong("id"), o.getString("name"), o.getBoolean("done"))
        }
    }

    private fun save(ctx: Context, items: List<Item>) {
        val arr = JSONArray()
        items.forEach { arr.put(JSONObject().put("id", it.id).put("name", it.name).put("done", it.done)) }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }

    fun add(ctx: Context, name: String) {
        val n = name.trim()
        if (n.isEmpty()) return
        save(ctx, listOf(Item(System.currentTimeMillis(), n, false)) + load(ctx))
    }

    fun toggle(ctx: Context, id: Long) =
        save(ctx, load(ctx).map { if (it.id == id) it.copy(done = !it.done) else it })

    fun clearDone(ctx: Context) = save(ctx, load(ctx).filter { !it.done })
}
