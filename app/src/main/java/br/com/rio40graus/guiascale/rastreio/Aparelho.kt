package br.com.rio40graus.guiascale.rastreio

import android.content.Context
import android.os.Build
import androidx.core.content.edit
import java.util.UUID

/**
 * A identidade DESTE aparelho para a trava de embarque (um rastreando por
 * guia — ver GuiaPosicaoController na guias-api).
 *
 * Um UUID gerado na primeira vez e guardado: é o que o servidor compara para
 * saber se quem pede "iniciar" é o mesmo aparelho que já detém a sessão.
 * Não é o token de push (que gira e some no logout) nem o ANDROID_ID (que
 * muda em reset de fábrica e em alguns aparelhos vem igual para a frota
 * inteira) — é só um nome persistente deste app neste celular.
 */
object Aparelho {

    private const val ARQUIVO = "guiascale.aparelho"
    private const val CHAVE_ID = "id"

    fun id(contexto: Context): String {
        val prefs = contexto.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE)
        prefs.getString(CHAVE_ID, null)?.let { return it }

        val novo = UUID.randomUUID().toString()
        prefs.edit { putString(CHAVE_ID, novo) }
        return novo
    }

    /** O que a mensagem de bloqueio mostra: "Galaxy A54", "Moto G84". */
    fun rotulo(): String {
        val fabricante = Build.MANUFACTURER.orEmpty().trim()
        val modelo = Build.MODEL.orEmpty().trim()

        // O modelo costuma já começar pelo fabricante ("Samsung SM-A546E" não,
        // "samsung Galaxy A54" sim) — sem duplicar quando já começa.
        val texto = when {
            modelo.isEmpty() -> fabricante
            fabricante.isEmpty() -> modelo
            modelo.startsWith(fabricante, ignoreCase = true) -> modelo
            else -> "$fabricante $modelo"
        }

        return texto.replaceFirstChar { it.uppercase() }.ifBlank { "Android" }
    }
}
