# Saba · Operaciones

Sistema para **reportar y dar seguimiento a fallas en los estacionamientos de Saba**. Tiene dos partes que trabajan juntas:

| Parte | Qué es | Para quién |
|---|---|---|
| **App Android** (`Android/`) | App móvil para reportar un incidente (equipo, falla, prioridad, fotos), ver su estado y consultar guías y contactos. | Operadores en terreno |
| **Aplicación web SAC** (`SAC/`) | Página web de gestión (*Servicio de atención al cliente*) y el servidor que la respalda. Recibe los incidentes de la app y permite darles seguimiento y cerrarlos. | Equipo de soporte |

🌐 **Aplicación web:** https://sac.dogao.org/
La app Android se conecta a esta misma dirección.

---

## Usar la aplicación web

No hay nada que instalar: solo necesitas un navegador.

1. Abre **https://sac.dogao.org/**
2. Escribe la contraseña de acceso y pulsa **Entrar**.
3. Desde el menú lateral puedes ir a:
   - **Resumen:** estado general y últimos incidentes.
   - **Incidentes:** ver los reportes que llegan desde la app, escribir seguimientos y **cerrar** el caso.
   - **Guías:** instrucciones de ayuda para el equipo.
   - **Contactos:** teléfonos del personal de soporte.

---

## Cómo funciona

```
 App Android  ──── HTTPS ────►  SAC (Spring Boot)  ◄────  Aplicación web (navegador)
 (reporta fallas)               · API REST en /api         (login con contraseña)
                                · base de datos saba.db
                                · fotos en evidencias/
```

1. El operador abre la app, inicia sesión con su cuenta **Microsoft** y elige el estacionamiento.
2. Reporta una falla: equipo, tipo de falla, prioridad, observaciones (mínimo 10 caracteres) y hasta 5 fotos.
3. El incidente llega a SAC. El equipo de soporte lo ve en la aplicación web, escribe seguimientos y lo cierra.
4. El operador puede ver el estado y el historial desde la app.

---

## Contenido del repositorio

```
app-saba-master/
├── app-release.apk        App Android ya compilada (lista para instalar)
├── LICENSE                Apache 2.0
├── Android/               Código fuente de la app (Kotlin + Jetpack Compose)
│   ├── app/src/main/java/cl/saba/operaciones/
│   │   ├── ui/            Pantallas (inicio de sesión, estacionamientos, incidentes)
│   │   ├── presentation/  ViewModels
│   │   ├── data/          Conexión con SAC (Retrofit), login Microsoft, borradores y notificaciones
│   │   └── domain/        Modelos (Incident, Parking)
│   └── app/src/main/assets/parkings.json   Lista de estacionamientos
└── SAC/
    ├── backend/           Servidor Java (Spring Boot 3.5, Java 17, SQLite)
    │   ├── sac.jar        Servidor ya compilado
    │   └── src/           Código fuente
    └── frontend/          Aplicación web (HTML, CSS y JavaScript, sin compilar)
```

---


## 1. Compilar la app Android

**Requisitos:** Android Studio (o JDK 17 + Android SDK), Android 7.0 o superior en el teléfono (minSdk 24).

```bash
cd Android
./gradlew assembleDebug        # genera el APK de pruebas
./gradlew assembleRelease      # genera el APK de publicación
./gradlew test                 # ejecuta las pruebas
```
El APK queda en `Android/app/build/outputs/apk/`. Para instalarlo en el teléfono, copia el archivo y ábrelo (permite "instalar apps de orígenes desconocidos" si te lo pide). También puedes instalar directamente el `app-release.apk` del repositorio.


## 2. Qué hace cada parte

### Aplicación web SAC
- **Resumen** con métricas e incidentes recientes.
- **Incidentes:** lista, detalle con historial de seguimiento, comentarios y botón para **cerrar** el caso con su resolución. Estados: `ABIERTO` y `CERRADO`.
- **Guías** de ayuda y **Contactos** de soporte: crear, editar y consultar.

### App Android
- Inicio de sesión con cuenta Microsoft.
- Selección del estacionamiento (lista en `parkings.json`).
- Reporte de incidente con catálogo de equipos y fallas: cajero automático, terminal POS, lector LPR, barrera, borna, CCTV, TAG y boleta electrónica.
- Adjuntar hasta 5 fotos (JPG, PNG, WEBP, HEIC y otros formatos de cámara; máx. 10 MB c/u).
- Borrador que se conserva si no terminas de enviarlo, y notificaciones sobre los incidentes.
- Consulta de guías y contactos de soporte.

---

## Licencia

Apache License 2.0. Ver el archivo [`LICENSE`](LICENSE).
