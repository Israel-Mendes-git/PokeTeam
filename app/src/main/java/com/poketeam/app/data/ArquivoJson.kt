package com.poketeam.app.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Um valor guardado num arquivo JSON, mantido inteiro na memória.
 * Cada mudança atualiza [valor] na hora e regrava o arquivo em segundo plano
 * (sempre o estado mais recente, via arquivo temporário + rename).
 */
class ArquivoJson<T : Any>(
    private val arquivo: File,
    private val serializer: KSerializer<T>,
    /** false: arquivo ilegível é só descartado (ex.: conta.json, refeito entrando de novo). */
    private val guardarIlegivel: Boolean = true,
    private val padrao: () -> T,
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val mutex = Mutex()
    private val mutexArquivo = Mutex()
    val escopo = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _valor = MutableStateFlow<T?>(null)
    /** null enquanto carrega. */
    val valor: StateFlow<T?> = _valor

    init {
        escopo.launch { _valor.value = carregar() }
    }

    /**
     * Arquivo que existe mas não dá para ler (truncado, ou formato de outra versão do app) é guardado
     * ao lado, como "times.json.ilegivel-<hora>", antes de voltar ao padrão: a próxima gravação
     * não apaga os dados de vez.
     */
    private fun carregar(): T {
        if (!arquivo.exists() || arquivo.length() == 0L) return padrao()
        return runCatching { json.decodeFromString(serializer, arquivo.readText()) }.getOrElse {
            if (!guardarIlegivel) return padrao()
            val copia = File(arquivo.parentFile, "${arquivo.name}.ilegivel-${System.currentTimeMillis()}")
            if (!arquivo.renameTo(copia)) runCatching { arquivo.copyTo(copia) }
            padrao()
        }
    }

    suspend fun <R> alterar(bloco: (T) -> Pair<T, R>): R = mutex.withLock {
        while (_valor.value == null) delay(10)
        val (novo, resultado) = bloco(_valor.value!!)
        _valor.value = novo
        escopo.launch { gravar() }
        resultado
    }

    private suspend fun gravar() = mutexArquivo.withLock {
        val atual = _valor.value ?: return@withLock
        val tmp = File(arquivo.parentFile, arquivo.name + ".tmp")
        FileOutputStream(tmp).use { saida ->
            saida.write(json.encodeToString(serializer, atual).toByteArray())
            saida.fd.sync() // bytes no disco antes da troca: sem arquivo vazio se o celular desligar
        }
        // Troca atômica: fica o arquivo antigo inteiro ou o novo inteiro, nunca nenhum dos dois.
        Files.move(tmp.toPath(), arquivo.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }
}
