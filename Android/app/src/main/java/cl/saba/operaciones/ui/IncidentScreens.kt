package cl.saba.operaciones.ui

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import cl.saba.operaciones.domain.Incident
import cl.saba.operaciones.domain.IncidentDraft
import cl.saba.operaciones.domain.IncidentAttachment
import cl.saba.operaciones.domain.IncidentPriority
import cl.saba.operaciones.domain.Parking
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import coil.compose.AsyncImage

private fun displayDate(value: Long): String =
    SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.forLanguageTag("es-CL")).format(Date(value))

@Composable
internal fun IncidentsListScreen(
    incidents: List<Incident>,
    onDetail: (String) -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("Todos") }
    var priorityFilter by rememberSaveable { mutableStateOf("Todas") }
    val filtered = incidents.filter { incident ->
        (statusFilter == "Todos" || incident.status.label == statusFilter) &&
            (priorityFilter == "Todas" || incident.priority.label == priorityFilter) &&
            (search.isBlank() || listOf(incident.reference, incident.equipment, incident.failure)
                .any { it.contains(search.trim(), ignoreCase = true) })
    }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Incidentes", fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar") },
            singleLine = true
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todos", "Abierto", "Cerrado").forEach { option ->
                FilterChip(selected = statusFilter == option, onClick = { statusFilter = option }, label = { Text(option) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todas", "Alta", "Media", "Baja").forEach { option ->
                FilterChip(selected = priorityFilter == option, onClick = { priorityFilter = option }, label = { Text(option) })
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Incidentes", fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
            Text("${filtered.size} registros", color = SabaUiColors.muted, fontSize = 12.sp)
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        if (incidents.isEmpty()) "Aún no hay incidentes registrados en este estacionamiento."
                        else "No hay incidentes que coincidan con los filtros.",
                        modifier = Modifier.padding(vertical = 26.dp), color = SabaUiColors.muted
                    )
                }
            }
            items(filtered, key = { it.reference }) { incident ->
                Card(
                    onClick = { onDetail(incident.reference) },
                    colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
                    border = BorderStroke(1.dp, SabaUiColors.line),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(incident.reference, fontSize = 11.sp, color = SabaUiColors.muted)
                            PriorityText(incident.priority)
                        }
                        Text(incidentTitle(incident), fontSize = 14.sp,
                            color = SabaUiColors.ink, fontWeight = FontWeight.SemiBold)
                        Text("${incident.author} · ${displayDate(incident.createdAt)}", fontSize = 12.sp, color = SabaUiColors.muted)
                        StatusBadge(incident.status.label)
                    }
                }
            }
        }
    }
}

private fun incidentTitle(incident: Incident): String = "${incident.equipment} · ${incident.failure}"

@Composable
private fun PriorityText(priority: IncidentPriority){
    Text(priority.label, color = SabaUiColors.ink, fontWeight = FontWeight.Medium, fontSize = 12.sp)
}

@Composable
private fun FormSelect(
    label: String,
    value: String,
    options: List<String>,
    enabled: Boolean = true,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 12.sp, color = SabaUiColors.ink)
        Box {
            OutlinedButton(onClick = { expanded = true }, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(value.ifBlank { "Seleccionar" }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("⌄")
                }
            }
            DropdownMenu(expanded = expanded && enabled, onDismissRequest = { expanded = false }) {
                options.forEach { choice ->
                    DropdownMenuItem(text = { Text(choice) }, onClick = {
                        expanded = false
                        onSelect(choice)
                    })
                }
            }
        }
    }
}

private fun attachmentName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor: Cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            } ?: uri.lastPathSegment ?: "Adjunto"
    } catch (_: Exception) {
        uri.lastPathSegment ?: "Adjunto"
    }
}

private val supportedExtensions = setOf("jpg", "jpeg", "png", "webp", "avif", "heif", "heic", "dng", "raw", "cr2", "nef", "arw")

