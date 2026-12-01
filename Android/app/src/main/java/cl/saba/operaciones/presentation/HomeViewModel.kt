package cl.saba.operaciones.presentation

import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.saba.operaciones.R
import cl.saba.operaciones.data.ParkingRepository
import cl.saba.operaciones.data.ApiClient
import cl.saba.operaciones.data.Guide
import cl.saba.operaciones.data.SupportContact
import cl.saba.operaciones.data.SauApi
import cl.saba.operaciones.domain.Parking
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow

data class HomeState(val parkings: List<Parking> = emptyList(), val selectedId: String? = null, val isLoading: Boolean = true, val isSaving: Boolean = false, val error: Int? = null, val guides: List<Guide> = emptyList(), val contacts: List<SupportContact> = emptyList(), val equipment: Map<String, List<String>> = emptyMap())

class HomeViewModel(private val repository: ParkingRepository, private val api: SauApi = ApiClient.sau) : ViewModel(){
    private val state = MutableStateFlow(HomeState())
    val uiState = state.asStateFlow()

    private var loadingResources = false

    init{
        loadParkings()
    }

    fun loadParkings(){
        state.value = state.value.copy(isLoading = true, error = null)
        viewModelScope.launch{
            try{
                val catalog = repository.load()
                state.value = state.value.copy(parkings = catalog.parkings, selectedId = catalog.selectedId, isLoading = false)
            }catch (exception: CancellationException){
                throw exception
            }catch (exception: Exception){
                state.value = state.value.copy(isLoading = false, error = R.string.parking_error)
            }
        }
    }

    fun selectParking(parkingId: String){
        val current = state.value
        if (current.isSaving || parkingId == current.selectedId){
            return
        }
        if (current.parkings.none{ it.id == parkingId }){
            state.value = current.copy(error = R.string.invalid_parking)
            return
        }
        state.value = current.copy(isSaving = true, error = null)
        viewModelScope.launch{
            try{
                repository.select(parkingId)
                state.value = state.value.copy(selectedId = parkingId, isSaving = false)
            }catch (exception: CancellationException){
                throw exception
            }catch (exception: Exception){
                state.value = state.value.copy(isSaving = false, error = R.string.selection_error)
            }
        }
    }

    fun loadResources(){
        if (loadingResources) return
        loadingResources = true
        viewModelScope.launch{
            try{
                val guides = api.guides()
                val contacts = api.contacts()
                val equipment = state.value.equipment.ifEmpty { api.catalog().equipos }
                state.value = state.value.copy(guides = guides, contacts = contacts, equipment = equipment, error = state.value.error.takeUnless { it == R.string.service_error })
            }catch(e: CancellationException){ throw e
            }catch(e: Exception){ state.value = state.value.copy(error = R.string.service_error)
            }finally{ loadingResources = false }
        }
    }

    override fun onCleared(){
        repository.close()
    }
}
