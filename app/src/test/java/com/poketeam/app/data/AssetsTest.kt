package com.poketeam.app.data

import com.poketeam.app.domain.Pokemon
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Confere os dados empacotados em app/src/main/assets. O Gradle roda os testes com o diretório
 * do módulo (app/) como diretório de trabalho, daí o caminho relativo.
 * Forma sem sprite próprio é permitida: a tela cai no sprite da espécie base (Pokemon.spriteBase).
 */
class AssetsTest {
    private val raiz = File("src/main/assets")
    private val json = Json { ignoreUnknownKeys = true }

    private fun falha(msg: String): Nothing = throw AssertionError(msg)

    /** Arquivo obrigatório: ausente é falha anunciada, nunca teste vazio que passa. */
    private fun ler(caminho: String): String =
        File(raiz, caminho).takeIf { it.isFile }?.readText() ?: falha("Asset não encontrado: ${File(raiz, caminho).absolutePath}")

    private val pokemons: List<Pokemon> by lazy {
        json.decodeFromString<List<Pokemon>>(ler("pokemon.json")).ifEmpty { falha("pokemon.json está vazio") }
    }
    private val ids: Set<Int> by lazy { pokemons.map { it.id }.toSet() }

    private fun semDesconhecidos(origem: String, lidos: Collection<Int>) {
        assertTrue("$origem não tem nenhum id", lidos.isNotEmpty())
        val desconhecidos = lidos.filterNot { it in ids }.distinct().sorted()
        assertTrue("$origem cita ids que não existem no pokemon.json: $desconhecidos", desconhecidos.isEmpty())
    }

    @Test fun idsDoPokemonJsonSaoUnicos() {
        val repetidos = pokemons.groupBy { it.id }.filterValues { it.size > 1 }.keys.sorted()
        assertTrue("ids repetidos no pokemon.json: $repetidos", repetidos.isEmpty())
    }

    @Test fun todaEspecieTemSpriteBase() {
        val semBase = pokemons.filterNot { File(raiz, it.spriteBase.removePrefix("file:///android_asset/")).isFile }
            .map { "${it.nomeCompleto} (id ${it.id}, dex ${it.dex})" }
        assertTrue("sem sprites/{dex}.png, o fallback não tem o que mostrar: $semBase", semBase.isEmpty())
    }

    @Test fun elencosSoCitamIdsConhecidos() {
        val pasta = File(raiz, "elencos")
        val arquivos = pasta.listFiles { f -> f.name.endsWith(".json") }.orEmpty().sortedBy { it.name }
        assertTrue("nenhum elencos/*.json em ${pasta.absolutePath}", arquivos.isNotEmpty())
        arquivos.forEach { f ->
            semDesconhecidos("elencos/${f.name}", json.decodeFromString<Elenco>(f.readText()).permitidos)
        }
    }

    @Test fun buildsSoCitamIdsConhecidos() {
        val builds = Json.parseToJsonElement(ler("builds.json")).jsonObject
        for (chave in listOf("builds", "forca")) {
            val mapa = builds[chave]?.jsonObject ?: falha("builds.json sem a chave \"$chave\"")
            semDesconhecidos("builds.json/$chave", mapa.keys.map { it.toIntOrNull() ?: falha("chave não numérica em builds.json/$chave: $it") })
        }
    }

    @Test fun animadosSoCitamIdsConhecidos() {
        semDesconhecidos("animados.json", Json.parseToJsonElement(ler("animados.json")).jsonArray.map { it.jsonPrimitive.int })
    }
}
