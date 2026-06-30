package com.example.data

data class McmvFaixa(
    val num: Int,
    val label: String,
    val cssClass: String,
    val emoji: String,
    val rendaMin: Double,
    val rendaMax: Double,
    val imovelMax: Double,
    val imovelMaxMuni: Double,
    val juros: Double,
    val subsidioMaxValor: Double,
    val entradaPct: Double,
    val prazoMax: Int,
    val descJuros: String,
    val descSubsidio: String
)

data class AmortizationRow(
    val mes: Int,
    val parcela: Double,
    val amortizacao: Double,
    val juros: Double,
    val saldo: Double
)

data class McmvResult(
    val faixa: McmvFaixa?,
    val parcelaInicial: Double,
    val saldoFinanciado: Double,
    val subsidioEstimado: Double,
    val entradaMin: Double,
    val jurosTotais: Double,
    val totalPago: Double,
    val comprometimento: Double,
    val amortizationTable: List<AmortizationRow>
)

data class JurosRow(
    val periodo: String,
    val aportado: Double,
    val juros: Double,
    val total: Double
)

data class JurosResult(
    val montanteFinal: Double,
    val totalAportado: Double,
    val jurosAcumulados: Double,
    val taxaMensalEfetiva: Double,
    val evolutionTable: List<JurosRow>
)

data class IntegradoRow(
    val mes: Int,
    val aporteIndicado: Double,
    val totalInvestido: Double,
    val rendimentos: Double,
    val montanteAcumulado: Double
)

data class IntegradoResult(
    val faixa: McmvFaixa?,
    val aporteNecessario: Double,
    val entradaMeta: Double,
    val guardadoEFgts: Double,
    val subsidioEstimado: Double,
    val saldoFinanciado: Double,
    val prestacaoPrice: Double,
    val comprometimentoFuturo: Double,
    val evolutionTable: List<IntegradoRow>
)
