package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_simulations")
data class SavedSimulation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "MCMV", "INTEREST", "INTEGRATED"
    val title: String,
    val timestamp: Long = System.currentTimeMillis(),
    
    // Generic Inputs
    val inputRenda: Double = 0.0,
    val inputImovel: Double = 0.0,
    val inputFgts: Double = 0.0,
    val inputPrazo: Int = 0,
    val inputSistema: String = "",
    val inputMunicipioPequeno: Boolean = false,
    val inputInicial: Double = 0.0,
    val inputAporte: Double = 0.0,
    val inputTaxa: Double = 0.0,
    val inputPeriodoTipo: String = "", // "meses", "anos"
    val inputPctEntrada: Double = 0.0,
    val inputGuardado: Double = 0.0,
    val inputPrazoFin: Int = 0,
    
    // Generic Outputs
    val outputParcelaInicial: Double = 0.0,
    val outputFinanciamento: Double = 0.0,
    val outputSubsidio: Double = 0.0,
    val outputEntradaMin: Double = 0.0,
    val outputJurosTotais: Double = 0.0,
    val outputTotalPago: Double = 0.0,
    val outputMontanteFinal: Double = 0.0,
    val outputTotalAportado: Double = 0.0,
    val outputAporteIndicado: Double = 0.0,
    val outputFuturaPrestacao: Double = 0.0,
    val outputComprometimento: Double = 0.0
)
