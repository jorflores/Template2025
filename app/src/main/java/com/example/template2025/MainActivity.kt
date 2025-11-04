package com.example.template2025

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.android_login_auth.helpers.signInWithGoogleAndGetFirebaseIdToken
import com.example.template2025.composables.MainScaffold
import com.example.template2025.navigation.Route
import com.example.template2025.screens.LoginScreen
import com.example.template2025.ui.theme.Template2025Theme
import com.example.template2025.viewModel.AppViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Template2025Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppRoot(
                        modifier = Modifier.padding(innerPadding),
                        activity = this@MainActivity
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun AppRoot(modifier: Modifier = Modifier, activity: Activity) {

    val vm: AppViewModel = viewModel()
    val nav = rememberNavController()
    val state by vm.auth.collectAsState()

    LaunchedEffect(state) {
        if (!state.isLoading) {
            val route = if (state.isLoggedIn)
                Route.Main.route
                else Route.Auth.route
            nav.navigate(route) {
            }
        }
    }

    NavHost(navController = nav, startDestination = Route.Splash.route) {
        composable(Route.Splash.route) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Cargando...")
                }
            }
        }

        // AUTH FLOW (sin Drawer/BottomBar)
        composable(Route.Auth.route) {
            LoginScreen(activity, vm)
        }

        // MAIN FLOW (con Scaffold + Drawer + BottomBar)
        composable(Route.Main.route) {
            MainScaffold(
                onLogoutClick = { vm.logout() },
                onNavigateToAuth = {
                    nav.navigate(Route.Auth.route) { popUpTo(0) } // limpia back stack
                }, vm
            )
        }
    }

}



@Composable
fun GoogleSignInButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val resId = if (isSystemInDarkTheme())
        R.drawable.ic_google_signin_dark   // copia de android_dark_rd_na@3x.png
    else
        R.drawable.ic_google_signin_light  // copia de android_light_rd_na@3x.png

    Image(
        painter = painterResource(resId),
        contentDescription = "Sign in with Google",
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        contentScale = ContentScale.Fit      // mantiene la proporción del PNG
    )
}

@RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
@Composable
fun SignInScreen(
    activity: Activity,
    onSignedIn: (String) -> Unit,
    onError: (Throwable) -> Unit
) {
    val scope = rememberCoroutineScope()

    GoogleSignInButton(onClick = {
        scope.launch {
            try {
                val firebaseIdToken = signInWithGoogleAndGetFirebaseIdToken(activity)
                onSignedIn(firebaseIdToken)
            } catch (t: Throwable) {
                Toast
                    .makeText(activity, t.message ?: "Sign-in failed", Toast.LENGTH_LONG)
                    .show()
                onError(t)
            }
        }
    })
}
