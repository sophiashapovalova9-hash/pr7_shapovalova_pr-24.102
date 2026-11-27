package com.example.pr7_shapovalova_pr_24102

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.content.Context
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.pr7_shapovalova_pr_24102.screen.LandingScreen
import com.example.pr7_shapovalova_pr_24102.screen.LoginScreen
import com.example.pr7_shapovalova_pr_24102.screen.MenuScreen
import com.example.pr7_shapovalova_pr_24102.screen.OnboardingFlow
import com.example.pr7_shapovalova_pr_24102.screen.RegisterScreen
import com.example.pr7_shapovalova_pr_24102.screen.ScheduleScreen
import com.example.pr7_shapovalova_pr_24102.screen.SplashScreen
import com.example.pr7_shapovalova_pr_24102.screen.SuccessScreen
import com.example.pr7_shapovalova_pr_24102.ui.theme.White
import com.example.pr7_shapovalova_pr_24102.ui.theme.Pr7Theme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Pr7Theme {
                Surface(modifier = Modifier.fillMaxSize(), color = White) {
                    AppNav()
                }
            }
        }
    }
}

@Composable
fun AppNav() {

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("gaametime", Context.MODE_PRIVATE)

    var screen by remember { mutableStateOf("splash") }

    when (screen) {

        "splash" -> SplashScreen(onDone = {
            screen = if (prefs.getBoolean("onboarding_done", false)) "login" else "onboarding"
        })

        "onboarding" -> OnboardingFlow(
            isFirstLaunch = !prefs.getBoolean("onboarding_done", false),
            onFinish = {
                if (!prefs.getBoolean("onboarding_done", false)) {
                    prefs.edit().putBoolean("onboarding_done", true).apply()
                    screen = "register"
                } else {
                    screen = "login"
                }
            }
        )

        "register" -> RegisterScreen(
            onDone = { screen = "login" },
            onLogin = { screen = "login" }
        )

        "login" -> LoginScreen(
            onDone = { screen = "landing" },
            onRegister = { screen = "register" }
        )

        "landing" -> LandingScreen(
            onSchedule = { screen = "schedule" },
            onMenu = { screen = "menu" }
        )

        "menu" -> MenuScreen(
            onClose = { screen = "landing" },
            onSchedule = { screen = "schedule" },
            onLogout = {
                prefs.edit().putBoolean("onboarding_done", true).apply()
                screen = "login"
            }
        )

        "schedule" -> ScheduleScreen(
            onPublish = { screen = "success" },
            onBack = { screen = "landing" }
        )

        "success" -> SuccessScreen(onDone = { screen = "landing" })
    }
}