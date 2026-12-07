package com.poketeam.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class NomeShowdownTest {
    private fun showdown(nome: String, forma: String? = null) = Pokemon(id = 1, dex = 1, nome = nome, forma = forma,
        chavesTipos = listOf("normal"), stats = List(6) { 50 }, geracao = 1, lendario = false, mitico = false,
        bebe = false, final = true).nomeShowdown

    @Test fun casosNormais() {
        assertEquals("Pikachu", showdown("Pikachu"))
        assertEquals("Ninetales-Alola", showdown("Ninetales", "Alola"))
        assertEquals("Indeedee-F", showdown("Indeedee", "Fêmea"))
        assertEquals("Indeedee", showdown("Indeedee", "Macho"))
        assertEquals("Charizard-Mega-X", showdown("Charizard", "Mega X"))
        assertEquals("Tauros-Paldea-Aqua", showdown("Tauros", "Paldea Aqua"))
        assertEquals("Lycanroc-Dusk", showdown("Lycanroc", "Dusk"))
        assertEquals("Absol-Mega-Z", showdown("Absol", "Mega Z"))
        assertEquals("Tatsugiri-Curly-Mega", showdown("Tatsugiri", "Curly Mega"))
        assertEquals("Farfetch\u2019d-Galar", showdown("Farfetch\u2019d", "Galar"))
        assertEquals("Mr. Mime", showdown("Mr. Mime"))
        assertEquals("Type: Null", showdown("Type: Null"))
    }

    // Onde a regra geral não bate com o Showdown: o acento (NFD) e cada entrada do mapa de exceções.
    @Test fun flabebeComAcentoCombinante() = assertEquals("Flabe\u0301be\u0301", showdown("Flab\u00e9b\u00e9"))
    @Test fun nidoranFemea() = assertEquals("Nidoran-F", showdown("Nidoran♀"))
    @Test fun nidoranMacho() = assertEquals("Nidoran-M", showdown("Nidoran♂"))
    @Test fun oricorioPau() = assertEquals("Oricorio-Pa'u", showdown("Oricorio", "Pau"))
    @Test fun meowsticMega() = assertEquals("Meowstic-M-Mega", showdown("Meowstic", "Male Mega"))
    @Test fun zygarde10() = assertEquals("Zygarde-10%", showdown("Zygarde", "10 Power Construct"))
    @Test fun miniorNucleoVermelho() = assertEquals("Minior", showdown("Minior", "Red"))
    @Test fun necrozmaDuskMane() = assertEquals("Necrozma-Dusk-Mane", showdown("Necrozma", "Dusk"))
    @Test fun necrozmaDawnWings() = assertEquals("Necrozma-Dawn-Wings", showdown("Necrozma", "Dawn"))
    @Test fun ogerponWellspring() = assertEquals("Ogerpon-Wellspring", showdown("Ogerpon", "Wellspring Mask"))
    @Test fun ogerponHearthflame() = assertEquals("Ogerpon-Hearthflame", showdown("Ogerpon", "Hearthflame Mask"))
    @Test fun ogerponCornerstone() = assertEquals("Ogerpon-Cornerstone", showdown("Ogerpon", "Cornerstone Mask"))
}
