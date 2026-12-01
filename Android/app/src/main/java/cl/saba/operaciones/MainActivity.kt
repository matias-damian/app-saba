package cl.saba.operaciones

import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel

import android.os.Bundle
import android.os.Build
import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import cl.saba.operaciones.data.AuthRepository
import cl.saba.operaciones.data.ParkingRepository
import cl.saba.operaciones.presentation.HomeViewModel
import cl.saba.operaciones.presentation.SessionViewModel
import cl.saba.operaciones.ui.SabaApp
import cl.saba.operaciones.ui.theme.SabaTheme

class MainActivity : ComponentActivity(){
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK), navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.BLACK))
        val notifications = registerForActivityResult(ActivityResultContracts.RequestPermission()){}
        if (Build.VERSION.SDK_INT >= 33) notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        setContent{
            val session: SessionViewModel = viewModel{ SessionViewModel(AuthRepository(applicationContext)) }
            val home: HomeViewModel = viewModel{ HomeViewModel(ParkingRepository(applicationContext)) }
            SabaTheme(darkTheme = false){
                SabaApp(session, home, onSignIn = { session.signIn(this) })
            }
        }
    }
}
