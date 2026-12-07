package com.poketeam.app.domain

import com.poketeam.app.domain.Tipo.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Mega que muda de tipo: as sugestões avaliam o time com a forma Mega, como a análise do time. */
class SugestoesMegaTest {
    private fun poke(id: Int, vararg tipos: Tipo, dex: Int = id, mega: Boolean = false) = Pokemon(
        id = id, dex = dex, nome = "P$id", chavesTipos = tipos.map { it.chave }, stats = List(6) { 80 },
        geracao = 1, lendario = false, mitico = false, bebe = false, final = true, mega = mega,
    )

    // Gyarados é Água/Voador: fraco a Elétrico e Pedra, resiste a Lutador.
    // A Mega é Água/Sombrio: fraca a Elétrico, Lutador, Planta, Inseto e Fada; Pedra fica neutro.
    private val gyarados = poke(130, AGUA, VOADOR)
    private val megaGyarados = poke(10041, AGUA, SOMBRIO, dex = 130, mega = true)
    private val normal = poke(20, NORMAL) // fraco a Lutador
    private val fogo = poke(21, FOGO) // fraco a Pedra; resiste a Planta, Inseto e Fada
    private val candidatos = listOf(normal, fogo)

    @Test fun comMegaTrocaSoAEspecieDaMegaNaMesmaOrdem() {
        val time = listOf(normal, gyarados, fogo)
        assertEquals(listOf(normal, megaGyarados, fogo), time.comMega(megaGyarados))
        assertEquals(time, time.comMega(null))
    }

    @Test fun sugestaoSegueAMegaAtiva() {
        // Sem Mega: Fogo deixaria 2 fracos a Pedra; Normal não abre nada.
        val semMega = Sugestoes.para(listOf(gyarados), candidatos)
        assertEquals(normal.id, semMega.first().pokemon.id)
        assertEquals(listOf(PEDRA), semMega.single { it.pokemon == fogo }.cria)

        // Com a Mega: quem abre fraqueza é o Normal (Lutador); Fogo segura Planta, Inseto e Fada.
        val comMega = Sugestoes.para(listOf(gyarados), candidatos, mega = megaGyarados)
        assertEquals(fogo.id, comMega.first().pokemon.id)
        val criaNormal = comMega.single { it.pokemon == normal }.cria
        assertEquals(listOf(LUTADOR), criaNormal)
        // Bate com o que a análise do time mostra para o time em batalha.
        assertEquals(AnaliseTime.de(listOf(megaGyarados, normal)).problemas.map { it.tipo }, criaNormal)
    }

    @Test fun regrasDeTipoOlhamOMembroEscolhido() {
        // "Sem tipo repetido" vale para o time como escolhido (igual ao Sorteio): Voador repete o Gyarados; Sombrio não.
        val s = Sugestoes.para(
            listOf(gyarados), listOf(poke(23, SOMBRIO), poke(24, VOADOR)),
            ajustes = AjustesSugestao(semTipoRepetido = true), mega = megaGyarados,
        )
        assertEquals(listOf(23), s.map { it.pokemon.id })
    }

    @Test fun completarAvaliaComAMegaMasDevolveOMembroBase() {
        assertEquals(listOf(130, 20, 21), Sugestoes.completar(listOf(gyarados), candidatos).map { it.id })

        val completo = Sugestoes.completar(listOf(gyarados), candidatos, mega = megaGyarados)
        // Fogo entra antes; o primeiro continua sendo o Gyarados base (130), não a Mega (10041).
        assertEquals(listOf(130, 21, 20), completo.map { it.id })
        assertTrue(completo.none { it.mega })
    }

    @Test fun substitutosUsamAMegaQueFicaNoTime() {
        val time = listOf(gyarados, poke(40, PSIQUICO))

        // Troca o Psíquico: a Mega continua no time e decide quem ajuda mais.
        assertEquals(normal.id, Sugestoes.substitutos(time, 1, candidatos).paraOTime.first().pokemon.id)
        assertEquals(fogo.id, Sugestoes.substitutos(time, 1, candidatos, mega = megaGyarados).paraOTime.first().pokemon.id)

        // Troca o próprio Gyarados: a Mega sai junto, e "parecido" é com o Gyarados escolhido (Voador conta).
        val comVoador = candidatos + poke(22, VOADOR)
        val sai = Sugestoes.substitutos(time, 0, comVoador, mega = megaGyarados)
        assertEquals(Sugestoes.substitutos(time, 0, comVoador), sai)
        assertEquals(listOf(22), sai.parecidos.map { it.pokemon.id })
    }
}
