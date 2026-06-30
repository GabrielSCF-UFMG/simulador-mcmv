package com.example.ui.mcmv

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AmortizationRow
import com.example.data.SimulationCalculator
import com.example.ui.SimulationViewModel
import com.example.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun McmvScreen(viewModel: SimulationViewModel) {
    val renda by viewModel.mcmvRenda.collectAsState()
    val imovel by viewModel.mcmvImovel.collectAsState()
    val fgts by viewModel.mcmvFgts.collectAsState()
    val prazo by viewModel.mcmvPrazo.collectAsState()
    val sistema by viewModel.mcmvSistema.collectAsState()
    val muniPequeno by viewModel.mcmvMunicipioPequeno.collectAsState()
    val result by viewModel.mcmvResult.collectAsState()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var showFullAmortization by remember { mutableStateOf(false) }
    var saveDialogOpened by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }

    // Dynamic faixa detection for Live Preview
    val parsedRenda = renda.toDoubleOrNull() ?: 0.0
    val detectedFaixa = remember(parsedRenda) { SimulationCalculator.getFaixa(parsedRenda) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card: Inputs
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
                        imageVector = Icons.Default.Home,
                        contentDescription = "MCMV Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Dados do Imóvel e Perfil",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                CurrencyInputField(
                    value = renda,
                    onValueChange = { viewModel.mcmvRenda.value = it },
                    label = "Renda Bruta Familiar Mensal",
                    placeholder = "Ex: 4500"
                )

                CurrencyInputField(
                    value = imovel,
                    onValueChange = { viewModel.mcmvImovel.value = it },
                    label = "Valor do Imóvel Desejado",
                    placeholder = "Ex: 220000"
                )

                CurrencyInputField(
                    value = fgts,
                    onValueChange = { viewModel.mcmvFgts.value = it },
                    label = "FGTS Disponível",
                    placeholder = "Ex: 10000"
                )

                // Prazo dropdown or selection
                Column {
                    Text(
                        text = "Prazo do Financiamento",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    var expandedPrazo by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            onClick = { expandedPrazo = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = when (prazo) {
                                    420 -> "35 anos — 420 meses (Faixa 4)"
                                    360 -> "30 anos — 360 meses"
                                    300 -> "25 anos — 300 meses"
                                    240 -> "20 anos — 240 meses"
                                    180 -> "15 anos — 180 meses"
                                    else -> "$prazo meses"
                                },
                                modifier = Modifier.padding(14.dp),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        DropdownMenu(
                            expanded = expandedPrazo,
                            onDismissRequest = { expandedPrazo = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            listOf(420, 360, 300, 240, 180).forEach { p ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (p) {
                                                420 -> "35 anos — 420 meses (Faixa 4)"
                                                360 -> "30 anos — 360 meses"
                                                300 -> "25 anos — 300 meses"
                                                240 -> "20 anos — 240 meses"
                                                180 -> "15 anos — 180 meses"
                                                else -> "$p meses"
                                            }
                                        )
                                    },
                                    onClick = {
                                        viewModel.mcmvPrazo.value = p
                                        expandedPrazo = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Amortization dropdown
                Column {
                    Text(
                        text = "Sistema de Amortização",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    var expandedAmort by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            onClick = { expandedAmort = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = if (sistema == "sac") "SAC (Parcelas Decrescentes)" else "PRICE (Parcelas Constantes)",
                                modifier = Modifier.padding(14.dp),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        DropdownMenu(
                            expanded = expandedAmort,
                            onDismissRequest = { expandedAmort = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            DropdownMenuItem(
                                text = { Text("SAC (parcelas iniciais maiores, amortização constante)") },
                                onClick = {
                                    viewModel.mcmvSistema.value = "sac"
                                    expandedAmort = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("PRICE (parcelas iniciais menores, parcelas constantes)") },
                                onClick = {
                                    viewModel.mcmvSistema.value = "price"
                                    expandedAmort = false
                                }
                            )
                        }
                    }
                }

                // Municipio pequeno switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.mcmvMunicipioPequeno.value = !muniPequeno }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Município com até 100 mil hab.?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ajusta o teto de subsídio e valor máximo do imóvel",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = muniPequeno,
                        onCheckedChange = { viewModel.mcmvMunicipioPequeno.value = it }
                    )
                }

                // Live Faixa Badge Preview
                AnimatedVisibility(visible = parsedRenda > 0.0) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = "Sua Faixa de Enquadramento (Previsão):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (detectedFaixa != null) {
                            val limit = if (muniPequeno) detectedFaixa.imovelMaxMuni else detectedFaixa.imovelMax
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFEFF6FF),
                                    contentColor = Color(0xFF1E40AF)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${detectedFaixa.emoji} ${detectedFaixa.label} (Até R$ ${formatCurrency(detectedFaixa.rendaMax)})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Imóvel máximo: ${formatCurrency(limit)}\n" +
                                                "Subsídio máximo: ${formatCurrency(detectedFaixa.subsidioMaxValor)}\n" +
                                                "Juros base: ${detectedFaixa.descJuros}",
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        } else {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFFFBEB),
                                    contentColor = Color(0xFF92400E)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "⚪ Renda excede o limite do MCMV (R$ 13.000). Simulação será no formato de mercado livre (SFH).",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(12.dp)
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
                            viewModel.calculateMCMV()
                        },
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Calcular", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.clearMCMV()
                            showFullAmortization = false
                        },
                        modifier = Modifier.weight(0.7f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Limpar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section: Results
        AnimatedVisibility(visible = result != null) {
            val res = result
            if (res != null) {
                val inputImovelParsed = imovel.toDoubleOrNull() ?: 0.0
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

                    // Error warning about property limit
                    val currentLimit = if (muniPequeno) res.faixa?.imovelMaxMuni else res.faixa?.imovelMax
                    if (currentLimit != null && inputImovelParsed > currentLimit) {
                        InfoAlertBox(
                            text = "🚫 O valor selecionado (${formatCurrency(inputImovelParsed)}) ultrapassa o limite máximo permitido para o imóvel na ${res.faixa?.label}: ${formatCurrency(currentLimit)}.",
                            type = AlertType.DANGER
                        )
                    }

                    // Grid of 6 Result cards
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Encargo Inicial",
                                value = formatCurrency(res.parcelaInicial),
                                subtitle = "${String.format("%.1f%%", res.comprometimento)}% da renda familiar",
                                modifier = Modifier.weight(1f),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                            ResultCard(
                                title = "Saldo Financiado",
                                value = formatCurrency(res.saldoFinanciado),
                                subtitle = "Em ${prazo} meses",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Subsídio Estimado",
                                value = formatCurrency(res.subsidioEstimado),
                                subtitle = "Auxílio governamental",
                                modifier = Modifier.weight(1f),
                                containerColor = Color(0xFF059669),
                                contentColor = Color.White
                            )
                            ResultCard(
                                title = "Entrada Mínima",
                                value = formatCurrency(res.entradaMin),
                                subtitle = "${res.faixa?.entradaPct?.let { String.format("%.0f%%", it * 100.0) } ?: "20"}% do imóvel",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Juros do Financiamento",
                                value = formatCurrency(res.jurosTotais),
                                subtitle = "Acumulado no prazo",
                                modifier = Modifier.weight(1f),
                                containerColor = Color(0xFFD97706),
                                contentColor = Color.White
                            )
                            ResultCard(
                                title = "Pagamento Total",
                                value = formatCurrency(res.totalPago + res.entradaMin),
                                subtitle = "Entrada + Parcelas",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Custom Visual Stacked Bar Chart
                    StackedBreakdownBar(
                        segments = listOf(
                            Triple(res.entradaMin - res.subsidioEstimado, Color(0xFF10B981), "Entrada Recursos Próprios"),
                            Triple(res.subsidioEstimado, Color(0xFFF59E0B), "Subsídio Aplicado"),
                            Triple(res.saldoFinanciado, Color(0xFF1E3A8A), "Financiamento Bancário")
                        )
                    )

                    // Consignation / Affordability limits warnings
                    if (res.comprometimento > 30.0) {
                        InfoAlertBox(
                            text = "⚠️ Alerta de Margem de Consignação: A prestação compromete ${String.format("%.1f%%", res.comprometimento)}% da renda bruta declarada. Agentes financeiros limitam este encargo em até 30% da renda. Considere ampliar o prazo ou a entrada.",
                            type = AlertType.DANGER
                        )
                    } else {
                        InfoAlertBox(
                            text = "✅ Índice de Renda Saudável: A prestação compromete ${String.format("%.1f%%", res.comprometimento)}% da renda familiar, enquadrando-se dentro das regras normativas de análise de crédito.",
                            type = AlertType.SUCCESS
                        )
                    }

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

                    // Table: Evolution with Expander
                    Text(
                        text = "Evolução do Financiamento",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    val tableRows = if (showFullAmortization) res.amortizationTable else res.amortizationTable.take(12)
                    
                    AmortizationTable(tableRows)

                    Button(
                        onClick = { showFullAmortization = !showFullAmortization },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (showFullAmortization) "Ocultar Período Estendido" else "Mostrar Evolução Completa (${res.amortizationTable.size} parcelas)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                        placeholder = { Text("Ex: Imóvel em SP - 300k") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentSimulation(saveTitle, "MCMV")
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
fun AmortizationTable(rows: List<AmortizationRow>) {
    val scrollState = rememberScrollState()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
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
                TableHeaderCell("Parcela", Modifier.width(60.dp))
                TableHeaderCell("Prestação", Modifier.width(100.dp))
                TableHeaderCell("Amortização", Modifier.width(100.dp))
                TableHeaderCell("Juros Cobrados", Modifier.width(100.dp))
                TableHeaderCell("Saldo Devedor", Modifier.width(110.dp))
            }

            // Data Rows
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                ) {
                    TableCell("${row.mes}ª", Modifier.width(60.dp))
                    TableCell(formatCurrency(row.parcela), Modifier.width(100.dp), fontWeight = FontWeight.Bold)
                    TableCell(formatCurrency(row.amortizacao), Modifier.width(100.dp))
                    TableCell(formatCurrency(row.juros), Modifier.width(100.dp))
                    TableCell(formatCurrency(row.saldo), Modifier.width(110.dp), color = MaterialTheme.colorScheme.primary)
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun TableHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp
    )
}

@Composable
fun TableCell(
    text: String,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = Color.Unspecified
) {
    Text(
        text = text,
        modifier = modifier,
        fontWeight = fontWeight,
        fontSize = 12.sp,
        color = color
    )
}
