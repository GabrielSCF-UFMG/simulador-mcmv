package com.example.data

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object SimulationCalculator {

    val FAIXAS = listOf(
        McmvFaixa(
            num = 1, label = "Faixa 1", cssClass = "faixa-1", emoji = "🟢",
            rendaMin = 0.0, rendaMax = 3200.0,
            imovelMax = 275000.0, imovelMaxMuni = 210000.0,
            juros = 0.0425, subsidioMaxValor = 55000.0,
            entradaPct = 0.05, prazoMax = 360,
            descJuros = "A partir de 4% a.a. (Especial FGTS)", descSubsidio = "Até R$ 55.000"
        ),
        McmvFaixa(
            num = 2, label = "Faixa 2", cssClass = "faixa-2", emoji = "🔵",
            rendaMin = 3200.01, rendaMax = 5000.0,
            imovelMax = 275000.0, imovelMaxMuni = 210000.0,
            juros = 0.0525, subsidioMaxValor = 35000.0,
            entradaPct = 0.10, prazoMax = 360,
            descJuros = "Juros reduzidos (Aprox. 4,75% a 6,5% a.a.)", descSubsidio = "Até R$ 35.000"
        ),
        McmvFaixa(
            num = 3, label = "Faixa 3", cssClass = "faixa-3", emoji = "🟠",
            rendaMin = 5000.01, rendaMax = 9600.0,
            imovelMax = 400000.0, imovelMaxMuni = 400000.0,
            juros = 0.0766, subsidioMaxValor = 0.0,
            entradaPct = 0.20, prazoMax = 360,
            descJuros = "7,66% a 8,16% a.a. (Taxa de juros do FGTS)", descSubsidio = "Sem subsídio"
        ),
        McmvFaixa(
            num = 4, label = "Faixa 4", cssClass = "faixa-4", emoji = "🩷",
            rendaMin = 9600.01, rendaMax = 13000.0,
            imovelMax = 600000.0, imovelMaxMuni = 600000.0,
            juros = 0.10, subsidioMaxValor = 0.0,
            entradaPct = 0.20, prazoMax = 420,
            descJuros = "Taxa atrativa de mercado (Até 10% a.a.)", descSubsidio = "Sem subsídio"
        )
    )

    fun getFaixa(renda: Double): McmvFaixa? {
        return FAIXAS.find { renda in it.rendaMin..it.rendaMax }
    }

    fun calcularSubsidioEstimado(faixaNum: Int, renda: Double): Double {
        return when (faixaNum) {
            1 -> {
                var base = 55000.0
                if (renda > 1500.0) {
                    base -= (renda - 1500.0) * 11.5
                }
                base.coerceIn(5000.0, 55000.0)
            }
            2 -> {
                var base = 35000.0
                if (renda > 3200.0) {
                    base -= (renda - 3200.0) * 13.5
                }
                base.coerceIn(0.0, 35000.0)
            }
            else -> 0.0
        }
    }

    fun calcularMCMV(
        renda: Double,
        imovel: Double,
        fgts: Double,
        prazo: Int,
        sistema: String,
        muni: String
    ): McmvResult {
        val faixa = getFaixa(renda)
        val taxaAnual = faixa?.juros ?: 0.115
        val taxaMensal = (1.0 + taxaAnual).pow(1.0 / 12.0) - 1.0
        val entradaMinPct = faixa?.entradaPct ?: 0.20
        val entradaMin = imovel * entradaMinPct

        val subsidioEstimado = if (faixa != null) calcularSubsidioEstimado(faixa.num, renda) else 0.0
        val entradaEmDinheiro = max(0.0, entradaMin - fgts - subsidioEstimado)
        val saldoFinanciado = max(0.0, imovel - fgts - subsidioEstimado - entradaEmDinheiro)

        var parcelaInicial = 0.0
        var totalPago = 0.0
        val rows = mutableListOf<AmortizationRow>()

        if (sistema == "price") {
            if (taxaMensal > 0.0) {
                parcelaInicial = saldoFinanciado * (taxaMensal * (1.0 + taxaMensal).pow(prazo)) / ((1.0 + taxaMensal).pow(prazo) - 1.0)
            } else {
                parcelaInicial = saldoFinanciado / prazo
            }
            totalPago = parcelaInicial * prazo

            var tempSaldo = saldoFinanciado
            for (m in 1..prazo) {
                val jurosM = tempSaldo * taxaMensal
                val amortM = parcelaInicial - jurosM
                tempSaldo = max(0.0, tempSaldo - amortM)
                rows.add(AmortizationRow(m, parcelaInicial, amortM, jurosM, tempSaldo))
            }
        } else { // SAC
            val amortConstante = saldoFinanciado / prazo
            parcelaInicial = amortConstante + (saldoFinanciado * taxaMensal)

            var tempSaldo = saldoFinanciado
            for (m in 1..prazo) {
                val jurosM = tempSaldo * taxaMensal
                val prestacao = amortConstante + jurosM
                tempSaldo = max(0.0, tempSaldo - amortConstante)
                totalPago += prestacao
                rows.add(AmortizationRow(m, prestacao, amortConstante, jurosM, tempSaldo))
            }
        }

        val jurosTotais = totalPago - saldoFinanciado
        val comprometimento = if (renda > 0.0) (parcelaInicial / renda) * 100.0 else 0.0

        return McmvResult(
            faixa = faixa,
            parcelaInicial = parcelaInicial,
            saldoFinanciado = saldoFinanciado,
            subsidioEstimado = subsidioEstimado,
            entradaMin = entradaMin,
            jurosTotais = jurosTotais,
            totalPago = totalPago,
            comprometimento = comprometimento,
            amortizationTable = rows
        )
    }

    fun calcularJuros(
        inicial: Double,
        aporte: Double,
        taxaRaw: Double,
        periodoTaxa: String,
        n: Int,
        nTipo: String
    ): JurosResult {
        val taxaMensal = if (periodoTaxa == "anual") {
            (1.0 + taxaRaw / 100.0).pow(1.0 / 12.0) - 1.0
        } else {
            taxaRaw / 100.0
        }
        val meses = if (nTipo == "anos") n * 12 else n

        var saldo = inicial
        var totalAportado = inicial
        val evolution = mutableListOf<JurosRow>()

        for (m in 1..meses) {
            val rendimento = saldo * taxaMensal
            saldo = saldo + rendimento + aporte
            totalAportado += aporte

            if (m % 12 == 0 || m == meses) {
                val label = if (m % 12 == 0) "${m / 12}º ano" else "Mês $m"
                evolution.add(
                    JurosRow(
                        periodo = label,
                        aportado = totalAportado,
                        juros = saldo - totalAportado,
                        total = saldo
                    )
                )
            }
        }

        val jurosAcumulados = saldo - totalAportado

        return JurosResult(
            montanteFinal = saldo,
            totalAportado = totalAportado,
            jurosAcumulados = jurosAcumulados,
            taxaMensalEfetiva = taxaMensal * 100.0,
            evolutionTable = evolution
        )
    }

    fun calcularIntegrado(
        imovel: Double,
        pctEnt: Double,
        fgts: Double,
        guardado: Double,
        prazoN: Int,
        prazoTipo: String,
        taxaM: Double,
        renda: Double,
        prazoFin: Int,
        muni: String
    ): IntegradoResult {
        val meses = if (prazoTipo == "anos") prazoN * 12 else prazoN
        val taxaMensal = taxaM / 100.0

        val entradaMeta = imovel * (pctEnt / 100.0)
        val faltaDiferenca = max(0.0, entradaMeta - fgts - guardado)

        var aporteNecessario = 0.0
        if (faltaDiferenca > 0.0) {
            if (taxaMensal > 0.0) {
                val capitalFuturoInicial = guardado * (1.0 + taxaMensal).pow(meses)
                val metaParaAportes = max(0.0, entradaMeta - fgts - capitalFuturoInicial)
                aporteNecessario = metaParaAportes / (((1.0 + taxaMensal).pow(meses) - 1.0) / taxaMensal)
            } else {
                aporteNecessario = faltaDiferenca / meses
            }
        }

        val faixa = getFaixa(renda)
        val taxaAnualFin = faixa?.juros ?: 0.115
        val taxaFinMensal = (1.0 + taxaAnualFin).pow(1.0 / 12.0) - 1.0

        val subsidioEstimado = if (faixa != null) calcularSubsidioEstimado(faixa.num, renda) else 0.0
        val saldoFinanciado = max(0.0, imovel - entradaMeta - subsidioEstimado)

        var prestacaoPrice = 0.0
        if (saldoFinanciado > 0.0) {
            if (taxaFinMensal > 0.0) {
                prestacaoPrice = saldoFinanciado * (taxaFinMensal * (1.0 + taxaFinMensal).pow(prazoFin)) / ((1.0 + taxaFinMensal).pow(prazoFin) - 1.0)
            } else {
                prestacaoPrice = saldoFinanciado / prazoFin
            }
        }

        val evolution = mutableListOf<IntegradoRow>()
        var saldoSimulacao = guardado
        var totalInvestidoProprio = guardado

        for (m in 1..meses) {
            val rendimentoMensal = saldoSimulacao * taxaMensal
            saldoSimulacao = saldoSimulacao + rendimentoMensal + aporteNecessario
            totalInvestidoProprio += aporteNecessario

            if (m == 1 || m % 3 == 0 || m == meses) {
                evolution.add(
                    IntegradoRow(
                        mes = m,
                        aporteIndicado = aporteNecessario,
                        totalInvestido = totalInvestidoProprio,
                        rendimentos = saldoSimulacao - totalInvestidoProprio,
                        montanteAcumulado = saldoSimulacao
                    )
                )
            }
        }

        val comprometimentoFuturo = if (renda > 0.0) (prestacaoPrice / renda) * 100.0 else 0.0

        return IntegradoResult(
            faixa = faixa,
            aporteNecessario = aporteNecessario,
            entradaMeta = entradaMeta,
            guardadoEFgts = guardado + fgts,
            subsidioEstimado = subsidioEstimado,
            saldoFinanciado = saldoFinanciado,
            prestacaoPrice = prestacaoPrice,
            comprometimentoFuturo = comprometimentoFuturo,
            evolutionTable = evolution
        )
    }
}
