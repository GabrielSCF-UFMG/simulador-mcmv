package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SimulationViewModel
import com.example.ui.integrado.IntegradoScreen
import com.example.ui.juros.JurosScreen
import com.example.ui.mcmv.McmvScreen
import com.example.ui.historico.HistoricoScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeStyle by remember { mutableStateOf("natural") }
            MyApplicationTheme(themeStyle = themeStyle) {
                val viewModel: SimulationViewModel = viewModel()
                var currentTab by remember { mutableStateOf("mcmv") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = when (currentTab) {
                                        "mcmv" -> "Simulador MCMV 2026"
                                        "juros" -> "Juros Compostos"
                                        "integrado" -> "Plano Integrado"
                                        "historico" -> "Histórico & Parâmetros"
                                        else -> "Simulador MCMV"
                                    },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                )
                            },
                            actions = {
                                Box(
                                    modifier = Modifier
                                        .padding(end = 12.dp)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable {
                                            themeStyle = if (themeStyle == "natural") "vibrant" else "natural"
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("theme_toggle_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (themeStyle == "natural") "🌿 Natural" else "⚡ Vibrante",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                titleContentColor = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            NavigationBarItem(
                                selected = currentTab == "mcmv",
                                onClick = { currentTab = "mcmv" },
                                icon = { Icon(Icons.Default.Home, contentDescription = "MCMV", modifier = Modifier.size(24.dp)) },
                                label = { Text("MCMV", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("tab_mcmv")
                            )

                            NavigationBarItem(
                                selected = currentTab == "juros",
                                onClick = { currentTab = "juros" },
                                icon = { Icon(Icons.Default.Star, contentDescription = "Juros", modifier = Modifier.size(24.dp)) },
                                label = { Text("Juros", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("tab_juros")
                            )

                            NavigationBarItem(
                                selected = currentTab == "integrado",
                                onClick = { currentTab = "integrado" },
                                icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Plano Integrado", modifier = Modifier.size(24.dp)) },
                                label = { Text("Integrado", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("tab_integrado")
                            )

                            NavigationBarItem(
                                selected = currentTab == "historico",
                                onClick = { currentTab = "historico" },
                                icon = { Icon(Icons.Default.List, contentDescription = "Histórico", modifier = Modifier.size(24.dp)) },
                                label = { Text("Histórico", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("tab_historico")
                            )
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (currentTab) {
                            "mcmv" -> McmvScreen(viewModel = viewModel)
                            "juros" -> JurosScreen(viewModel = viewModel)
                            "integrado" -> IntegradoScreen(viewModel = viewModel)
                            "historico" -> HistoricoScreen(
                                viewModel = viewModel,
                                onTabSwitchRequested = { currentTab = it }
                            )
                        }
                    }
                }
            }
        }
    }
}
