package com.poketeam.app.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class Pokemon(
    val id: Int,
    val dex: Int,
    val nome: String,
    val forma: String? = null,
    @SerialName("tipos") val chavesTipos: List<String>,
    val stats: List<Int>,
    val geracao: Int,
    val lendario: Boolean,
    val mitico: Boolean,
    val bebe: Boolean,
    val final: Boolean,
    /** Forma de batalha (Mega): fica fora das listas; aparece na ficha e no time quando ativada. */
    val mega: Boolean = false,
) {
    @Transient
    val tipos: List<Tipo> = chavesTipos.map(Tipo::daChave)

    val nomeCompleto: String get() = if (forma == null) nome else "$nome ($forma)"
    val total: Int get() = stats.sum()

    /** Nome no jeito do Showdown: "Ninetales-Alola", "Indeedee-F". */
    val nomeShowdown: String get() {
        val padrao = when (forma) {
            null -> nome
            "Fêmea" -> "$nome-F"
            "Macho" -> nome
            else -> nome + "-" + normalizar(forma).split(' ').filter(String::isNotEmpty)
                .joinToString("-") { it.replaceFirstChar(Char::uppercase) }
        }
        // O Showdown grava acento como caractere combinante (NFD): o "é" de Flabébé lá é "e" + U+0301.
        return java.text.Normalizer.normalize(EXCECOES_SHOWDOWN[padrao] ?: padrao, java.text.Normalizer.Form.NFD)
    }
    /** Sprite empacotado no APK (tools/baixar_sprites.sh). */
    val sprite: String get() = "file:///android_asset/sprites/$id.png"

    /** Texto normalizado para busca: sem acento, minúsculo, com número da dex. */
    @Transient
    val textoBusca: String = normalizar("$nome ${forma.orEmpty()} $dex")

    companion object {
        val NOMES_STATS = listOf("PS", "Ataque", "Defesa", "At. Esp.", "Def. Esp.", "Velocidade")

        /** Onde a regra de [nomeShowdown] não bate com o nome do Showdown (conferido no pokedex.json dele). */
        private val EXCECOES_SHOWDOWN = mapOf(
            "Nidoran♀" to "Nidoran-F",
            "Nidoran♂" to "Nidoran-M",
            "Oricorio-Pau" to "Oricorio-Pa'u",
            "Meowstic-Male-Mega" to "Meowstic-M-Mega",
            "Zygarde-10-Power-Construct" to "Zygarde-10%",
            // No Showdown a forma-base do Minior é o Núcleo Vermelho; o Meteoro (a base daqui) é só de
            // batalha, então os dois saem "Minior".
            "Minior-Red" to "Minior",
            "Necrozma-Dusk" to "Necrozma-Dusk-Mane",
            "Necrozma-Dawn" to "Necrozma-Dawn-Wings",
            "Ogerpon-Wellspring-Mask" to "Ogerpon-Wellspring",
            "Ogerpon-Hearthflame-Mask" to "Ogerpon-Hearthflame",
            "Ogerpon-Cornerstone-Mask" to "Ogerpon-Cornerstone",
        )
    }
}

fun normalizar(s: String): String =
    java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .replace(Regex("[^a-z0-9 ]"), "")
