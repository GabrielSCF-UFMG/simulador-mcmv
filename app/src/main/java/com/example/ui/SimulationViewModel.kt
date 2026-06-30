package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SimulationViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.simulationDao()
    private val repository = SimulationRepository(dao)

    val savedSimulations: StateFlow<List<SavedSimulation>> = repository.allSimulations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- MCMV INPUT STATE ---
    var mcmvRenda = MutableStateFlow("")
    var mcmvImovel = MutableStateFlow("")
    var mcmvFgts = MutableStateFlow("0")
    var mcmvPrazo = MutableStateFlow(360) // in months
    var mcmvSistema = MutableStateFlow("sac") // "sac" or "price"
    var mcmvMunicipioPequeno = MutableStateFlow(false)

    private val _mcmvResult = MutableStateFlow<McmvResult?>(null)
    val mcmvResult: StateFlow<McmvResult?> = _mcmvResult.asStateFlow()

    fun calculateMCMV() {
        val renda = mcmvRenda.value.toDoubleOrNull() ?: 0.0
        val imovel = mcmvImovel.value.toDoubleOrNull() ?: 0.0
        val fgts = mcmvFgts.value.toDoubleOrNull() ?: 0.0
        val prazo = mcmvPrazo.value
        val sistema = mcmvSistema.value
        val muni = if (mcmvMunicipioPequeno.value) "sim" else "nao"

        if (renda > 0.0 && imovel > 0.0) {
            _mcmvResult.value = SimulationCalculator.calcularMCMV(renda, imovel, fgts, prazo, sistema, muni)
        }
    }

    fun clearMCMV() {
        mcmvRenda.value = ""
        mcmvImovel.value = ""
        mcmvFgts.value = "0"
        mcmvPrazo.value = 360
        mcmvSistema.value = "sac"
        mcmvMunicipioPequeno.value = false
        _mcmvResult.value = null
    }

    // --- INTEREST INPUT STATE ---
    var jurosInicial = MutableStateFlow("")
    var jurosAporte = MutableStateFlow("0")
    var jurosTaxa = MutableStateFlow("")
    var jurosTaxaPeriodo = MutableStateFlow("anual") // "anual" or "mensal"
    var jurosPeriodo = MutableStateFlow("")
    var jurosPeriodoTipo = MutableStateFlow("meses") // "meses" or "anos"

    private val _jurosResult = MutableStateFlow<JurosResult?>(null)
    val jurosResult: StateFlow<JurosResult?> = _jurosResult.asStateFlow()

    fun calculateJuros() {
        val inicial = jurosInicial.value.toDoubleOrNull() ?: 0.0
        val aporte = jurosAporte.value.toDoubleOrNull() ?: 0.0
        val taxa = jurosTaxa.value.toDoubleOrNull() ?: 0.0
        val taxaPeriodo = jurosTaxaPeriodo.value
        val periodo = jurosPeriodo.value.toIntOrNull() ?: 1
        val periodoTipo = jurosPeriodoTipo.value

        if (taxa > 0.0 && (inicial > 0.0 || aporte > 0.0)) {
            _jurosResult.value = SimulationCalculator.calcularJuros(inicial, aporte, taxa, taxaPeriodo, periodo, periodoTipo)
        }
    }

    fun clearJuros() {
        jurosInicial.value = ""
        jurosAporte.value = "0"
        jurosTaxa.value = ""
        jurosTaxaPeriodo.value = "anual"
        jurosPeriodo.value = ""
        jurosPeriodoTipo.value = "meses"
        _jurosResult.value = null
    }

    // --- INTEGRATED INPUT STATE ---
    var intImovel = MutableStateFlow("")
    var intPctEntrada = MutableStateFlow("20")
    var intFgts = MutableStateFlow("0")
    var intGuardado = MutableStateFlow("0")
    var intPrazo = MutableStateFlow("")
    var intPrazoTipo = MutableStateFlow("meses") // "meses" or "anos"
    var intTaxa = MutableStateFlow("0.8")
    var intRenda = MutableStateFlow("")
    var intPrazoFin = MutableStateFlow(360)
    var intMunicipioPequeno = MutableStateFlow(false)

    private val _integradoResult = MutableStateFlow<IntegradoResult?>(null)
    val integradoResult: StateFlow<IntegradoResult?> = _integradoResult.asStateFlow()

    fun calculateIntegrado() {
        val imovel = intImovel.value.toDoubleOrNull() ?: 0.0
        val pctEnt = intPctEntrada.value.toDoubleOrNull() ?: 20.0
        val fgts = intFgts.value.toDoubleOrNull() ?: 0.0
        val guardado = intGuardado.value.toDoubleOrNull() ?: 0.0
        val prazo = intPrazo.value.toIntOrNull() ?: 1
        val prazoTipo = intPrazoTipo.value
        val taxa = intTaxa.value.toDoubleOrNull() ?: 0.8
        val renda = intRenda.value.toDoubleOrNull() ?: 0.0
        val prazoFin = intPrazoFin.value
        val muni = if (intMunicipioPequeno.value) "sim" else "nao"

        if (imovel > 0.0 && prazo > 0) {
            _integradoResult.value = SimulationCalculator.calcularIntegrado(
                imovel = imovel,
                pctEnt = pctEnt,
                fgts = fgts,
                guardado = guardado,
                prazoN = prazo,
                prazoTipo = prazoTipo,
                taxaM = taxa,
                renda = renda,
                prazoFin = prazoFin,
                muni = muni
            )
        }
    }

    fun clearIntegrado() {
        intImovel.value = ""
        intPctEntrada.value = "20"
        intFgts.value = "0"
        intGuardado.value = "0"
        intPrazo.value = ""
        intPrazoTipo.value = "meses"
        intTaxa.value = "0.8"
        intRenda.value = ""
        intPrazoFin.value = 360
        intMunicipioPequeno.value = false
        _integradoResult.value = null
    }

    // --- SAVE / HISTORY OPERATIONS ---
    fun saveCurrentSimulation(title: String, type: String) {
        viewModelScope.launch {
            val sim = when (type) {
                "MCMV" -> {
                    val res = _mcmvResult.value ?: return@launch
                    SavedSimulation(
                        type = "MCMV",
                        title = title.ifBlank { "MCMV: Imóvel R$ " + String.format("%,.0f", mcmvImovel.value.toDoubleOrNull() ?: 0.0) },
                        inputRenda = mcmvRenda.value.toDoubleOrNull() ?: 0.0,
                        inputImovel = mcmvImovel.value.toDoubleOrNull() ?: 0.0,
                        inputFgts = mcmvFgts.value.toDoubleOrNull() ?: 0.0,
                        inputPrazo = mcmvPrazo.value,
                        inputSistema = mcmvSistema.value,
                        inputMunicipioPequeno = mcmvMunicipioPequeno.value,
                        outputParcelaInicial = res.parcelaInicial,
                        outputFinanciamento = res.saldoFinanciado,
                        outputSubsidio = res.subsidioEstimado,
                        outputEntradaMin = res.entradaMin,
                        outputJurosTotais = res.jurosTotais,
                        outputTotalPago = res.totalPago,
                        outputComprometimento = res.comprometimento
                    )
                }
                "INTEREST" -> {
                    val res = _jurosResult.value ?: return@launch
                    SavedSimulation(
                        type = "INTEREST",
                        title = title.ifBlank { "Juros: Montante R$ " + String.format("%,.0f", res.montanteFinal) },
                        inputInicial = jurosInicial.value.toDoubleOrNull() ?: 0.0,
                        inputAporte = jurosAporte.value.toDoubleOrNull() ?: 0.0,
                        inputTaxa = jurosTaxa.value.toDoubleOrNull() ?: 0.0,
                        inputPeriodoTipo = jurosPeriodoTipo.value,
                        inputPrazo = jurosPeriodo.value.toIntOrNull() ?: 0,
                        outputMontanteFinal = res.montanteFinal,
                        outputTotalAportado = res.totalAportado,
                        outputJurosTotais = res.jurosAcumulados
                    )
                }
                "INTEGRATED" -> {
                    val res = _integradoResult.value ?: return@launch
                    SavedSimulation(
                        type = "INTEGRATED",
                        title = title.ifBlank { "Plano Integrado: Imóvel R$ " + String.format("%,.0f", intImovel.value.toDoubleOrNull() ?: 0.0) },
                        inputImovel = intImovel.value.toDoubleOrNull() ?: 0.0,
                        inputPctEntrada = intPctEntrada.value.toDoubleOrNull() ?: 20.0,
                        inputFgts = intFgts.value.toDoubleOrNull() ?: 0.0,
                        inputGuardado = intGuardado.value.toDoubleOrNull() ?: 0.0,
                        inputPrazo = intPrazo.value.toIntOrNull() ?: 0,
                        inputPeriodoTipo = intPrazoTipo.value,
                        inputTaxa = intTaxa.value.toDoubleOrNull() ?: 0.8,
                        inputRenda = intRenda.value.toDoubleOrNull() ?: 0.0,
                        inputPrazoFin = intPrazoFin.value,
                        inputMunicipioPequeno = intMunicipioPequeno.value,
                        outputAporteIndicado = res.aporteNecessario,
                        outputEntradaMin = res.entradaMeta,
                        outputSubsidio = res.subsidioEstimado,
                        outputFinanciamento = res.saldoFinanciado,
                        outputFuturaPrestacao = res.prestacaoPrice,
                        outputComprometimento = res.comprometimentoFuturo
                    )
                }
                else -> return@launch
            }
            repository.insert(sim)
        }
    }

    fun loadSimulation(sim: SavedSimulation) {
        when (sim.type) {
            "MCMV" -> {
                mcmvRenda.value = sim.inputRenda.toString()
                mcmvImovel.value = sim.inputImovel.toString()
                mcmvFgts.value = sim.inputFgts.toString()
                mcmvPrazo.value = sim.inputPrazo
                mcmvSistema.value = sim.inputSistema
                mcmvMunicipioPequeno.value = sim.inputMunicipioPequeno
                calculateMCMV()
            }
            "INTEREST" -> {
                jurosInicial.value = sim.inputInicial.toString()
                jurosAporte.value = sim.inputAporte.toString()
                jurosTaxa.value = sim.inputTaxa.toString()
                jurosPeriodoTipo.value = sim.inputPeriodoTipo
                jurosPeriodo.value = sim.inputPrazo.toString()
                calculateJuros()
            }
            "INTEGRATED" -> {
                intImovel.value = sim.inputImovel.toString()
                intPctEntrada.value = sim.inputPctEntrada.toString()
                intFgts.value = sim.inputFgts.toString()
                intGuardado.value = sim.inputGuardado.toString()
                intPrazo.value = sim.inputPrazo.toString()
                intPrazoTipo.value = sim.inputPeriodoTipo
                intTaxa.value = sim.inputTaxa.toString()
                intRenda.value = sim.inputRenda.toString()
                intPrazoFin.value = sim.inputPrazoFin
                intMunicipioPequeno.value = sim.inputMunicipioPequeno
                calculateIntegrado()
            }
        }
    }

    fun deleteSimulation(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun clearAllSimulations() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}
