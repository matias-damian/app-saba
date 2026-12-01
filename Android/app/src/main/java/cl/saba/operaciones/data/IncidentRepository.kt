package cl.saba.operaciones.data

import android.content.Context
import android.net.Uri
import cl.saba.operaciones.domain.Incident
import cl.saba.operaciones.domain.IncidentAttachment
import cl.saba.operaciones.domain.IncidentDraft
import cl.saba.operaciones.domain.IncidentPriority
import cl.saba.operaciones.domain.Parking
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSink
import okio.source
import org.json.JSONObject

class IncidentRepository(private val context: Context, private val api: SauApi = ApiClient.sau){
    suspend fun list(parkingId: String): List<Incident>{
        val items = mutableListOf<Incident>()
        var page = 1
        do{
            val response = api.incidents(parkingId, page)
            items += response.contenido.map { it.toIncident() }
            page++
        }while (page <= response.totalPaginas)
        return items
    }

    suspend fun create(parking: Parking, equipment: String, failure: String, priority: IncidentPriority, observations: String, attachments: List<IncidentAttachment>, name: String, email: String): String = withContext(Dispatchers.IO){
        require(observations.trim().length in IncidentDraft.MIN_OBSERVATIONS..4000)
        require(attachments.size <= 5)
        val json = JSONObject().put("parkingId", parking.id).put("parkingNombre", parking.name).put("equipo", equipment).put("falla", failure)
            .put("prioridad", priority.name).put("observaciones", observations.trim()).put("autorNombre", name).put("autorCorreo", email)
        val photos = attachments.map { attachment ->
            val uri = Uri.parse(attachment.uri)
            val body = object : RequestBody(){
                override fun contentType() = (context.contentResolver.getType(uri) ?: "application/octet-stream").toMediaType()
                override fun writeTo(sink: BufferedSink){
                    checkNotNull(context.contentResolver.openInputStream(uri)).use { sink.writeAll(it.source()) }
                }
            }
            MultipartBody.Part.createFormData("fotos", attachment.name, body)
        }
        api.create(json.toString().toRequestBody("application/json".toMediaType()), photos).reference
    }
}
