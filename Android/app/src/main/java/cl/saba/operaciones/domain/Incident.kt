package cl.saba.operaciones.domain

enum class IncidentStatus(val label: String){
    ABIERTO("Abierto"), CERRADO("Cerrado")
}

enum class IncidentPriority(val label: String){
    ALTA("Alta"), MEDIA("Media"), BAJA("Baja")
}

data class IncidentAttachment(val uri: String, val name: String)
data class IncidentEvent(val id: Long, val type: String, val author: String, val message: String, val timestamp: Long)

data class IncidentDraft(val resource: String = "", val failure: String = "", val priority: IncidentPriority = IncidentPriority.MEDIA, val observations: String = "", val attachmentUris: List<String> = emptyList()){
    companion object{
        const val MIN_OBSERVATIONS = 10
    }
}

data class Incident(val reference: String, val parkingId: String, val equipment: String, val failure: String, val priority: IncidentPriority, val observations: String, val status: IncidentStatus, val createdAt: Long, val updatedAt: Long, val attachments: List<IncidentAttachment>, val author: String, val email: String, val result: String?, val events: List<IncidentEvent>)
