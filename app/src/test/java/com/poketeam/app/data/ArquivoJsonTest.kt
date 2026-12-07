package com.poketeam.app.data

import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ArquivoJsonTest {
    @get:Rule val pasta = TemporaryFolder()

    @Serializable
    data class Caixa(val itens: List<Int> = emptyList())

    private val arquivo get() = File(pasta.root, "times.json")
    private fun abrir(guardarIlegivel: Boolean = true) = ArquivoJson(arquivo, Caixa.serializer(), guardarIlegivel) { Caixa() }
    private fun ArquivoJson<Caixa>.lido() = runBlocking { valor.filterNotNull().first() }
    private fun copiasIlegiveis() = pasta.root.listFiles().orEmpty().filter { it.name.startsWith("times.json.ilegivel-") }

    /** A gravação roda em segundo plano: espera o arquivo chegar ao conteúdo esperado. */
    private fun esperarGravar(esperado: String) {
        val limite = System.currentTimeMillis() + 3_000
        while (System.currentTimeMillis() < limite) {
            if (arquivo.exists() && arquivo.readText() == esperado) return
            Thread.sleep(10)
        }
        fail("Esperava $esperado; arquivo: ${arquivo.takeIf { it.exists() }?.readText()}")
    }

    @Test fun semArquivoComecaDoPadrao() {
        assertEquals(Caixa(), abrir().lido())
        assertTrue(copiasIlegiveis().isEmpty())
    }

    @Test fun leArquivoValido() {
        arquivo.writeText("""{"itens":[1,2,3]}""")
        assertEquals(Caixa(listOf(1, 2, 3)), abrir().lido())
        assertTrue(copiasIlegiveis().isEmpty())
    }

    @Test fun gravaSemDeixarTemporario() = runBlocking {
        abrir().alterar { it.copy(itens = listOf(7)) to Unit }
        esperarGravar("""{"itens":[7]}""")
        assertEquals(Caixa(listOf(7)), abrir().lido())
        assertFalse(File(pasta.root, "times.json.tmp").exists())
    }

    @Test fun arquivoTruncadoEGuardadoAntesDeSobrescrever() = runBlocking {
        val original = """{"itens":[1,2,"""
        arquivo.writeText(original)
        val a = abrir()
        assertEquals(Caixa(), a.lido())

        a.alterar { it.copy(itens = listOf(9)) to Unit }
        esperarGravar("""{"itens":[9]}""")

        assertEquals(original, copiasIlegiveis().single().readText())
    }

    @Test fun formatoDeOutraVersaoTambemEGuardado() {
        val original = """{"itens":"1,2,3"}"""
        arquivo.writeText(original)
        assertEquals(Caixa(), abrir().lido())
        assertEquals(original, copiasIlegiveis().single().readText())
    }

    @Test fun arquivoVazioNaoGeraCopia() {
        arquivo.writeText("")
        assertEquals(Caixa(), abrir().lido())
        assertTrue(copiasIlegiveis().isEmpty())
    }

    @Test fun semGuardarIlegivelSoDescarta() {
        arquivo.writeText("""{"itens":[1,""")
        assertEquals(Caixa(), abrir(guardarIlegivel = false).lido())
        assertTrue(copiasIlegiveis().isEmpty())
    }
}
