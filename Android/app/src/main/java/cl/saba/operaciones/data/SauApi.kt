package cl.saba.operaciones.data

import cl.saba.operaciones.BuildConfig
import cl.saba.operaciones.domain.Incident
import cl.saba.operaciones.domain.IncidentAttachment
import cl.saba.operaciones.domain.IncidentEvent
import cl.saba.operaciones.domain.IncidentPriority
import cl.saba.operaciones.domain.IncidentStatus
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import java.text.SimpleDateFormat
import java.util.Locale

interface SauApi{
    @GET("api/catalogos")
    suspend fun catalog(): CatalogResponse

    @GET("api/incidentes")
    suspend fun incidents(@Query("parkingId") parkingId: String, @Query("pagina") page: Int, @Query("tamano") size: Int = 100): IncidentPage

    @GET("api/incidentes/{id}")
    suspend fun incident(@Path("id") id: String): IncidentResponse

    @Multipart
    @POST("api/incidentes")
    suspend fun create(@Part("incidente") incident: RequestBody, @Part photos: List<MultipartBody.Part>): IncidentResponse

    @GET("api/guias")
    suspend fun guides(): List<Guide>

    @GET("api/contactos")
    suspend fun contacts(): List<SupportContact>
}

interface GraphApi{
    @GET("me")
    suspend fun profile(@Header("Authorization") authorization: String): MicrosoftProfile
}

object ApiClient{
    val sau: SauApi = Retrofit.Builder().baseUrl(BuildConfig.SAU_URL).addConverterFactory(GsonConverterFactory.create()).build().create(SauApi::class.java)
    val graph: GraphApi = Retrofit.Builder().baseUrl("https://graph.microsoft.com/v1.0/").addConverterFactory(GsonConverterFactory.create()).build().create(GraphApi::class.java)
}

data class MicrosoftProfile(val displayName: String, val mail: String?, val userPrincipalName: String){
    val email: String get() = mail ?: userPrincipalName
}
data class Guide(val id: Long, val titulo: String, val contenido: String)
data class SupportContact(val id: Long, val nombre: String, val telefono: String)
data class CatalogResponse(val equipos: Map<String, List<String>>)
data class IncidentPage(val contenido: List<IncidentResponse>, val totalPaginas: Int)
data class EventResponse(val id: Long, val tipo: String, val autor: String, val mensaje: String, val fecha: String)
data class IncidentResponse(val id: Long, val parkingId: String, val equipo: String, val falla: String, val prioridad: String, val observaciones: String, val autorNombre: String, val autorCorreo: String, val estado: String, val resultado: String?, val fechaCreacion: String, val fechaActualizacion: String, val evidencias: List<String>, val seguimientos: List<EventResponse>){
    val reference: String get() = "INC-$id"

    fun toIncident(): Incident{
        val date = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT)
        return Incident(reference, parkingId, equipo, falla, IncidentPriority.valueOf(prioridad), observaciones, IncidentStatus.valueOf(estado), date.parse(fechaCreacion)!!.time, date.parse(fechaActualizacion)!!.time,
            evidencias.mapIndexed { index, path -> IncidentAttachment(BuildConfig.SAU_URL.trimEnd('/') + path, "Foto ${index + 1}") }, autorNombre, autorCorreo, resultado,
            seguimientos.map { IncidentEvent(it.id, it.tipo, it.autor, it.mensaje, date.parse(it.fecha)!!.time) })
    }
}
