package com.example.ui.historico

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SavedSimulation
import com.example.ui.SimulationViewModel
import com.example.ui.components.formatCurrency
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoricoScreen(viewModel: SimulationViewModel, onTabSwitchRequested: (String) -> Unit) {
    val savedList by viewModel.savedSimulations.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- SECTION: SAVED SIMULATIONS HISTORY ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Histórico Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Simulações Salvas",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (savedList.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.clearAllSimulations() },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Limpar Tudo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                if (savedList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Nenhuma simulação salva ainda.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Clique em 'Salvar esta Simulação' em qualquer um dos calculadores para vê-la listada aqui.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        savedList.forEach { sim ->
                            SavedSimulationItem(
                                sim = sim,
                                onLoadClicked = {
                                    viewModel.loadSimulation(sim)
                                    val destinationTab = when (sim.type) {
                                        "MCMV" -> "mcmv"
                                        "INTEREST" -> "juros"
                                        "INTEGRATED" -> "integrado"
                                        else -> "mcmv"
                                    }
                                    onTabSwitchRequested(destinationTab)
                                    Toast.makeText(
                                        context,
                                        "Carregado com sucesso na aba ${sim.type}!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                onDeleteClicked = {
                                    viewModel.deleteSimulation(sim.id)
                                    Toast.makeText(context, "Simulação removida.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }
        }

        // --- SECTION: PARAMETROS OFICIAIS MCMV 2026 ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info Icon",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Parâmetros Oficiais MCMV (2026)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                // Faixas Info Cards Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FaixaRuleCard(
                        emoji = "🟢",
                        title = "Faixa 1",
                        income = "Até R$ 3.200 / mês",
                        limitReg = "R$ 275.000",
                        limitSmall = "R$ 210.000",
                        interest = "A partir de 4% a.a.",
                        subsidy = "Até R$ 55.000",
                        downPayment = "~5%",
                        maxTerm = "360 meses",
                        headerColor = Color(0xFF059669)
                    )

                    FaixaRuleCard(
                        emoji = "🔵",
                        title = "Faixa 2",
                        income = "R$ 3.200,01 a R$ 5.000 / mês",
                        limitReg = "R$ 275.000",
                        limitSmall = "R$ 210.000",
                        interest = "Aprox. 4,75% a 6,5% a.a.",
                        subsidy = "Até R$ 35.000",
                        downPayment = "~10%",
                        maxTerm = "360 meses",
                        headerColor = Color(0xFF1E40AF)
                    )

                    FaixaRuleCard(
                        emoji = "🟠",
                        title = "Faixa 3",
                        income = "R$ 5.000,01 a R$ 9.600 / mês",
                        limitReg = "R$ 400.000",
                        limitSmall = "R$ 400.000",
                        interest = "7,66% a 8,16% a.a.",
                        subsidy = "Sem subsídio",
                        downPayment = "~20%",
                        maxTerm = "360 meses",
                        headerColor = Color(0xFFD97706)
                    )

                    FaixaRuleCard(
                        emoji = "🩷",
                        title = "Faixa 4 🆕",
                        income = "R$ 9.600,01 a R$ 13.000 / mês",
                        limitReg = "R$ 600.000",
                        limitSmall = "R$ 600.000",
                        interest = "Aproximadamente 10% a.a.",
                        subsidy = "Sem subsídio",
                        downPayment = "~20%",
                        maxTerm = "420 meses (35 anos)",
                        headerColor = Color(0xFFEC4899)
                    )
                }

                // Comparison Box 2025 vs 2026
                Text(
                    text = "Evolução Recente do Programa (Portaria MCID nº 333)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAF2))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Anterior (Regras 2025)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Text("• Renda máxima até R$ 12.000", fontSize = 10.sp, lineHeight = 14.sp)
                            Text("• Teto Faixa 4 em R$ 500.000", fontSize = 10.sp, lineHeight = 14.sp)
                            Text("• Teto Faixa 3 em R$ 350.000", fontSize = 10.sp, lineHeight = 14.sp)
                            Text("• Faixa 1 até R$ 2.850 de renda", fontSize = 10.sp, lineHeight = 14.sp)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF059669)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Atualizado (Diretrizes 2026)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                            Text("• Classe média até R$ 13.000", fontSize = 10.sp, lineHeight = 14.sp)
                            Text("• Teto Faixa 4 ampliado para R$ 600.000", fontSize = 10.sp, lineHeight = 14.sp)
                            Text("• Teto Faixa 3 ampliado para R$ 400.000", fontSize = 10.sp, lineHeight = 14.sp)
                            Text("• Faixa 1 ampliada até R$ 3.200", fontSize = 10.sp, lineHeight = 14.sp)
                        }
                    }
                }

                // Cidades pequenas box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFFBEB))
                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "🏘 Cidades com até 100 mil habitantes: O teto para habitação popular em municípios de pequeno porte é ajustado para preservar o estímulo à construção local sem supervalorizar o estoque. Os limites ficam fixados em R$ 210.000 para as faixas de subsídio mais acentuadas (Faixas 1 e 2).",
                        fontSize = 11.sp,
                        color = Color(0xFF92400E),
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Footnote
                Text(
                    text = "Nota Informativa: Os custos adicionais como seguros obrigatórios (MIP e DFI), taxas de administração de contrato e a variação da TR (Taxa Referencial) não constam nesta simulação simplificada. Consulte as simulações formais diretamente na plataforma da Caixa Econômica Federal.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun SavedSimulationItem(
    sim: SavedSimulation,
    onLoadClicked: () -> Unit,
    onDeleteClicked: () -> Unit
) {
    val formattedDate = remember(sim.timestamp) {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        sdf.format(Date(sim.timestamp))
    }

    val badgeColor = when (sim.type) {
        "MCMV" -> Color(0xFF1E3A8A)
        "INTEREST" -> Color(0xFF059669)
        "INTEGRATED" -> Color(0xFFD97706)
        else -> Color.Gray
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeColor)
                            .padding(vertical = 2.dp, horizontal = 6.dp)
                    ) {
                        Text(
                            text = sim.type,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = formattedDate,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = sim.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when (sim.type) {
                        "MCMV" -> "Imóvel: ${formatCurrency(sim.inputImovel)} | Parc: ${formatCurrency(sim.outputParcelaInicial)}"
                        "INTEREST" -> "Investido: ${formatCurrency(sim.outputTotalAportado)} | Final: ${formatCurrency(sim.outputMontanteFinal)}"
                        "INTEGRATED" -> "Imóvel: ${formatCurrency(sim.inputImovel)} | Aporte: ${formatCurrency(sim.outputAporteIndicado)}/mês"
                        else -> ""
                    },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onLoadClicked) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Carregar de volta",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onDeleteClicked) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Excluir",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FaixaRuleCard(
    emoji: String,
    title: String,
    income: String,
    limitReg: String,
    limitSmall: String,
    interest: String,
    subsidy: String,
    downPayment: String,
    maxTerm: String,
    headerColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, headerColor.copy(alpha = 0.3f)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor.copy(alpha = 0.1f))
                    .padding(8.dp)
            ) {
                Text(
                    text = "$emoji $title",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = headerColor
                )
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                RuleRow("Renda:", income)
                RuleRow("Imóvel Máximo (Região Metrop.):", limitReg)
                RuleRow("Imóvel Máximo (Cid. Pequena):", limitSmall)
                RuleRow("Taxa de Juros:", interest)
                RuleRow("Subsídio Limite:", subsidy)
                RuleRow("Entrada Mínima:", downPayment)
                RuleRow("Prazo Máximo:", maxTerm)
            }
        }
    }
}

@Composable
fun RuleRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
    }
}