@Composable
internal fun NewIncidentScreen(parking: Parking, saving: Boolean, draft: IncidentDraft, equipment: Map<String, List<String>>, onDraftChange: (IncidentDraft) -> Unit, onDiscardDraft: () -> Unit, onSave: (String, String, IncidentPriority, String, List<IncidentAttachment>) -> Unit){
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    var submitted by rememberSaveable(parking.id) { mutableStateOf(false) }
    var cameraUri by rememberSaveable(parking.id) { mutableStateOf<String?>(null) }
    var photoMenu by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val count = draft.observations.trim().length
    val valid = draft.resource in equipment && draft.failure in equipment[draft.resource].orEmpty() && count in IncidentDraft.MIN_OBSERVATIONS..4000 && draft.attachmentUris.size <= 5

    fun addPhotos(uris: List<Uri>){
        val photos = draft.attachmentUris.toMutableList()
        photoError = null
        uris.forEach { uri ->
            val name = attachmentName(context, uri)
            val size = context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { if (it.moveToFirst()) it.getLong(0) else 0L } ?: 0L
            if (name.substringAfterLast('.', "").lowercase(Locale.ROOT) !in supportedExtensions || size > 10 * 1024 * 1024){
                photoError = "Selecciona fotografías de hasta 10 MB"
            }else if (photos.size < 5 && uri.toString() !in photos){
                if (uri.authority != "${context.packageName}.fileprovider"){
                    try{ context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }catch(e: SecurityException){}
                }
                photos += uri.toString()
            }
        }
        onDraftChange(draft.copy(attachmentUris = photos))
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments(), ::addPhotos)
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()){ success ->
        if (success) cameraUri?.let { addPhotos(listOf(Uri.parse(it))) }
        cameraUri = null
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)){
        Text("Nuevo incidente", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        Text("${parking.name} · ${parking.commune}", color = SabaUiColors.muted)
        FormSelect("Equipo afectado", draft.resource, equipment.keys.toList(), !saving){ onDraftChange(draft.copy(resource = it, failure = "")) }
        FormSelect("Falla", draft.failure, equipment[draft.resource].orEmpty(), !saving && draft.resource in equipment){ onDraftChange(draft.copy(failure = it)) }
        FormSelect("Prioridad", draft.priority.label, IncidentPriority.entries.map { it.label }, !saving){ label -> onDraftChange(draft.copy(priority = IncidentPriority.entries.first { it.label == label })) }
        OutlinedTextField(value = draft.observations, onValueChange = { onDraftChange(draft.copy(observations = it.take(4000))) }, modifier = Modifier.fillMaxWidth(), enabled = !saving, label = { Text("Observaciones") }, minLines = 4,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            isError = submitted && count < IncidentDraft.MIN_OBSERVATIONS, supportingText = { Text("$count/4000 · Mínimo ${IncidentDraft.MIN_OBSERVATIONS} caracteres") })
        Text("Fotografías opcionales (${draft.attachmentUris.size}/5)", fontWeight = FontWeight.Medium, color = SabaUiColors.ink)
        draft.attachmentUris.forEach { raw ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)){
                EvidenceThumbnail(raw)
                Text(attachmentName(context, Uri.parse(raw)), Modifier.weight(1f), maxLines = 2, fontSize = 12.sp)
                TextButton(onClick = { onDraftChange(draft.copy(attachmentUris = draft.attachmentUris - raw)) }, enabled = !saving){ Text("Quitar") }
            }
        }
        Box{
            OutlinedButton(onClick = { focus.clearFocus(); photoMenu = true }, enabled = !saving && draft.attachmentUris.size < 5, modifier = Modifier.fillMaxWidth()){ Text("Adjuntar desde cámara/galería") }
            DropdownMenu(expanded = photoMenu, onDismissRequest = { photoMenu = false }){
                DropdownMenuItem(text = { Text("Cámara") }, onClick = {
                    photoMenu = false
                    try{
                        val directory = File(context.filesDir, "incident_images").apply { mkdirs() }
                        val file = File.createTempFile("foto_", ".jpg", directory)
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        cameraUri = uri.toString()
                        camera.launch(uri)
                    }catch(e: Exception){ photoError = "No se pudo abrir la cámara" }
                })
                DropdownMenuItem(text = { Text("Galería") }, onClick = { photoMenu = false; gallery.launch(arrayOf("image/*", "application/octet-stream")) })
            }
        }
        photoError?.let { Text(it, color = SabaUiColors.red) }
        if (submitted && !valid) Text("Completa el equipo, la falla y las observaciones", color = SabaUiColors.red, fontSize = 12.sp)
        Button(onClick = {
            focus.clearFocus()
            submitted = true
            if (valid) onSave(draft.resource, draft.failure, draft.priority, draft.observations.trim(), draft.attachmentUris.map { IncidentAttachment(it, attachmentName(context, Uri.parse(it))) })
        }, enabled = !saving, modifier = Modifier.fillMaxWidth()){ Text(if (saving) "Enviando…" else "Registrar incidente") }
        TextButton(onClick = onDiscardDraft, enabled = !saving, modifier = Modifier.fillMaxWidth()){ Text("Descartar borrador") }
    }
}

