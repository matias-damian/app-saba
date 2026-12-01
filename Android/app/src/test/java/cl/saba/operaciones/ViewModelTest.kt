package cl.saba.operaciones

import android.app.Activity
import cl.saba.operaciones.data.AuthRepository
import cl.saba.operaciones.data.CatalogResponse
import cl.saba.operaciones.data.IncidentDraftStore
import cl.saba.operaciones.data.IncidentRepository
import cl.saba.operaciones.data.MicrosoftProfile
import cl.saba.operaciones.data.ParkingRepository
import cl.saba.operaciones.data.SauApi
import cl.saba.operaciones.domain.IncidentDraft
import cl.saba.operaciones.domain.IncidentPriority
import cl.saba.operaciones.domain.Parking
import cl.saba.operaciones.domain.ParkingCatalog
import cl.saba.operaciones.presentation.HomeViewModel
import cl.saba.operaciones.presentation.IncidentViewModel
import cl.saba.operaciones.presentation.SessionViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest{
    private val dispatcher = StandardTestDispatcher()
    private val parking = Parking("1", "Santa Lucía", "Santiago", 100)

    @Before fun prepare(){ Dispatchers.setMain(dispatcher) }
    @After fun finish(){ Dispatchers.resetMain() }

    @Test fun parkingSelectionAndResources() = runTest(dispatcher){
        val repository = mockk<ParkingRepository>(relaxed = true)
        val api = mockk<SauApi>()
        coEvery { repository.load() } returns ParkingCatalog(listOf(parking), null)
        coEvery { api.guides() } returns emptyList()
        coEvery { api.contacts() } returns emptyList()
        coEvery { api.catalog() } returns CatalogResponse(mapOf("Cajero" to listOf("Sin vuelto")))
        val model = HomeViewModel(repository, api)
        advanceUntilIdle()
        model.selectParking("inexistente")
        assertEquals(R.string.invalid_parking, model.uiState.value.error)
        model.selectParking(parking.id)
        model.selectParking(parking.id)
        advanceUntilIdle()
        assertEquals(parking.id, model.uiState.value.selectedId)
        coVerify(exactly = 1) { repository.select(parking.id) }
        model.loadResources()
        advanceUntilIdle()
        assertTrue(model.uiState.value.equipment.containsKey("Cajero"))
        coEvery { repository.load() } throws IOException()
        model.loadParkings()
        advanceUntilIdle()
        assertEquals(R.string.parking_error, model.uiState.value.error)
        coEvery { repository.select(parking.id) } throws IOException()
        coEvery { repository.load() } returns ParkingCatalog(listOf(parking), null)
        model.loadParkings()
        advanceUntilIdle()
        model.selectParking(parking.id)
        advanceUntilIdle()
        assertEquals(R.string.selection_error, model.uiState.value.error)
        coEvery { api.guides() } throws IOException()
        model.loadResources()
        advanceUntilIdle()
        assertEquals(R.string.service_error, model.uiState.value.error)
    }

    @Test fun incidentDraftSurvivesAnUnsuccessfulSubmission() = runTest(dispatcher){
        val repository = mockk<IncidentRepository>()
        val store = mockk<IncidentDraftStore>(relaxed = true)
        val draft = IncidentDraft(resource = "Cajero", failure = "Sin vuelto", observations = "Falla del cajero")
        every { store.read(parking.id) } returns draft
        coEvery { repository.list(parking.id) } returns emptyList()
        coEvery { repository.create(any(), any(), any(), any(), any(), any(), any(), any()) } throws IOException()
        val model = IncidentViewModel(repository, store)
        model.load(parking.id)
        advanceUntilIdle()
        model.updateDraft("otro", IncidentDraft())
        assertEquals(draft, model.uiState.value.draft)
        model.updateDraft(parking.id, draft.copy(observations = "No entrega vuelto"))
        model.create(parking, "Cajero", "Sin vuelto", IncidentPriority.MEDIA, "No entrega vuelto", emptyList(), "Operador", "operador@example.com"){ fail("No debe confirmarse un envío fallido") }
        advanceUntilIdle()
        assertNotNull(model.uiState.value.error)
        assertEquals("No entrega vuelto", model.uiState.value.draft.observations)
        assertFalse(model.uiState.value.isSaving)
        model.clearError()
        coEvery { repository.create(any(), any(), any(), any(), any(), any(), any(), any()) } returns "42"
        var created: String? = null
        model.create(parking, "Cajero", "Sin vuelto", IncidentPriority.MEDIA, "No entrega vuelto", emptyList(), "Operador", "operador@example.com"){ created = it }
        model.create(parking, "Cajero", "Sin vuelto", IncidentPriority.MEDIA, "No entrega vuelto", emptyList(), "Operador", "operador@example.com"){ fail("Envío duplicado") }
        advanceUntilIdle()
        assertEquals("42", created)
        assertEquals(IncidentDraft(), model.uiState.value.draft)
        coEvery { repository.list(parking.id) } throws IOException()
        model.reload()
        advanceUntilIdle()
        assertNotNull(model.uiState.value.error)
        model.load(null)
        assertTrue(model.uiState.value.incidents.isEmpty())
    }

    @Test fun microsoftIdentityIsReadOnlyAndLogoutClearsIt() = runTest(dispatcher){
        val repository = mockk<AuthRepository>()
        val activity = mockk<Activity>()
        val profile = MicrosoftProfile("Matias Toledo", "matias@example.com", "matias@example.com")
        every { repository.isConfigured } returns true
        coEvery { repository.restore() } returns profile
        coEvery { repository.signIn(activity) } returns profile
        coEvery { repository.signOut() } returns Unit
        val model = SessionViewModel(repository)
        advanceUntilIdle()
        assertEquals(profile.displayName, model.uiState.value.name)
        assertEquals(profile.email, model.uiState.value.email)
        model.signOut()
        advanceUntilIdle()
        assertFalse(model.uiState.value.isSignedIn)
        assertNull(model.uiState.value.name)
        coEvery { repository.signIn(activity) } throws IOException()
        model.signIn(activity)
        advanceUntilIdle()
        assertEquals(R.string.auth_error, model.uiState.value.error)
        coEvery { repository.signIn(activity) } returns null
        model.signIn(activity)
        advanceUntilIdle()
        assertFalse(model.uiState.value.isSignedIn)
        coEvery { repository.signIn(activity) } returns profile
        model.signIn(activity)
        model.signIn(activity)
        advanceUntilIdle()
        assertTrue(model.uiState.value.isSignedIn)
        coEvery { repository.signOut() } throws IOException()
        model.signOut()
        advanceUntilIdle()
        assertEquals(R.string.sign_out_error, model.uiState.value.error)
        coEvery { repository.restore() } throws IOException()
        val failed = SessionViewModel(repository)
        advanceUntilIdle()
        assertFalse(failed.uiState.value.isSignedIn)
    }
}
