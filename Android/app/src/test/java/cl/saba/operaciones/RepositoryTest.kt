package cl.saba.operaciones

import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import cl.saba.operaciones.data.*
import cl.saba.operaciones.domain.*
import com.microsoft.identity.client.AcquireTokenSilentParameters
import com.microsoft.identity.client.IAccount
import com.microsoft.identity.client.IAuthenticationResult
import com.microsoft.identity.client.ISingleAccountPublicClientApplication
import com.microsoft.identity.client.PublicClientApplication
import com.microsoft.identity.client.SignInParameters
import io.mockk.*
import kotlinx.coroutines.test.runTest
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepositoryTest{
    private val context: Context get() = RuntimeEnvironment.getApplication()
    private val response = IncidentResponse(1, "1", "Cajero automático", "Sin vuelto", "MEDIA", "No entrega vuelto", "Operador", "operador@example.com", "ABIERTO", null, "2026-11-30T10:00:00", "2026-11-30T10:00:00", listOf("/evidencias/foto.jpg"), listOf(EventResponse(1, "APERTURA", "Operador", "Incidente registrado", "2026-11-30T10:00:00")))

    @Test fun parkingAndDraftPersistence(){
        context.deleteDatabase("saba.db")
        val repository = ParkingRepository(context)
        kotlinx.coroutines.test.runTest{
            val catalog = repository.load()
            assertTrue(catalog.parkings.isNotEmpty())
            repository.select(catalog.parkings.first().id)
            assertEquals(catalog.parkings.first().id, repository.load().selectedId)
        }
        repository.close()
        val store = IncidentDraftStore(context)
        assertEquals(IncidentDraft(), store.read("unknown"))
        val draft = IncidentDraft("Cajero automático", "Sin vuelto", IncidentPriority.ALTA, "No entrega vuelto", listOf("content://foto"))
        store.save("1", draft)
        assertEquals(draft, IncidentDraftStore(context).read("1"))
        store.clear("1")
        assertEquals(IncidentDraft(), store.read("1"))
        context.getSharedPreferences("saba_incident_drafts", Context.MODE_PRIVATE).edit().putString("1", "invalid").commit()
        assertEquals(IncidentDraft(), store.read("1"))

    }

    @Test fun reportsUseServerIdsAndAllPages() = runTest{
        val api = mockk<SauApi>()
        coEvery { api.incidents("1", 1) } returns IncidentPage(listOf(response), 2)
        coEvery { api.incidents("1", 2) } returns IncidentPage(listOf(response.copy(id = 2)), 2)
        val records = IncidentRepository(context, api).list("1")
        assertEquals(listOf("INC-1", "INC-2"), records.map { it.reference })
        assertEquals(IncidentStatus.ABIERTO, records.first().status)
        assertEquals("Operador", records.first().author)
        assertTrue(records.first().attachments.first().uri.endsWith("/evidencias/foto.jpg"))
    }

    @Test fun aReportCanBeSentWithoutPhotosOrWithAnActualFile() = runTest{
        val api = mockk<SauApi>()
        val body = slot<okhttp3.RequestBody>()
        val parts = slot<List<okhttp3.MultipartBody.Part>>()
        coEvery { api.create(capture(body), capture(parts)) } returns response
        val repository = IncidentRepository(context, api)
        val parking = Parking("1", "Santa Lucía", "Santiago", 100)
        assertEquals("INC-1", repository.create(parking, response.equipo, response.falla, IncidentPriority.MEDIA, response.observaciones, emptyList(), response.autorNombre, response.autorCorreo))
        assertTrue(parts.captured.isEmpty())
        val json = Buffer().also { body.captured.writeTo(it) }.readUtf8()
        assertTrue(json.contains("\"parkingNombre\":\"Santa Lucía\""))
        val file = File(context.filesDir, "foto.jpg").apply { writeBytes(byteArrayOf(1, 2, 3)) }
        repository.create(parking, response.equipo, response.falla, IncidentPriority.MEDIA, response.observaciones, listOf(IncidentAttachment(Uri.fromFile(file).toString(), file.name)), response.autorNombre, response.autorCorreo)
        assertEquals(1, parts.captured.size)
        assertNotNull(parts.captured.first().body.contentType())
        val bytes = Buffer().also { parts.captured.first().body.writeTo(it) }.readByteArray()
        assertArrayEquals(file.readBytes(), bytes)
    }

    @Test fun notificationsOnlyAnnounceNewInternalFollowups(){
        context.getSharedPreferences("sau_followups", Context.MODE_PRIVATE).edit().clear().commit()
        org.robolectric.Shadows.shadowOf(context as android.app.Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val notifications = IncidentNotifications(context)
        val incident = response.toIncident()
        notifications.showNewFollowups(listOf(incident))
        val updated = incident.copy(events = incident.events + IncidentEvent(2, "SEGUIMIENTO", "SAU", "Se revisó el cajero", System.currentTimeMillis()))
        notifications.showNewFollowups(listOf(updated))
        notifications.showNewFollowups(listOf(updated))
        val manager = context.getSystemService(NotificationManager::class.java)
        assertEquals(1, manager.activeNotifications.size)
        assertEquals(2, context.getSharedPreferences("sau_followups", Context.MODE_PRIVATE).getLong("INC-1", -1))
    }

    @Test fun microsoftProfileComesFromGraphAndSessionCanBeCancelled() = runTest{
        val client = mockk<ISingleAccountPublicClientApplication>()
        val account = mockk<IAccount>()
        val result = mockk<IAuthenticationResult>()
        val graph = mockk<GraphApi>()
        val profile = MicrosoftProfile("Matias Toledo", null, "matias@example.com")
        every { client.currentAccount.currentAccount } returns account
        every { account.authority } returns "https://login.microsoftonline.com/common"
        every { client.acquireTokenSilent(any<AcquireTokenSilentParameters>()) } returns result
        every { result.accessToken } returns "token"
        coEvery { graph.profile("Bearer token") } returns profile
        mockkStatic(PublicClientApplication::class)
        mockkObject(ApiClient)
        try{
            every { PublicClientApplication.createSingleAccountPublicClientApplication(context, any<File>()) } returns client
            every { ApiClient.graph } returns graph
            val repository = AuthRepository(context)
            assertEquals(profile, repository.restore())
            assertEquals("matias@example.com", profile.email)
            every { client.signIn(any<SignInParameters>()) } answers { firstArg<SignInParameters>().callback.onCancel() }
            assertNull(repository.signIn(mockk()))
            every { client.signIn(any<SignInParameters>()) } answers { firstArg<SignInParameters>().callback.onSuccess(result) }
            assertEquals(profile, repository.signIn(mockk()))
            every { client.signOut() } returns true
            repository.signOut()
        }finally{
            unmockkObject(ApiClient)
            unmockkStatic(PublicClientApplication::class)
        }
    }
}
