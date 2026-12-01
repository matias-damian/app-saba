package cl.saba.operaciones.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import cl.saba.operaciones.data.Guide
import cl.saba.operaciones.data.SupportContact
import cl.saba.operaciones.presentation.SessionState

@Composable
internal fun GuidesScreen(guides: List<Guide>, onSupport: () -> Unit, onOpenGuide: (Long) -> Unit){
    var search by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)){
        Text("Guías", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        OutlinedTextField(value = search, onValueChange = { search = it }, label = { Text("Buscar") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        val filtered = guides.filter { it.titulo.contains(search.trim(), ignoreCase = true) || it.contenido.contains(search.trim(), ignoreCase = true) }
        if (filtered.isEmpty()) Text("No hay guías disponibles", color = SabaUiColors.muted)
        filtered.forEach { guide ->
            Card(onClick = { onOpenGuide(guide.id) }, colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, SabaUiColors.line)){
                Text(guide.titulo, Modifier.fillMaxWidth().padding(16.dp), color = SabaUiColors.ink, fontWeight = FontWeight.Medium)
            }
        }
        OutlinedButton(onClick = onSupport, modifier = Modifier.fillMaxWidth()){ Text("Contactar a soporte") }
    }
}

@Composable
internal fun GuideDetailScreen(guide: Guide?){
    if (guide == null){ Text("Guía no disponible", Modifier.padding(16.dp)); return }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)){
        Text(guide.titulo, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        AndroidView(factory = { context -> WebView(context).apply { settings.allowFileAccess = false } }, modifier = Modifier.fillMaxWidth().weight(1f), update = { view ->
            if (view.tag != guide.contenido){
                view.tag = guide.contenido
                view.loadDataWithBaseURL(null, "<meta name='viewport' content='width=device-width, initial-scale=1'><style>body{margin:0;font:16px/1.6 sans-serif;color:#23353d;overflow-wrap:anywhere}ol,ul{padding-left:24px}li{margin:8px 0}p{margin:0 0 16px}a{color:#00786f}</style>" + guide.contenido, "text/html", "UTF-8", null)
            }
        })
    }
}

private fun openPhoneDialer(context: Context, phone: String){
    try{
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)))
    }catch(e: ActivityNotFoundException){
        Toast.makeText(context, "No hay una aplicación de llamadas instalada", Toast.LENGTH_LONG).show()
    }
}

@Composable
internal fun EmergencyContactsPanel(){
    val context = LocalContext.current
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, SabaUiColors.line)){
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)){
            Text("Emergencias", fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
            listOf("SAMU" to "131", "Bomberos" to "132", "Carabineros" to "133").forEach { (name, phone) ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween){
                    Text(name, color = SabaUiColors.ink)
                    OutlinedButton(onClick = { openPhoneDialer(context, phone) }){ Text(phone) }
                }
            }
        }
    }
}

@Composable
internal fun SupportScreen(contacts: List<SupportContact>){
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)){
        Text("Soporte", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        Button(onClick = {
            try{ context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:sau@sabagroup.com")))
            }catch(e: ActivityNotFoundException){ Toast.makeText(context, "No hay una aplicación de correo instalada", Toast.LENGTH_LONG).show() }
        }, modifier = Modifier.fillMaxWidth()){ Text("Contactar a soporte") }
        if (contacts.isEmpty()) Text("No hay contactos registrados", color = SabaUiColors.muted)
        contacts.forEach { contact ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)){
                Text(contact.nombre, Modifier.weight(1f), color = SabaUiColors.ink)
                OutlinedButton(onClick = { openPhoneDialer(context, contact.telefono) }){ Text(contact.telefono) }
            }
        }
        EmergencyContactsPanel()
    }
}

@Composable
internal fun AccountScreen(session: SessionState, onSignOut: () -> Unit){
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)){
        Text("Cuenta", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, SabaUiColors.line)){
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)){
                Text(session.name.orEmpty(), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
                Text(session.email.orEmpty(), color = SabaUiColors.muted)
                HorizontalDivider(color = SabaUiColors.line)
                Text("Operador de parking", color = SabaUiColors.ink)
            }
        }
        OutlinedButton(onClick = onSignOut, enabled = !session.isLoading, modifier = Modifier.fillMaxWidth()){ Text("Cerrar sesión") }
    }
}
