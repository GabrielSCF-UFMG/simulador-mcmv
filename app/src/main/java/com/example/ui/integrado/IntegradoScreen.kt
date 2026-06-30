package com.example.ui.integrado

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IntegradoRow
import com.example.data.SimulationCalculator
import com.example.ui.SimulationViewModel
import com.example.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntegradoScreen(viewModel: SimulationViewModel) {
    val imovel by viewModel.intImovel.collectAsState()
    val pctEntrada by viewModel.intPctEntrada.collectAsState()
    val fgts by viewModel.intFgts.collectAsState()
    val guardado by viewModel.intGuardado.collectAsState()
    val prazo by viewModel.intPrazo.collectAsState()
    val prazoTipo by viewModel.intPrazoTipo.collectAsState()
    val taxa by viewModel.intTaxa.collectAsState()
    val renda by viewModel.intRenda.collectAsState()
    val prazoFin by viewModel.intPrazoFin.collectAsState()
    val muniPequeno by viewModel.intMunicipioPequeno.collectAsState()
    val result by viewModel.integradoResult.collectAsState()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var saveDialogOpened by remember { mutableStateOf(false) }
    var saveTitle by remember { mutableStateOf("") }

    // Live faixa preview for integrated view
    val parsedRenda = renda.toDoubleOrNull() ?: 0.0
    val detectedFaixa = remember(parsedRenda) { SimulationCalculator.getFaixa(parsedRenda) }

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
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Integrado Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Plano Integrado: Planeje sua Entrada",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "Descubra o valor ideal do aporte mensal para acumular o valor de entrada necessário do imóvel no prazo que você escolher.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )

                Divider(color = MaterialTheme.colorScheme.outlineVariant)

                CurrencyInputField(
                    value = imovel,
                    onValueChange = { viewModel.intImovel.value = it },
                    label = "Valor de Compra do Imóvel",
                    placeholder = "Ex: 280000"
                )

                // Percent of down payment input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "% de Entrada Mínima Necessária",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pctEntrada,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) viewModel.intPctEntrada.value = it },
                        placeholder = { Text("Ex: 20") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        trailingIcon = { Text("%", fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp)) }
                    )
                    Text(
                        text = "MCMV exige mínimo de 5% a 20%",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                CurrencyInputField(
                    value = fgts,
                    onValueChange = { viewModel.intFgts.value = it },
                    label = "Saldo de FGTS Atual",
                    placeholder = "Ex: 8000"
                )

                CurrencyInputField(
                    value = guardado,
                    onValueChange = { viewModel.intGuardado.value = it },
                    label = "Capital Disponível Hoje (Reserva)",
                    placeholder = "Ex: 5000"
                )

                // Prazo para acumular
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Prazo Máximo para Acumular",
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
                            value = prazo,
                            onValueChange = { if (it.all { c -> c.isDigit() }) viewModel.intPrazo.value = it },
                            placeholder = { Text("Ex: 36") },
                            modifier = Modifier.weight(1.2f),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp)
                        )

                        var expandedPrazoTipo by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(0.8f)) {
                            OutlinedCard(
                                onClick = { expandedPrazoTipo = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = if (prazoTipo == "meses") "Meses" else "Anos",
                                    modifier = Modifier.padding(14.dp),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                            DropdownMenu(
                                expanded = expandedPrazoTipo,
                                onDismissRequest = { expandedPrazoTipo = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Meses") },
                                    onClick = {
                                        viewModel.intPrazoTipo.value = "meses"
                                        expandedPrazoTipo = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Anos") },
                                    onClick = {
                                        viewModel.intPrazoTipo.value = "anos"
                                        expandedPrazoTipo = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Rentabilidade mensal esperada
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Rentabilidade Mensal Esperada do Investimento",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = taxa,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) viewModel.intTaxa.value = it },
                        placeholder = { Text("Ex: 0.8") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        trailingIcon = { Text("% a.m.", fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp)) }
                    )
                    Text(
                        text = "Ex: Poupança (~0.5%), Selic/CDB (~0.8%)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                CurrencyInputField(
                    value = renda,
                    onValueChange = { viewModel.intRenda.value = it },
                    label = "Sua Renda Familiar Bruta",
                    placeholder = "Ex: 5000"
                )

                // Future financing term dropdown
                Column {
                    Text(
                        text = "Prazo Desejado do Financiamento",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    var expandedPrazoFin by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            onClick = { expandedPrazoFin = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = when (prazoFin) {
                                    420 -> "35 anos — 420 meses (Faixa 4)"
                                    360 -> "30 anos — 360 meses"
                                    300 -> "25 anos — 300 meses"
                                    240 -> "20 anos — 240 meses"
                                    else -> "$prazoFin meses"
                                },
                                modifier = Modifier.padding(14.dp),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        DropdownMenu(
                            expanded = expandedPrazoFin,
                            onDismissRequest = { expandedPrazoFin = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            listOf(420, 360, 300, 240).forEach { p ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (p) {
                                                420 -> "35 anos — 420 meses (Faixa 4)"
                                                360 -> "30 anos — 360 meses"
                                                300 -> "25 anos — 300 meses"
                                                240 -> "20 anos — 240 meses"
                                                else -> "$p meses"
                                            }
                                        )
                                    },
                                    onClick = {
                                        viewModel.intPrazoFin.value = p
                                        expandedPrazoFin = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Small municipality switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.intMunicipioPequeno.value = !muniPequeno }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Município do Imóvel Pequeno?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Cidade com menos de 100 mil habitantes",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = muniPequeno,
                        onCheckedChange = { viewModel.intMunicipioPequeno.value = it }
                    )
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.calculateIntegrado()
                        },
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Calcular", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.clearIntegrado() },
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
                        text = "Planejamento e Estruturação Técnica",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    // Faixa detected wrap
                    if (res.faixa != null) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFEFF6FF),
                                contentColor = Color(0xFF1E40AF)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${res.faixa.emoji} ${res.faixa.label} detectada — Renda ${formatCurrency(renda.toDoubleOrNull() ?: 0.0)} | Juros base: ${String.format("%.2f%%", res.faixa.juros * 100.0)}% a.a.",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Property limit warning
                    val inputImovelParsed = imovel.toDoubleOrNull() ?: 0.0
                    val currentLimit = if (muniPequeno) res.faixa?.imovelMaxMuni else res.faixa?.imovelMax
                    if (currentLimit != null && inputImovelParsed > currentLimit) {
                        InfoAlertBox(
                            text = "🚫 Incompatibilidade de Limites: O imóvel avaliado em ${formatCurrency(inputImovelParsed)} supera as restrições normativas vigentes da ${res.faixa?.label} (Máximo permitido: ${formatCurrency(currentLimit)}).",
                            type = AlertType.DANGER
                        )
                    }

                    // 6 Result cards grid
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Aporte Mensal Indicado",
                                value = formatCurrency(res.aporteNecessario),
                                subtitle = "Durante $prazo $prazoTipo",
                                modifier = Modifier.weight(1f),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                            ResultCard(
                                title = "Alvo de Entrada",
                                value = formatCurrency(res.entradaMeta),
                                subtitle = "$pctEntrada% do valor do imóvel",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Saldo de Partida",
                                value = formatCurrency(res.guardadoEFgts),
                                subtitle = "FGTS + Reserva Inicial",
                                modifier = Modifier.weight(1f)
                            )
                            ResultCard(
                                title = "Subsídio Estimado",
                                value = formatCurrency(res.subsidioEstimado),
                                subtitle = "Desconto do governo",
                                modifier = Modifier.weight(1f),
                                containerColor = Color(0xFF059669),
                                contentColor = Color.White
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResultCard(
                                title = "Financiamento Futuro",
                                value = formatCurrency(res.saldoFinanciado),
                                subtitle = "Saldo a ser amortizado",
                                modifier = Modifier.weight(1f)
                            )
                            ResultCard(
                                title = "Futura Prestação (PRICE)",
                                value = formatCurrency(res.prestacaoPrice),
                                subtitle = if (renda.isNotBlank()) "${String.format("%.1f%%", res.comprometimentoFuturo)}% da renda" else "Sem renda informada",
                                modifier = Modifier.weight(1f),
                                containerColor = if (res.comprometimentoFuturo > 30.0) Color(0xFFD97706) else Color(0xFF059669),
                                contentColor = Color.White
                            )
                        }
                    }

                    // Custom alerts based on savings effort
                    val parsedRendaD = renda.toDoubleOrNull() ?: 0.0
                    if (res.aporteNecessario > 0.0 && parsedRendaD > 0.0) {
                        val pctDoOrcamento = (res.aporteNecessario / parsedRendaD * 100.0)
                        if (pctDoOrcamento > 35.0) {
                            InfoAlertBox(
                                text = "⚠️ Esforço de Poupança Elevado: O aporte sugerido de ${formatCurrency(res.aporteNecessario)} consome ${String.format("%.1f%%", pctDoOrcamento)}% da sua renda bruta informada. Recomendamos estender o prazo de capitalização ou buscar um imóvel de menor valor.",
                                type = AlertType.WARNING
                            )
                        } else {
                            InfoAlertBox(
                                text = "💡 Viabilidade de Poupança Excelente: O aporte mensal indicado consome saudáveis ${String.format("%.1f%%", pctDoOrcamento)}% do seu orçamento mensal.",
                                type = AlertType.SUCCESS
                            )
                        }
                    }

                    val entradaMeta = res.entradaMeta
                    val guardadoEFgts = res.guardadoEFgts
                    if (entradaMeta <= guardadoEFgts) {
                        InfoAlertBox(
                            text = "🎉 Meta Atingida! Suas reservas financeiras de partida e o saldo do FGTS já totalizam o montante necessário para cobrir os percentuais mínimos de entrada exigidos pelo plano.",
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

                    // Recommended savings plan table
                    Text(
                        text = "Evolução Recomendada do Plano de Poupança",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    IntegradoTable(res.evolutionTable)
                }
            }
        }
    }

    // Save simulation dialogue
    if (saveDialogOpened) {
        AlertDialog(
            onDismissRequest = { saveDialogOpened = false },
            title = { Text("Salvar Plano Integrado", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Digite um nome ou descrição para identificar este plano:", fontSize = 14.sp)
                    OutlinedTextField(
                        value = saveTitle,
                        onValueChange = { saveTitle = it },
                        placeholder = { Text("Ex: Planejamento Apartamento Praia") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentSimulation(saveTitle, "INTEGRATED")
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
fun IntegradoTable(rows: List<IntegradoRow>) {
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
                TableHeaderCell("Mês", Modifier.weight(0.7f))
                TableHeaderCell("Aporte", Modifier.weight(1.0f))
                TableHeaderCell("Total Investido", Modifier.weight(1.2f))
                TableHeaderCell("Rendimentos", Modifier.weight(1.1f))
                TableHeaderCell("Acumulado", Modifier.weight(1.2f))
            }

            // Rows
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                ) {
                    TableCell("Mês ${row.mes}", Modifier.weight(0.7f), fontWeight = FontWeight.Bold)
                    TableCell(formatCurrency(row.aporteIndicado), Modifier.weight(1.0f))
                    TableCell(formatCurrency(row.totalInvestido), Modifier.weight(1.2f))
                    TableCell(formatCurrency(row.rendimentos), Modifier.weight(1.1f), color = Color(0xFF059669))
                    TableCell(formatCurrency(row.montanteAcumulado), Modifier.weight(1.2f), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }
}
