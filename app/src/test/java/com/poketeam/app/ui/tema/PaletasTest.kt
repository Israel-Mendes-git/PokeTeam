package com.poketeam.app.ui.tema

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class PaletasTest {
    private fun contraste(a: Color, b: Color): Double {
        val (claro, escuro) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (claro + 0.05) / (escuro + 0.05)
    }

    /** Texto aparece tanto no fundo da tela quanto dentro das caixas: precisa ler bem nos dois. */
    @Test fun textoLegivelNoFundoENasCaixas() {
        val falhas = Paletas.todas.flatMap { p ->
            listOf(
                "texto/fundo" to contraste(p.texto, p.fundo),
                "texto/painel" to contraste(p.texto, p.painel),
                "texto/vaga" to contraste(p.texto, p.vaga),
                "botão" to contraste(p.textoAcento, p.acento),
                "detalhe/fundo" to contraste(p.sub, p.fundo),
                "detalhe/painel" to contraste(p.sub, p.painel),
                "detalhe/vaga" to contraste(p.sub, p.vaga),
            ).filter { (tipo, c) -> c < (if (tipo.startsWith("detalhe")) 3.0 else 4.5) }
                .map { (tipo, c) -> "${p.nome} $tipo %.1f".format(c) }
        }
        assertTrue("Contraste baixo: $falhas", falhas.isEmpty())
    }

    /**
     * Cores de realce onde o app as desenha: títulos (TituloPixel é titleLarge 28,6sp em negrito), ícones
     * (★ ▸ + ⚠ ✓), bordas de estado e rótulos curtos. Pedem 3:1, a mesma régua do detalhe.
     */
    @Test fun realceVisivelNoFundoENasCaixas() {
        val falhas = Paletas.todas.flatMap { p ->
            val chipProibido = p.alerta.copy(alpha = 0.25f).compositeOver(p.painel)
            val pares = listOf("fundo" to p.fundo, "painel" to p.painel, "vaga" to p.vaga).flatMap { (onde, cor) ->
                listOf("destaque/$onde" to contraste(p.destaque, cor), "acentoTraco/$onde" to contraste(p.acentoTraco, cor))
            } + listOf(
                "alerta/fundo" to contraste(p.alerta, p.fundo),
                "alerta/painel" to contraste(p.alerta, p.painel),
                "alerta/chip proibido" to contraste(p.alerta, chipProibido),
                "bom/fundo" to contraste(p.bom, p.fundo),
                "bom/painel" to contraste(p.bom, p.painel),
            ) + listOfNotNull(
                // Onde acentoTraco difere do acento, o polegar do Switch (acento) fica sobre o trilho (acentoTraco).
                ("polegar do Switch" to contraste(p.acento, p.acentoTraco)).takeIf { p.acentoTraco != p.acento },
            )
            pares.filter { (_, c) -> c < 3.0 }.map { (tipo, c) -> "${p.nome} $tipo %.2f".format(c) }
        }
        assertTrue("Contraste baixo: $falhas", falhas.isEmpty())
    }

    @Test fun idsUnicos() = assertTrue(Paletas.todas.map { it.id }.toSet().size == Paletas.todas.size)
}