@Composable
private fun EvidenceThumbnail(uri: String, modifier: Modifier = Modifier.size(64.dp)){
    var failed by remember(uri) { mutableStateOf(false) }
    Box(modifier.clip(RoundedCornerShape(8.dp)).background(SabaUiColors.paleBlue), contentAlignment = Alignment.Center){
        AsyncImage(model = uri, contentDescription = "Evidencia fotográfica", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop, onError = { failed = true })
        if (failed) Text("Foto", color = SabaUiColors.muted, fontSize = 12.sp)
    }
}

@Composable
internal fun IncidentSuccessScreen(reference: String, onDetail: () -> Unit, onHome: () -> Unit){
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)){
        Text("Incidente registrado", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        Text("ID $reference", fontSize = 20.sp, color = SabaUiColors.ink)
        Text("Abierto", color = SabaUiColors.muted)
        Button(onClick = onDetail, modifier = Modifier.fillMaxWidth()){ Text("Ver detalle") }
        OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()){ Text("Volver al inicio") }
    }
}

@Composable
internal fun IncidentDetailScreen(incident: Incident, onHome: () -> Unit){
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)){
        Text("Incidente ${incident.reference}", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        StatusBadge(incident.status.label)
        Text(incidentTitle(incident), fontSize = 18.sp, fontWeight = FontWeight.Medium, color = SabaUiColors.ink)
        Text("Prioridad ${incident.priority.label.lowercase()}", color = SabaUiColors.ink)
        Text("${incident.author} · ${displayDate(incident.createdAt)}", color = SabaUiColors.muted, fontSize = 12.sp)
        HorizontalDivider(color = SabaUiColors.line)
        Text("Reporte y evidencia", fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        Text(incident.observations, color = SabaUiColors.ink)
        incident.attachments.forEach { EvidenceThumbnail(it.uri, Modifier.fillMaxWidth().height(200.dp)) }
        Text("Seguimientos del SAC", fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        val followups = incident.events.filter { it.type == "SEGUIMIENTO" }
        if (followups.isEmpty()) Text("Sin seguimientos registrados", color = SabaUiColors.muted)
        followups.forEach { event ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)){
                Text(displayDate(event.timestamp), color = SabaUiColors.muted, fontSize = 12.sp)
                Text(event.message, color = SabaUiColors.ink)
                HorizontalDivider(color = SabaUiColors.line)
            }
        }
        incident.result?.let { result ->
            Text("Resultado", fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
            Text(result, color = SabaUiColors.ink)
        }
        OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()){ Text("Volver al inicio") }
    }
}
