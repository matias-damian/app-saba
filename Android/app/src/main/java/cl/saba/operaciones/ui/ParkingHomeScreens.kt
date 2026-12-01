package cl.saba.operaciones.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.saba.operaciones.domain.Incident
import cl.saba.operaciones.domain.IncidentStatus

@Composable
internal fun ParkingDashboardContent(
    name: String,
    commune: String,
    spaces: Int,
    incidents: List<Incident>,
    onChangeParking: () -> Unit,
    onStatus: () -> Unit,
    onIncident: () -> Unit,
    onIncidentList: () -> Unit,
    onDetail: (String) -> Unit
) {
    val active = incidents.filter { it.status != IncidentStatus.CERRADO }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(name, fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
                Text(commune, fontSize = 12.sp, color = SabaUiColors.muted)
                Text("$spaces plazas registradas", fontSize = 12.sp, color = SabaUiColors.muted)
            }
            TextButton(onClick = onChangeParking) { Text("Cambiar", fontSize = 12.sp, color = SabaUiColors.darkBlue) }
        }
        Card(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onStatus),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SabaUiColors.paleBlue)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Estado del parking", fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp, color = SabaUiColors.ink)
                    StatusBadge(if (active.isEmpty()) "Sin incidentes abiertos" else "Con incidentes abiertos")
                }
                Text("${active.size} incidentes abiertos", fontSize = 13.sp, color = SabaUiColors.ink)
                Text("Ver estado", fontSize = 11.sp, color = SabaUiColors.darkBlue)
            }
        }
        Button(
            onClick = onIncident,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SabaUiColors.darkBlue),
            shape = RoundedCornerShape(9.dp)
        ) { Text("Reportar incidente") }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("Incidentes abiertos", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
            TextButton(onClick = onIncidentList) { Text("Ver todos · ${incidents.size}", fontSize = 11.sp) }
        }
        if (active.isEmpty()) {
            InfoCard("No hay incidentes registrados", "Los nuevos reportes aparecerán aquí.", null)
        } else {
            active.take(2).forEach { item ->
                InfoCard("${item.equipment} · ${item.failure}",
                    "${item.reference} · Prioridad ${item.priority.label.lowercase()}",
                    item.status.label, onClick = { onDetail(item.reference) })
            }
        }

    }
}

@Composable
internal fun ParkingStatusContent(
    name: String,
    incidents: List<Incident>,
    onRefresh: () -> Unit
) {
    val active = incidents.filter { it.status != IncidentStatus.CERRADO }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFF5F9FA)).verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusBadge(if (active.isEmpty()) "Sin incidentes abiertos" else "Con incidentes abiertos")
                Text("Estado del parking · $name", fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink)
                Text("${active.size} incidentes pendientes de cierre",
                    fontSize = 13.sp, color = SabaUiColors.muted)
            }
        }
        Text("Equipos y fallas registradas", color = SabaUiColors.ink,
            fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        if (active.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Text("No hay fallas reportadas pendientes de cierre",
                    Modifier.fillMaxWidth().padding(16.dp), color = SabaUiColors.muted)
            }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column {
                    active.forEachIndexed { index, incident ->
                        EquipmentRow(incident.equipment, "${incident.failure} · ${incident.reference}",
                            incident.status.label)
                        if (index != active.lastIndex) HorizontalDivider(color = SabaUiColors.line)
                    }
                }
            }
        }
        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("Actualizar", color = SabaUiColors.turquoise)
        }
    }
}

@Composable
internal fun StatusBadge(label: String) {
    Text(label, fontWeight = FontWeight.Medium, color = SabaUiColors.ink, fontSize = 12.sp)
}


@Composable
private fun InfoCard(title: String, subtitle: String, badge: String?, onClick: (() -> Unit)? = null) {
    Card(
        modifier = if (onClick == null) Modifier else Modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SabaUiColors.line),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = SabaUiColors.ink, fontSize = 13.sp)
            Text(subtitle, color = SabaUiColors.muted, fontSize = 11.sp)
            if (badge != null) StatusBadge(badge)
        }
    }
}


@Composable
private fun EquipmentRow(title: String, description: String, status: String) {
    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.size(38.dp).background(SabaUiColors.paleBlue, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) { Text("▣", color = SabaUiColors.turquoise, fontSize = 18.sp) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = SabaUiColors.ink)
            Text(description, fontSize = 10.sp, color = SabaUiColors.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            StatusBadge(status)
        }
    }
}
