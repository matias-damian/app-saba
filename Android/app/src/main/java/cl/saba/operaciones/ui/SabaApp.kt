package cl.saba.operaciones.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.saba.operaciones.presentation.HomeViewModel
import cl.saba.operaciones.presentation.SessionViewModel

@Composable
fun SabaApp(session: SessionViewModel, home: HomeViewModel, onSignIn: () -> Unit) {
    val sessionState by session.uiState.collectAsStateWithLifecycle()
    val homeState by home.uiState.collectAsStateWithLifecycle()
    val showHome = sessionState.isSignedIn

    AnimatedContent(
        targetState = showHome,
        transitionSpec = {
            fadeIn(tween(180)) togetherWith fadeOut(tween(120))
        },
        label = "SessionTransition"
    ) { targetShowHome ->
        if (targetShowHome) {
            HomeScreen(
                homeState,
                sessionState,
                home::selectParking,
                home::loadParkings,
                onSignOut = session::signOut,
                onRefreshResources = home::loadResources
            )
        } else {
            SignInScreen(sessionState, session.isConfigured, onSignIn)
        }
    }
}
