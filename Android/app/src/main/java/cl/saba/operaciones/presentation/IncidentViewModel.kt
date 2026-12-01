package cl.saba.operaciones.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.saba.operaciones.data.IncidentDraftStore
import cl.saba.operaciones.data.IncidentRepository
import cl.saba.operaciones.domain.Incident
import cl.saba.operaciones.domain.IncidentAttachment
import cl.saba.operaciones.domain.IncidentDraft
import cl.saba.operaciones.domain.IncidentPriority
import cl.saba.operaciones.domain.Parking
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class IncidentsState(val parkingId: String? = null, val incidents: List<Incident> = emptyList(), val draft: IncidentDraft = IncidentDraft(), val isSaving: Boolean = false, val isLoading: Boolean = false, val error: String? = null)

class IncidentViewModel(private val repository: IncidentRepository, private val draftStore: IncidentDraftStore) : ViewModel(){
    private val state = MutableStateFlow(IncidentsState())
    val uiState = state.asStateFlow()
    private var loading = false

    fun load(parkingId: String?){
        if (state.value.parkingId != parkingId){
            state.value = IncidentsState(parkingId = parkingId, draft = parkingId?.let(draftStore::read) ?: IncidentDraft())
        }
        reload()
    }

    fun updateDraft(parkingId: String, draft: IncidentDraft){
        if (state.value.parkingId != parkingId) return
        state.value = state.value.copy(draft = draft)
        draftStore.save(parkingId, draft)
    }

    fun discardDraft(parkingId: String){
        draftStore.clear(parkingId)
        if (state.value.parkingId == parkingId) state.value = state.value.copy(draft = IncidentDraft())
    }

    fun reload(){
        val parkingId = state.value.parkingId ?: return
        if (loading) return
        loading = true
        state.value = state.value.copy(isLoading = true)
        viewModelScope.launch{
            try{
                val records = repository.list(parkingId)
                if (state.value.parkingId == parkingId) state.value = state.value.copy(incidents = records, error = null)
            }catch(e: CancellationException){ throw e
            }catch(e: Exception){
                if (state.value.parkingId == parkingId) state.value = state.value.copy(error = "No se pudo conectar con el servicio de atención al cliente")
            }finally{
                loading = false
                state.value = state.value.copy(isLoading = false)
                if (state.value.parkingId != parkingId) reload()
            }
        }
    }

    fun create(parking: Parking, equipment: String, failure: String, priority: IncidentPriority, observations: String, attachments: List<IncidentAttachment>, name: String, email: String, onCreated: (String) -> Unit){
        if (state.value.isSaving) return
        state.value = state.value.copy(isSaving = true, error = null)
        viewModelScope.launch{
            try{
                val reference = repository.create(parking, equipment, failure, priority, observations, attachments, name, email)
                discardDraft(parking.id)
                reload()
                onCreated(reference)
            }catch(e: CancellationException){ throw e
            }catch(e: Exception){ state.value = state.value.copy(error = "No se pudo enviar el incidente. El borrador se conserva para reintentar.")
            }finally{ state.value = state.value.copy(isSaving = false) }
        }
    }

    fun clearError(){
        state.value = state.value.copy(error = null)
    }
}
