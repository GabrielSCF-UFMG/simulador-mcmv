package com.example.ui.juros

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JurosRow
import com.example.ui.SimulationViewModel
import com.example.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JurosScreen(viewModel: SimulationViewModel) {
    val inicial by viewModel.jurosInicial.collectAsState()
    val aporte by viewModel.jurosAporte.collectAsState()
    val taxa by viewModel.jurosTaxa.collectAsState()
    val taxaPeriodo by viewModel.jurosTaxaPeriodo.collectAsState()
    val periodo by viewModel.jurosPeriodo.collectAsState()
    val periodoTipo by viewModel.jurosPeriodoTipo.collectAsState()
    val result by viewModel.jurosResult.collectAsState()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var saveDialogOpened by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card Inputs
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
                        imageVector = Icons.Default.Star,
                        contentDescription = "Compound Interest Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Simulador de Juros Compostos",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                CurrencyInputField(
                    value = inicial,
                    onValueChange = { viewModel.jurosInicial.value = it },
                    label = "Valor Inicial",
                    placeholder = "Ex: 5000"
                )

                CurrencyInputField(
                    value = aporte,
                    onValueChange = { viewModel.jurosAporte.value = it },
                    label = "Aporte Mensal",
                    placeholder = "Ex: 500"
                )

                // Taxa and Taxa Periodo Row
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Taxa de Juros de Rendimento",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = taxa,
                            onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) viewModel.jurosTaxa.value = it },
                            placeholder = { Text("Ex: 10") },
                            modifier = Modifier.weight(1.2f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp)
                        )

                        var expandedPeriodoTaxa by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(0.8f)) {
                            OutlinedCard(
                                onClick = { expandedPeriodoTaxa = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = if (taxaPeriodo == "anual") "% ao Ano" else "% ao Mês",
                                    modifier = Modifier.padding(14.dp),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                            DropdownMenu(
                                expanded = expandedPeriodoTaxa,
                                onDismissRequest = { expandedPeriodoTaxa = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("% ao Ano (a.a.)") },
                                    onClick = {
                                        viewModel.jurosTaxaPeriodo.value = "anual"
                                        expandedPeriodoTaxa = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("% ao Mês (a.m.)") },
                                    onClick = {
                                        viewModel.jurosTaxaPeriodo.value = "mensal"
                                        expandedPeriodoTaxa = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Periodo and Periodo Tipo Row
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Período do Investimento",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = periodo,
                            onValueChange = { if (it.all { c -> c.isDigit() }) viewModel.jurosPeriodo.value = it },
                            placeholder = { Text("Ex: 12") },
                            modifier = Modifier.weight(1.2f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp)
                        )

                        var expandedPeriodoTipo by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(0.8f)) {
                            OutlinedCard(
                                onClick = { expandedPeriodoTipo = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = if (periodoTipo == "meses") "Meses" else "Anos",
                                    modifier = Modifier.padding(14.dp),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                            DropdownMenu(
                                expanded = expandedPeriodoTipo,
                                onDismissRequest = { expandedPeriodoTipo = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Meses") },
                                    onClick = {
                                        viewModel.jurosPeriodoTipo.value = "meses"
                                        expandedPeriodoTipo = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Anos") },
                                    onClick = {
                                        viewModel.jurosPeriodoTipo.value = "anos"
                                        expandedPeriodoTipo = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.calculateJuros()
                        },
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Calcular", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.clearJuros() },
                        modifier = Modifier.weight(0.7f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Limpar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section Results
        AnimatedVisibility(visible = result != null) {
            val res = result
            if (res != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Resultado da Simulação",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    // Cards Grid
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Montante Acumulado Final",
                                value = formatCurrency(res.montanteFinal),
                                subtitle = "Patrimônio Total",
                                modifier = Modifier.weight(1f),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                            ResultCard(
                                title = "Total Aportado",
                                value = formatCurrency(res.totalAportado),
                                subtitle = "Do seu próprio bolso",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Juros Ganhos",
                                value = formatCurrency(res.jurosAcumulados),
                                subtitle = "Rendimento total",
                                modifier = Modifier.weight(1f),
                                containerColor = Color(0xFF059669),
                                contentColor = Color.White
                            )
                            ResultCard(
                                title = "Taxa Efetiva",
                                value = "${String.format("%.4f%%", res.taxaMensalEfetiva)} a.m.",
                                subtitle = "Taxa convertida mensal",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Stacked Breakdown Bar
                    StackedBreakdownBar(
                        segments = listOf(
                            Triple(res.totalAportado, Color(0xFF10B981), "Capital Próprio Investido"),
                            Triple(res.jurosAcumulados, Color(0xFF34D399), "Rendimento de Juros")
                        )
                    )

                    // Tip box
                    val percentageGain = (res.jurosAcumulados / res.totalAportado) * 100.0
                    InfoAlertBox(
                        text = "📈 O rendimento de juros sobre o seu capital aportado equivale a um crescimento real de ${String.format("%.1f%%", percentageGain)}% em relação ao dinheiro originalmente guardado!",
                        type = AlertType.SUCCESS
                    )

                    // Save simulation button
                    Button(
                        onClick = {
                            saveTitle = ""
                            saveDialogOpened = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salvar esta Simulação no Histórico", fontWeight = FontWeight.Bold)
                    }

                    // Tabela de Evolução Anualizada
                    Text(
                        text = "Evolução do Investimento (Anualizada)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    JurosTable(res.evolutionTable)
                }
            }
        }
    }

    // Save simulation dialogue
    if (saveDialogOpened) {
        AlertDialog(
            onDismissRequest = { saveDialogOpened = false },
            title = { Text("Salvar Simulação", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Digite um nome ou descrição para identificar esta simulação:", fontSize = 14.sp)
                    OutlinedTextField(
                        value = saveTitle,
                        onValueChange = { saveTitle = it },
                        placeholder = { Text("Ex: Reserva de Emergência - CDB") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentSimulation(saveTitle, "INTEREST")
                        saveDialogOpened = false
                    }
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { saveDialogOpened = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun JurosTable(rows: List<JurosRow>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(vertical = 10.dp, horizontal = 12.dp)
            ) {
                TableHeaderCell("Período", Modifier.weight(0.9f))
                TableHeaderCell("Aportado", Modifier.weight(1.1f))
                TableHeaderCell("Juros Acumulados", Modifier.weight(1.2f))
                TableHeaderCell("Total", Modifier.weight(1.2f))
            }

            // Rows
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                ) {
                    TableCell(row.periodo, Modifier.weight(0.9f), fontWeight = FontWeight.Bold)
                    TableCell(formatCurrency(row.aportado), Modifier.weight(1.1f))
                    TableCell(formatCurrency(row.juros), Modifier.weight(1.2f), color = Color(0xFF059669))
                    TableCell(formatCurrency(row.total), Modifier.weight(1.2f), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }
}
