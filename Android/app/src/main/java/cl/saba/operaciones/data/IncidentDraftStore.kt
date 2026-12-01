package cl.saba.operaciones.data

import android.content.Context
import cl.saba.operaciones.domain.IncidentDraft
import cl.saba.operaciones.domain.IncidentPriority
import org.json.JSONArray
import org.json.JSONObject

/** Guarda el formulario incompleto por parking sin tocar la base de tickets ni la sesión MSAL. */
class IncidentDraftStore(context: Context) {
    private val preferences = context.getSharedPreferences("saba_incident_drafts", Context.MODE_PRIVATE)

    fun read(parkingId: String): IncidentDraft {
        val raw = preferences.getString(parkingId, null) ?: return IncidentDraft()
        return try {
            val json = JSONObject(raw)
            val attachments = json.optJSONArray("attachments") ?: JSONArray()
            IncidentDraft(
                resource = json.optString("resource", ""),
                failure = json.optString("failure", ""),
                priority = IncidentPriority.entries.firstOrNull {
                    it.name == json.optString("priority")
                } ?: IncidentPriority.MEDIA,
                observations = json.optString("observations", ""),
                attachmentUris = (0 until attachments.length()).map { attachments.getString(it) }
            )
        } catch (_: Exception) {
            // Nunca bloquea la pantalla si una versión anterior dejó un borrador ilegible.
            IncidentDraft()
        }
    }

    fun save(parkingId: String, draft: IncidentDraft) {
        val json = JSONObject().apply {
            put("resource", draft.resource)
            put("failure", draft.failure)
            put("priority", draft.priority.name)
            put("observations", draft.observations)
            put("attachments", JSONArray(draft.attachmentUris))
        }
        preferences.edit().putString(parkingId, json.toString()).apply()
    }

    fun clear(parkingId: String) {
        preferences.edit().remove(parkingId).apply()
    }
}
