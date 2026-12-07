package br.com.rio40graus.guiascale

import android.location.Location
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.com.rio40graus.guiascale.rede.FormaPagamento
import br.com.rio40graus.guiascale.rede.IdiomaOpcao
import br.com.rio40graus.guiascale.rede.Sessao
import br.com.rio40graus.guiascale.rede.ItemPagamento
import br.com.rio40graus.guiascale.rede.MapaEmbarque
import br.com.rio40graus.guiascale.rede.ParcelaOpcao
import br.com.rio40graus.guiascale.rede.ReservaEmbarque
import br.com.rio40graus.guiascale.rede.RespostaMotivos
import br.com.rio40graus.guiascale.rede.RespostaInicioEmbarque
import br.com.rio40graus.guiascale.rede.RespostaPosicoesDia
import sh.calvin.reorderable.ReorderableColumn
import androidx.compose.runtime.key
import br.com.rio40graus.guiascale.rede.RespostaPosicoesTodos
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material.icons.filled.ArrowDropDown
import br.com.rio40graus.guiascale.rede.STATUS_CHECK_IN
import br.com.rio40graus.guiascale.rede.STATUS_NO_SHOW
import br.com.rio40graus.guiascale.rede.STATUS_PARCIAL
import br.com.rio40graus.guiascale.rede.STATUS_RESERVADO
import br.com.rio40graus.guiascale.dados.Posicao
import br.com.rio40graus.guiascale.ui.tema.FormaBotaoPequeno
import br.com.rio40graus.guiascale.ui.MapaGoogle
import br.com.rio40graus.guiascale.ui.PinoMapa
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/*
 * Cor do pino por status da reserva.
 *
 * Copiadas do COR_DO_STATUS do Geocheckin.tsx, inclusive a decisão que está
 * comentada lá: PARCIAL ganha âmbar em vez do azul que divide com RESERVADO no
 * resto do app, porque dois pinos azuis no mapa seriam indistinguíveis — e é
 * justamente o parcial que o guia precisa achar.
 *
 * As chaves são os ids do rio40graus: 1 RESERVADO, 2 CHECK-IN, 3 NO-SHOW,
 * 8 PARCIAL.
 */
private val COR_DO_STATUS = mapOf(
    1 to Color(0xFF3B82F6),
    2 to Color(0xFF16A34A),
    3 to Color(0xFFDA4553), // No show — mesma do web (#da4553)
    8 to Color(0xFFF59E0B),
)

private val COR_PADRAO = Color(0xFF94A3B8)

/**
 * Mapa ao qual o rastro do "Iniciar embarque" deve se vincular.
 *
 * Prefere o mapa do próximo ponto ainda não resolvido; se todos já foram,
 * cai no primeiro mapa do dia. Sem mapa não dá para ligar o rastreio com dono.
 */
private fun mapaDoEmbarque(mapas: List<MapaEmbarque>?): Int? {
    val lista = mapas.orEmpty()
    if (lista.isEmpty()) return null
    val proximo = lista
        .flatMap { mapa -> mapa.reservas.map { mapa to it } }
        .filter { !resolvida(it.second.status?.id) }
        .minByOrNull { it.second.hora ?: "99:99" }
    return proximo?.first?.id ?: lista.first().id
}

private fun corDoStatus(id: Int?) = COR_DO_STATUS[id] ?: COR_PADRAO

/** Status em que o guia já resolveu o embarque — ver STATUS_RESOLVIDOS do web. */
private fun resolvida(id: Int?) = id == STATUS_CHECK_IN || id == 3 || id == 8

/**
 * Atraso do embarque — espelho de `computeDelay` + `delayReferenceTime` do web.
 *
 * Só usa o horário do check-in / parcial / no-show (`checked_in_at`).
 * Sem esse horário, não mostra atraso (não usa o relógio "agora").
 */
private data class Atraso(val minutos: Int, val rotulo: String, val grave: Boolean)

private fun parseCheckedInAtMs(raw: String?): Long? {
    if (raw.isNullOrBlank()) return null
    val limpo = raw.trim().replace(' ', 'T')
    val formatos = listOf(
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
    )
    for (padrao in formatos) {
        runCatching {
            val sdf = SimpleDateFormat(padrao, Locale.US)
            return sdf.parse(limpo)?.time
        }
    }
    return null
}

private fun calcularAtraso(
    dataIso: String?,
    hora: String?,
    checkedInAt: String?,
): Atraso? {
    if (dataIso.isNullOrBlank() || hora.isNullOrBlank()) return null
    val referenciaMs = parseCheckedInAtMs(checkedInAt) ?: return null
    val partesHora = hora.take(5).split(":")
    val h = partesHora.getOrNull(0)?.toIntOrNull() ?: return null
    val m = partesHora.getOrNull(1)?.toIntOrNull() ?: return null
    val partesData = dataIso.split("-")
    val ano = partesData.getOrNull(0)?.toIntOrNull() ?: return null
    val mes = partesData.getOrNull(1)?.toIntOrNull() ?: return null
    val dia = partesData.getOrNull(2)?.toIntOrNull() ?: return null

    val previsto = Calendar.getInstance().apply {
        set(Calendar.YEAR, ano)
        set(Calendar.MONTH, mes - 1)
        set(Calendar.DAY_OF_MONTH, dia)
        set(Calendar.HOUR_OF_DAY, h)
        set(Calendar.MINUTE, m)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val minutos = Math.round((referenciaMs - previsto) / 60000.0).toInt()
    if (minutos <= 0) return Atraso(minutos, "", false)

    val rotulo = when {
        minutos >= 60 -> "+%dh %02d".format(minutos / 60, minutos % 60)
        minutos == 1 -> "+1 minuto"
        else -> "+$minutos minutos"
    }
    return Atraso(minutos, rotulo, minutos >= 15)
}

/**
 * Geocheck-in: os pontos de embarque do dia no mapa, e o check-in de cada um.
 *
 * Layout igual ao web no celular: cabeçalho com filtro de data, legendas,
 * próximo embarque, mapa no meio e lista embaixo.
 *
 * O primeiro check-in liga o rastreio; daí em diante a linha azul no mapa é o
 * caminho que a van já fez. Em data diferente de hoje, entra no modo histórico
 * (sem "próximo" nem rastro ao vivo).
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TelaEmbarque(
    aoCarregar: (data: String, aoTerminar: (List<MapaEmbarque>?, String?) -> Unit) -> Unit,
    aoTrocarStatus: (
        reservaId: Int,
        mapaId: Int,
        statusId: Int,
        motivoId: Int?,
        parcial: Map<String, Int>?,
        aoTerminar: (String?) -> Unit,
    ) -> Unit,
    aoCarregarMotivos: ((RespostaMotivos?, String?) -> Unit) -> Unit,
    aoCarregarFormas: ((List<FormaPagamento>?, String?) -> Unit) -> Unit,
    aoCarregarParcelas: ((List<ParcelaOpcao>?, String?) -> Unit) -> Unit,
    aoCarregarIdiomas: ((List<IdiomaOpcao>?, String?) -> Unit) -> Unit,
    aoSalvarPagamentos: (Int, List<ItemPagamento>, (String?) -> Unit) -> Unit,
    aoSalvarIdioma: (Int, Int, (String?) -> Unit) -> Unit,
    minhaPosicao: Location?,
    trajetoLocal: List<Posicao>,
    aoPedirLocalizacao: () -> Unit = {},
    embarqueAtivo: Boolean = false,
    aoAlternarEmbarque: (mapaId: Int?) -> Unit = {},
    aoCarregarTrajeto: (data: String, mapaIds: List<Int>, aoTerminar: (List<Pair<Double, Double>>?, String?) -> Unit) -> Unit = { _, _, done -> done(emptyList(), null) },
    /** Data com que a tela abre (o admin troca de guia e a data continua a mesma). */
    dataInicial: String? = null,
    /** Avisa a data escolhida — o seletor de guia do admin lista só os escalados nela. */
    aoTrocarData: (String) -> Unit = {},
    /**
     * Admin inspecionando: carrega o trajeto do GUIA no dia (escala/posicoes).
     * Com ele o mapa mostra o guia (posição + nome) no lugar do GPS do aparelho,
     * igual ao web. null = o próprio guia logado.
     */
    aoCarregarGuiaAdmin: ((data: String, aoTerminar: (RespostaPosicoesDia?) -> Unit) -> Unit)? = null,
    /** Admin escolheu "Todos" no seletor: todos os guias do dia no mesmo mapa. */
    todosGuias: Boolean = false,
    /** Visão "Todos": o trajeto de cada guia do dia (escala/posicoes-todos). */
    aoCarregarTodosAdmin: ((data: String, aoTerminar: (RespostaPosicoesTodos?) -> Unit) -> Unit)? = null,
    /** usu_id cujo canal guia.{id} o tempo real escuta (o guia logado ou o inspecionado). */
    usuIdTempoReal: Int? = null,
    /**
     * O estado da trava de embarque no servidor (outro aparelho rastreando?).
     * A tela confere ao abrir/atualizar e quando o tempo real avisa — o botão
     * "Iniciar embarque" vira aviso enquanto a sessão for de outro aparelho.
     */
    aoCarregarStatusEmbarque: ((RespostaInicioEmbarque?) -> Unit) -> Unit = { it(null) },
    /** Salva a nova ordem dos pontos de um mapa — o mesmo do Mapa de embarque. */
    aoOrdenarReservas: ((mapaId: Int, ids: List<Int>, aoTerminar: (String?) -> Unit) -> Unit)? = null,
) {
    val comoAdmin = aoCarregarGuiaAdmin != null || todosGuias
    var passeioId by remember { mutableStateOf<String?>(null) }
    // Tempo real (Reverb): última posição empurrada e onde o guia encerrou.
    var posAoVivo by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var fimAoVivo by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var recarregarTrajeto by remember { mutableStateOf(0) }
    var trajetosTodos by remember { mutableStateOf<RespostaPosicoesTodos?>(null) }
    val hojeIso = remember { dataIsoDeHoje() }
    var dataSelecionada by remember { mutableStateOf(dataInicial ?: hojeIso) }
    LaunchedEffect(dataSelecionada) { aoTrocarData(dataSelecionada) }
    var mostrarCalendario by remember { mutableStateOf(false) }

    var mapas by remember { mutableStateOf<List<MapaEmbarque>?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var carregando by remember { mutableStateOf(true) }
    var enviando by remember { mutableStateOf<Int?>(null) }
    var recarregar by remember { mutableStateOf(0) }
    var selecionada by remember { mutableStateOf<Int?>(null) }
    /** Incrementa a cada toque na lista para forçar o mapa a recentralizar. */
    var focoPedido by remember { mutableStateOf(0) }
    var editando by remember { mutableStateOf<Pair<MapaEmbarque, ReservaEmbarque>?>(null) }
    val contextoTela = LocalContext.current
    var apenasAtrasados by remember { mutableStateOf(false) }
    var trajetoRemoto by remember { mutableStateOf<List<Pair<Double, Double>>>(emptyList()) }

    val ehHoje = dataSelecionada == hojeIso
    val dataExibicao = remember(dataSelecionada) { formatarDataBr(dataSelecionada) }
    val idsMapas = remember(mapas) { mapas.orEmpty().map { it.id } }
    val mapaParaRastreio = remember(mapas) { mapaDoEmbarque(mapas) }

    /*
     * A trava de um aparelho por vez: o rótulo quando a sessão ativa é de
     * OUTRO aparelho ("Galaxy A54"), para o botão virar aviso em vez de
     * "Iniciar embarque". O servidor é a fonte da verdade — isto aqui é só o
     * espelho, rebuscado ao abrir/atualizar e nos eventos de início/fim.
     */
    var bloqueioOutroAparelho by remember { mutableStateOf<String?>(null) }

    fun sincronizarTrava() {
        if (comoAdmin) return
        aoCarregarStatusEmbarque { r ->
            bloqueioOutroAparelho = if (r?.ativo == true && r.meu != true && !embarqueAtivo) {
                r.aparelho?.let { "Embarque em outro aparelho ($it)" }
                    ?: "Embarque em outro aparelho"
            } else {
                null
            }
        }
    }

    LaunchedEffect(ehHoje, recarregar, embarqueAtivo) {
        if (ehHoje) sincronizarTrava() else bloqueioOutroAparelho = null
    }

    LaunchedEffect(dataSelecionada, recarregar) {
        carregando = true
        erro = null
        selecionada = null
        apenasAtrasados = false
        trajetoRemoto = emptyList()
        aoCarregar(dataSelecionada) { resultado, falha ->
            mapas = resultado
            erro = falha
            carregando = false
        }
    }

    /**
     * Atualiza mapas sem tirar a tela (nem fechar o dialog de check-in).
     * Usado depois de status / pagamento / idioma — igual ao web, que só
     * invalida o query e mantém a modal aberta.
     */
    fun atualizarEmSilencio() {
        aoCarregar(dataSelecionada) { resultado, falha ->
            if (resultado != null) mapas = resultado
            if (falha != null) erro = falha
        }
    }

    // Admin: o guia no mapa vem do servidor. Hoje atualiza a cada 15s (o web
    // faz o mesmo polling como fallback do tempo real).
    var trajetoDoGuia by remember { mutableStateOf<RespostaPosicoesDia?>(null) }
    LaunchedEffect(dataSelecionada) {
        trajetoDoGuia = null
        trajetosTodos = null
        posAoVivo = null
        fimAoVivo = null
    }
    LaunchedEffect(dataSelecionada, ehHoje, recarregar, recarregarTrajeto) {
        val carregar = aoCarregarGuiaAdmin ?: return@LaunchedEffect
        while (true) {
            carregar(dataSelecionada) { r -> if (r != null) trajetoDoGuia = r }
            if (!ehHoje) break
            kotlinx.coroutines.delay(15_000)
        }
    }
    // Visão "Todos": o percurso de cada guia, por polling de 15s (como o web).
    LaunchedEffect(dataSelecionada, ehHoje, recarregar, recarregarTrajeto, todosGuias) {
        val carregar = aoCarregarTodosAdmin ?: return@LaunchedEffect
        if (!todosGuias) return@LaunchedEffect
        while (true) {
            carregar(dataSelecionada) { r -> if (r != null) trajetosTodos = r }
            if (!ehHoje) break
            kotlinx.coroutines.delay(15_000)
        }
    }

    // Histórico: o rastro já está no servidor, filtrado por mapa.
    LaunchedEffect(dataSelecionada, idsMapas, ehHoje, recarregar) {
        if (comoAdmin) return@LaunchedEffect
        if (ehHoje || idsMapas.isEmpty()) {
            trajetoRemoto = emptyList()
            return@LaunchedEffect
        }
        aoCarregarTrajeto(dataSelecionada, idsMapas) { pontos, _ ->
            trajetoRemoto = pontos.orEmpty()
        }
    }

    if (mostrarCalendario) {
        val estadoData = rememberDatePickerState(
            initialSelectedDateMillis = millisUtcDeIso(dataSelecionada),
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estadoData.selectedDateMillis?.let { ms ->
                            dataSelecionada = isoDeMillisUtc(ms)
                        }
                        mostrarCalendario = false
                    },
                ) {
                    Text(stringResource(R.string.confirmar))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        ) {
            DatePicker(state = estadoData)
        }
    }

    // Cada reserva junto do mapa a que pertence: o check-in precisa dos dois.
    /*
     * Ordem arrastada aqui, antes de o servidor confirmar (o ReorderableColumn
     * precisa da lista nova na hora, senão o item volta). Some quando os mapas
     * recarregam — aí a ordem já vem do servidor, a mesma do Mapa de embarque.
     */
    var ordemLocal by remember(mapas) { mutableStateOf<Map<Int, List<Int>>>(emptyMap()) }
    val mapasEfetivos = remember(mapas, ordemLocal) {
        mapas.orEmpty().map { m ->
            val ids = ordemLocal[m.id] ?: return@map m
            m.copy(
                reservas = ids.mapNotNull { id -> m.reservas.firstOrNull { it.id == id } } +
                    m.reservas.filter { it.id !in ids },
            )
        }
    }
    val todasAsReservas = remember(mapasEfetivos) {
        mapasEfetivos.flatMap { mapa -> mapa.reservas.map { mapa to it } }
            .sortedBy { it.second.hora ?: "" }
    }
    // Igual ao web: com um guia só, o mapa com acerto fechado sai da tela; em
    // "Todos" entra tudo (com o selo "acerto fechado"), só para consulta.
    val reservasVisiveis = remember(todasAsReservas, todosGuias) {
        if (todosGuias) todasAsReservas else todasAsReservas.filter { !it.first.bloqueado }
    }
    // Filtro "Todos os passeios" (admin): um item por passeio das reservas visíveis.
    val passeios = remember(reservasVisiveis) {
        reservasVisiveis
            .mapNotNull { (m, _) ->
                val id = m.tour_id?.toString() ?: m.tour?.trim().orEmpty()
                if (id.isEmpty()) null else id to (m.tour?.trim()?.takeIf { it.isNotEmpty() } ?: "Passeio")
            }
            .distinctBy { it.first }
            .sortedBy { it.second.lowercase(Locale("pt", "BR")) }
    }
    LaunchedEffect(passeios) {
        if (passeioId != null && passeios.none { it.first == passeioId }) passeioId = null
    }
    val pontos = if (passeioId == null) {
        reservasVisiveis
    } else {
        reservasVisiveis.filter { (m, _) ->
            (m.tour_id?.toString() ?: m.tour?.trim().orEmpty()) == passeioId
        }
    }
    /*
     * Embarques em sequência — a MESMA regra do Mapa de embarque: em cada mapa,
     * na ordem que o guia arrastou, só a primeira reserva em aberto está
     * liberada; as de trás ficam travadas (ponto, horário, cliente e contato).
     * A última em aberto abre num popup sem saída. Só para o guia — o admin
     * inspeciona e vê tudo, como no Mapa.
     */
    val sequencial = !comoAdmin
    val (travados, reservaObrigatoria) = remember(reservasVisiveis, sequencial) {
        val ids = mutableSetOf<Int>()
        var obrigatoria: Pair<MapaEmbarque, ReservaEmbarque>? = null
        if (sequencial) {
            reservasVisiveis.map { it.first }.distinctBy { it.id }.forEach { mapa ->
                // mapa.reservas já vem na ordem do Mapa de embarque.
                val ordem = mapa.reservas.filter { r -> reservasVisiveis.any { it.second.id == r.id } }
                val vez = ordem.indexOfFirst { !statusEmbarqueResolvido(it.status?.id) }
                if (vez >= 0) {
                    ordem.drop(vez + 1).forEach { ids.add(it.id) }
                    if (vez == ordem.lastIndex && obrigatoria == null) obrigatoria = mapa to ordem[vez]
                }
            }
        }
        ids.toSet() to obrigatoria
    }
    /** Abre o check-in — ponto travado não abre (o guia marca a anterior antes). */
    fun abrirCheckin(mapa: MapaEmbarque, reserva: ReservaEmbarque) {
        if (reserva.id in travados) {
            android.widget.Toast.makeText(
                contextoTela,
                "Marque o status da reserva anterior para liberar esta.",
                android.widget.Toast.LENGTH_SHORT,
            ).show()
            return
        }
        editando = mapa to reserva
    }
    val comCoordenada = pontos.filter { it.second.latitude != null && it.second.longitude != null }
    val posicoesDoGuia = remember(trajetoDoGuia, todosGuias) {
        if (todosGuias) emptyList()
        else trajetoDoGuia?.posicoes.orEmpty().map { it.latitude to it.longitude }
    }
    // Admin: o marcador é o guia (posição ao vivo ou último ponto), não o aparelho.
    val posicaoMapa = if (comoAdmin) null else if (ehHoje) minhaPosicao else null
    val posicaoNoMapa = if (comoAdmin) {
        if (todosGuias) null else posAoVivo ?: posicoesDoGuia.lastOrNull()
    } else {
        posicaoMapa?.let { it.latitude to it.longitude }
    }
    val nomeDoGuiaNoMapa = if (comoAdmin && !todosGuias) {
        trajetoDoGuia?.guia?.nome?.takeIf { it.isNotBlank() }
            ?: Sessao.guiaInspecionadoNome?.takeIf { it.isNotBlank() }
    } else {
        null
    }
    val fotoDoGuiaNoMapa = if (comoAdmin && !todosGuias) trajetoDoGuia?.guia?.foto else null
    // Bandeiras: início = 1º ponto do dia; fim = onde ele tocou "Parar embarque"
    // (hoje, pelo tempo real) ou o último ponto (dia passado). Só admin, como no web.
    val inicioNoMapa = if (comoAdmin && !todosGuias) posicoesDoGuia.firstOrNull() else null
    val fimNoMapa = when {
        !comoAdmin || todosGuias -> null
        ehHoje -> fimAoVivo
        else -> posicoesDoGuia.lastOrNull()
    }
    // Visão "Todos": um item por guia que se moveu no dia, com cor própria.
    val guiasNoMapa = remember(trajetosTodos, todosGuias) {
        if (!todosGuias) emptyList()
        else trajetosTodos?.guias.orEmpty()
            .filter { it.posicoes.isNotEmpty() }
            .map { g ->
                val trilha = g.posicoes.map { it.latitude to it.longitude }
                br.com.rio40graus.guiascale.ui.GuiaNoMapa(
                    usuId = g.usu_id,
                    nome = g.nome,
                    foto = g.foto,
                    cor = br.com.rio40graus.guiascale.ui.corDoGuia(g.usu_id),
                    trajeto = trilha,
                    atual = trilha.lastOrNull(),
                )
            }
    }
    // Cada mapa só vê o próprio rastro — local (hoje) ou remoto (histórico).
    val trajetoMapa = remember(ehHoje, trajetoLocal, trajetoRemoto, idsMapas, comoAdmin, posicoesDoGuia, posAoVivo) {
        if (comoAdmin) {
            // A posição ao vivo entra no fim do percurso (o evento leva só a última).
            val ao = posAoVivo
            if (ao != null && posicoesDoGuia.lastOrNull() != ao) posicoesDoGuia + ao else posicoesDoGuia
        } else if (ehHoje) {
            val ids = idsMapas.toSet()
            trajetoLocal
                .filter { it.mapaId != null && it.mapaId in ids }
                .map { it.latitude to it.longitude }
        } else {
            trajetoRemoto
        }
    }

    /*
     * Tempo real (Reverb) — o mesmo do web (useRealtimeMapa): um canal por mapa,
     * o canal do guia e, em "Todos", o canal compartilhado. O evento é só um
     * aviso: a tela rebusca pela API de sempre. O polling continua de reserva.
     */
    val canaisTempoReal = remember(idsMapas, usuIdTempoReal, todosGuias) {
        buildList {
            idsMapas.distinct().sorted().forEach { add("mapa.$it") }
            usuIdTempoReal?.let { add("guia.$it") }
            if (todosGuias) add("guias.todos")
        }
    }
    var ultimoPingTodos by remember { mutableStateOf(0L) }
    DisposableEffect(canaisTempoReal) {
        val conexao = br.com.rio40graus.guiascale.rede.TempoReal(canaisTempoReal) { _, evento, dados ->
            when (evento) {
                "reserva.atualizada", "acerto.atualizado", "mapa.atualizado" -> atualizarEmSilencio()
                // A trava virou (outro aparelho iniciou): confere no servidor.
                "guia.inicio" -> if (!comoAdmin && !todosGuias) sincronizarTrava()
                "guia.posicao", "guia.encerramento" -> {
                    // O dono encerrou (neste aparelho ou no outro): a trava
                    // pode ter liberado — confere no servidor.
                    if (!comoAdmin && !todosGuias && evento == "guia.encerramento") {
                        sincronizarTrava()
                    }
                    if (todosGuias) {
                        // Qualquer guia se mexeu: rebusca os percursos (no máx. a cada 2s).
                        val agora = System.currentTimeMillis()
                        if (agora - ultimoPingTodos >= 2_000) {
                            ultimoPingTodos = agora
                            recarregarTrajeto++
                        }
                    } else if (comoAdmin) {
                        runCatching {
                            if (evento == "guia.posicao") {
                                val u = dados?.get("ultima")?.takeIf { it.isJsonObject }?.asJsonObject
                                if (u != null) {
                                    posAoVivo = u.get("latitude").asDouble to u.get("longitude").asDouble
                                }
                            } else if (dados != null) {
                                fimAoVivo = dados.get("latitude").asDouble to dados.get("longitude").asDouble
                            }
                        }
                        recarregarTrajeto++
                    }
                }
            }
        }
        conexao.ligar()
        onDispose { conexao.desligar() }
    }

    val contexto = LocalContext.current
    // Resolvida = status já lançado pelo guia: Check-in, No show ou Parcial.
    val statusResolvidos = setOf(STATUS_CHECK_IN, STATUS_NO_SHOW, STATUS_PARCIAL)
    val reservasPendentes = pontos.count { it.second.status?.id !in statusResolvidos }

    val aoIniciarOuParar: () -> Unit = {
        if (embarqueAtivo) {
            // Só encerra o embarque quando TODAS as reservas tiverem ação
            // lançada (check-in / no show / parcial). Senão, avisa o que falta.
            if (reservasPendentes > 0) {
                Toast.makeText(
                    contexto,
                    "Finalize todas as reservas antes de encerrar: faltam $reservasPendentes " +
                        "(marque check-in, no show ou parcial).",
                    Toast.LENGTH_LONG,
                ).show()
            } else {
                aoAlternarEmbarque(null)
            }
        } else if (mapaParaRastreio != null) {
            // Sem mapa do dia não inicia: o rastro precisa de dono.
            aoAlternarEmbarque(mapaParaRastreio)
        }
    }

    when {
        carregando -> EstadoEmbarque {
            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
        }

        erro != null -> Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
                    .padding(top = 8.dp, bottom = ESPACO_DA_BARRA + 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Cabecalho(
                    dataExibicao = dataExibicao,
                    noMapa = 0,
                    total = 0,
                    ehHoje = ehHoje,
                    embarqueAtivo = embarqueAtivo,
                    temMapaEmbarque = mapaParaRastreio != null,
                    bloqueioOutroAparelho = bloqueioOutroAparelho,
                    aoAbrirCalendario = { mostrarCalendario = true },
                    aoIrParaHoje = { dataSelecionada = hojeIso },
                    aoAtualizar = { recarregar++ },
                    aoAlternarEmbarque = aoIniciarOuParar,
                )
                Cartao {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(text = erro!!, style = MaterialTheme.typography.bodyMedium)
                        BotaoSecundario(
                            texto = stringResource(R.string.embarque_recarregar),
                            aoClicar = { recarregar++ },
                        )
                    }
                }
            }
        }

        // Sem pontos no dia o mapa continua na tela (igual ao web, que sempre
        // mostra o mapa com a posição do guia); só a lista vira o aviso de vazio.
        else -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                // Igual ao web: mapa com ~60vh (mínimo 380dp) — a lista fica abaixo da dobra.
                val alturaMapa = max(maxHeight * 0.60f, 380.dp)

                // Expandir em tela cheia: no mapa embutido o scroll disputa o
                // dedo; aberto, arrastar e zoom ficam livres (botão X fecha).
                var mapaExpandido by remember { mutableStateOf(false) }

                val pinos = remember(comCoordenada) {
                    comCoordenada.map { (_, r) ->
                        PinoMapa(
                            id = r.id,
                            latitude = r.latitude!!,
                            longitude = r.longitude!!,
                            cor = corDoStatus(r.status?.id).toArgb(),
                            titulo = r.embarque.orEmpty(),
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp)
                            .padding(top = 8.dp, bottom = ESPACO_DA_BARRA + 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Cabecalho(
                            dataExibicao = dataExibicao,
                            noMapa = comCoordenada.size,
                            total = pontos.size,
                            ehHoje = ehHoje,
                            embarqueAtivo = embarqueAtivo,
                            temMapaEmbarque = mapaParaRastreio != null,
                    bloqueioOutroAparelho = bloqueioOutroAparelho,
                            aoAbrirCalendario = { mostrarCalendario = true },
                            aoIrParaHoje = { dataSelecionada = hojeIso },
                            aoAtualizar = { recarregar++ },
                            aoAlternarEmbarque = aoIniciarOuParar,
                        )

                        // Admin: "Todos os passeios" — o mesmo select do web.
                        if (comoAdmin && passeios.isNotEmpty()) {
                            FiltroPasseio(
                                passeios = passeios,
                                selecionado = passeioId,
                                aoEscolher = { passeioId = it },
                            )
                        }

                        Legendas()

                        // Admin não vê "Próximo embarque" (a distância seria do aparelho dele) — igual ao web.
                        if (ehHoje && !comoAdmin) {
                            pontos.firstOrNull { !resolvida(it.second.status?.id) }?.let { (_, proxima) ->
                                ProximoEmbarque(reserva = proxima, minhaPosicao = posicaoMapa)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(alturaMapa)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp),
                                ),
                        ) {
                            MapaGoogle(
                                pinos = pinos,
                                minhaPosicao = posicaoNoMapa,
                                rotuloGuia = nomeDoGuiaNoMapa,
                                fotoGuia = fotoDoGuiaNoMapa,
                                inicio = inicioNoMapa,
                                fim = fimNoMapa,
                                guias = guiasNoMapa,
                                trajeto = trajetoMapa,
                                aoTocarPino = { selecionada = it },
                                focarEm = selecionada,
                                focoPedido = focoPedido,
                                paddingTopo = 8.dp,
                                paddingBase = 8.dp,
                                aoPedirLocalizacao = aoPedirLocalizacao,
                                aoExpandirMapa = { mapaExpandido = true },
                                modifier = Modifier.fillMaxSize(),
                            )

                            pontos.firstOrNull { it.second.id == selecionada }?.let { (mapa, reserva) ->
                                BalaoDoPonto(
                                    reserva = reserva,
                                    bloqueado = mapa.bloqueado,
                                    aoFechar = { selecionada = null },
                                    aoEditar = {
                                        selecionada = null
                                        abrirCheckin(mapa, reserva)
                                    },
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }

                        if (pontos.size > comCoordenada.size) {
                            Text(
                                text = stringResource(
                                    R.string.embarque_pontos_sem_coord,
                                    pontos.size - comCoordenada.size,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (pontos.isEmpty()) {
                            Cartao {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(R.string.embarque_sem_mapa),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else ListaDePontos(
                            pontos = pontos,
                            dataIso = dataSelecionada,
                            ehHoje = ehHoje,
                            apenasAtrasados = apenasAtrasados,
                            enviando = enviando,
                            aoAlternarFiltro = { apenasAtrasados = !apenasAtrasados },
                            aoTocarPonto = { _, reserva ->
                                if (reserva.latitude != null && reserva.longitude != null) {
                                    selecionada = reserva.id
                                    focoPedido++
                                }
                            },
                            aoEditar = { mapa, reserva ->
                                selecionada = null
                                abrirCheckin(mapa, reserva)
                            },
                            mostrarGuia = todosGuias,
                            travados = travados,
                            ordemDoMapa = sequencial,
                            aoReordenar = aoOrdenarReservas?.let { salvar ->
                                { mapa, ids ->
                                    ordemLocal = ordemLocal + (mapa.id to ids)
                                    salvar(mapa.id, ids) { falha ->
                                        if (falha != null) {
                                            ordemLocal = ordemLocal - mapa.id
                                            android.widget.Toast.makeText(contextoTela, falha, android.widget.Toast.LENGTH_SHORT).show()
                                        } else {
                                            // Recarrega: a ordem do servidor vale aqui e no Mapa de embarque.
                                            atualizarEmSilencio()
                                        }
                                    }
                                }
                            },
                        )
                    }

                    if (mapaExpandido) {
                        Dialog(
                            onDismissRequest = { mapaExpandido = false },
                            properties = DialogProperties(
                                usePlatformDefaultWidth = false,
                                decorFitsSystemWindows = false,
                            ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black),
                            ) {
                                MapaGoogle(
                                    pinos = pinos,
                                    minhaPosicao = posicaoNoMapa,
                                rotuloGuia = nomeDoGuiaNoMapa,
                                fotoGuia = fotoDoGuiaNoMapa,
                                inicio = inicioNoMapa,
                                fim = fimNoMapa,
                                guias = guiasNoMapa,
                                    trajeto = trajetoMapa,
                                    aoTocarPino = { selecionada = it },
                                    focarEm = selecionada,
                                    focoPedido = focoPedido,
                                    paddingTopo = 8.dp,
                                    paddingBase = 8.dp,
                                    aoPedirLocalizacao = aoPedirLocalizacao,
                                    aoFecharExpandido = { mapaExpandido = false },
                                    modifier = Modifier.fillMaxSize(),
                                )

                                pontos.firstOrNull { it.second.id == selecionada }?.let { (mapa, reserva) ->
                                    BalaoDoPonto(
                                        reserva = reserva,
                                        bloqueado = mapa.bloqueado,
                                        aoFechar = { selecionada = null },
                                        // Mantém o mapa em tela cheia aberto: a modal de
                                        // check-in é um Dialog e sobe por cima dele. Ao
                                        // fechar a modal, o guia volta para o mapa, sem sair.
                                        aoEditar = {
                                            selecionada = null
                                            abrirCheckin(mapa, reserva)
                                        },
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                            }
                        }
                    }

                }
            }
        }
    }

    // Dialog de check-in FORA do subtree do mapa ao vivo (como no Mapa do dia):
    // o mapa recompõe ~1x/s pelo GPS; dentro dele, o AcoesCheckIn era recriado a
    // cada tick e o estado de "salvar pagamento" ficava instável (botão preso em
    // loading, sem feedback). No nível da tela ele fica estável.
    // A última reserva em aberto abre sozinha, sem saída (popup obrigatório).
    (reservaObrigatoria ?: editando)?.let { (mapa, reserva) ->
        val ehObrigatorio = reservaObrigatoria != null
        val atual = pontos.firstOrNull { it.second.id == reserva.id } ?: (mapa to reserva)
        DialogCheckInEmbarque(
            obrigatorio = ehObrigatorio,
            reserva = atual.second,
            nomeTour = atual.first.tour,
            bloqueado = atual.first.bloqueado,
            enviando = enviando == atual.second.id,
            acoes = AcoesCheckIn(
                carregarMotivos = aoCarregarMotivos,
                carregarFormas = aoCarregarFormas,
                carregarParcelas = aoCarregarParcelas,
                carregarIdiomas = aoCarregarIdiomas,
                trocarStatus = { statusId, motivoId, parcial, aoTerminar ->
                    enviando = atual.second.id
                    aoTrocarStatus(
                        atual.second.id,
                        atual.first.id,
                        statusId,
                        motivoId,
                        parcial,
                    ) { falha ->
                        enviando = null
                        aoTerminar(falha)
                        // Status gravado: fecha. Sem isto o diálogo ficava aberto
                        // e, depois do último ponto, voltava a mostrar a reserva
                        // anterior sem o guia perceber.
                        if (falha == null) editando = null
                    }
                },
                salvarPagamentos = { itens, aoTerminar ->
                    aoSalvarPagamentos(atual.second.id, itens, aoTerminar)
                },
                salvarIdioma = { idiomaId, aoTerminar ->
                    aoSalvarIdioma(atual.second.id, idiomaId, aoTerminar)
                },
            ),
            aoFechar = { if (!ehObrigatorio && enviando != atual.second.id) editando = null },
            aoRecarregar = { atualizarEmSilencio() },
        )
    }
}

/** Tela vazia / erro / loading, sem mapa — só o aviso central. */
@Composable
private fun EstadoEmbarque(conteudo: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = ESPACO_DA_BARRA),
        contentAlignment = Alignment.Center,
    ) {
        Cartao {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                conteudo()
            }
        }
    }
}

@Composable
private fun Cabecalho(
    dataExibicao: String,
    noMapa: Int,
    total: Int,
    ehHoje: Boolean,
    embarqueAtivo: Boolean,
    temMapaEmbarque: Boolean,
    /** A sessão de embarque é de outro aparelho: o botão vira este aviso. */
    bloqueioOutroAparelho: String? = null,
    aoAbrirCalendario: () -> Unit,
    aoIrParaHoje: () -> Unit,
    aoAtualizar: () -> Unit,
    aoAlternarEmbarque: () -> Unit,
) {
    // Título à esquerda; data à direita. Na linha de baixo: Iniciar à esquerda,
    // Atualizar à direita — mesmo eixo visual do Atualizar, alinhados no começo/fim.
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.geocheckin_titulo),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(
                        if (ehHoje) R.string.embarque_subtitulo
                        else R.string.embarque_subtitulo_historico,
                        dataExibicao,
                        noMapa,
                        total,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .clip(FormaBotaoPequeno)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline,
                            shape = FormaBotaoPequeno,
                        )
                        .clickable(onClick = aoAbrirCalendario)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = dataExibicao,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = stringResource(R.string.embarque_filtrar_data),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (!ehHoje) {
                    Text(
                        text = stringResource(R.string.embarque_hoje),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(FormaBotaoPequeno)
                            .clickable(onClick = aoIrParaHoje)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Sem mapa de embarque não há o que iniciar (o rastro precisa de
        // dono), então o botão some. Já com o embarque ativo o botão fica:
        // é o "Encerrar embarque", e escondê-lo prenderia o guia no rastreio.
        // Com a sessão em outro aparelho, no lugar do botão entra o aviso —
        // e mesmo que o espelho esteja velho, o servidor barra o início (409).
        val bloqueadoPorOutro = bloqueioOutroAparelho != null && !embarqueAtivo
        val mostrarIniciarOuParar = !bloqueadoPorOutro && ehHoje && !Sessao.ehAdmin &&
            (temMapaEmbarque || embarqueAtivo)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (mostrarIniciarOuParar || bloqueadoPorOutro) {
                Arrangement.SpaceBetween
            } else {
                Arrangement.End
            },
        ) {
            if (bloqueadoPorOutro) {
                Row(
                    modifier = Modifier
                        .clip(FormaBotaoPequeno)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = bloqueioOutroAparelho!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            if (mostrarIniciarOuParar) {
                val fundoIniciar = if (embarqueAtivo) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
                val textoIniciar = if (embarqueAtivo) {
                    MaterialTheme.colorScheme.onError
                } else {
                    MaterialTheme.colorScheme.onPrimary
                }
                Row(
                    modifier = Modifier
                        .clip(FormaBotaoPequeno)
                        .background(fundoIniciar)
                        .clickable(onClick = aoAlternarEmbarque)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            if (embarqueAtivo) R.string.embarque_parar
                            else R.string.embarque_iniciar,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = textoIniciar,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(FormaBotaoPequeno)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = FormaBotaoPequeno,
                    )
                    .clickable(onClick = aoAtualizar)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.embarque_atualizar),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

/** Atraso e status — mesmas legendas do Geocheck-in web. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legendas() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.embarque_legenda_atraso),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ChipLegenda(
                texto = stringResource(R.string.embarque_atraso_ate_15),
                bolinha = Color(0xFF3B82F6),
                fundo = Color(0xFFDBEAFE),
                textoCor = Color(0xFF1E40AF),
                borda = Color(0xFF93C5FD),
            )
            ChipLegenda(
                texto = stringResource(R.string.embarque_atraso_acima_15),
                bolinha = Color(0xFFEF4444),
                fundo = Color(0xFFFEE2E2),
                textoCor = Color(0xFFB91C1C),
                borda = Color(0xFFFCA5A5),
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.embarque_legenda_status),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ItemStatusLegenda(stringResource(R.string.embarque_status_checkin), Color(0xFF16A34A))
            ItemStatusLegenda(stringResource(R.string.embarque_status_reservado), Color(0xFF3B82F6))
            ItemStatusLegenda(stringResource(R.string.embarque_status_parcial), Color(0xFFF59E0B))
            ItemStatusLegenda(stringResource(R.string.embarque_status_noshow), Color(0xFFDA4553))
        }
    }
}

@Composable
private fun ChipLegenda(
    texto: String,
    bolinha: Color,
    fundo: Color,
    textoCor: Color,
    borda: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, borda, RoundedCornerShape(6.dp))
            .background(fundo)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(bolinha),
        )
        Text(text = texto, style = MaterialTheme.typography.labelSmall, color = textoCor)
    }
}

@Composable
private fun ItemStatusLegenda(texto: String, cor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(cor),
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProximoEmbarque(reserva: ReservaEmbarque, minhaPosicao: Location?) {
    /*
     * Distância em linha reta, como no web. Não é a da rua e não pretende ser:
     * serve para o guia saber se o próximo ponto está na esquina ou do outro
     * lado da cidade, e para isso a reta basta.
     */
    val metros = remember(reserva.id, minhaPosicao) {
        if (minhaPosicao == null || reserva.latitude == null || reserva.longitude == null) {
            null
        } else {
            FloatArray(1).also {
                Location.distanceBetween(
                    minhaPosicao.latitude, minhaPosicao.longitude,
                    reserva.latitude, reserva.longitude, it,
                )
            }[0]
        }
    }

    Cartao {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.embarque_proximo).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${reserva.hora?.take(5) ?: "--:--"} · ${reserva.embarque.orEmpty()}",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            metros?.let {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (it < 1000) "${it.toInt()} m" else "%.1f km".format(it / 1000),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.embarque_distancia),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * O balão do pino, com o mesmo conteúdo do Popup do Leaflet no web.
 *
 * Desenhado em Compose por cima do mapa, e não como janela do Maps: assim
 * a tipografia, o selo de status e o botão são os mesmos do resto do app.
 */
@Composable
private fun BalaoDoPonto(
    reserva: ReservaEmbarque,
    bloqueado: Boolean,
    aoFechar: () -> Unit,
    aoEditar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Cartao(modifier = modifier.padding(24.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = reserva.embarque.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "✕",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = aoFechar)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }

            reserva.hora?.let {
                LinhaDoBalao(stringResource(R.string.embarque_horario, it.take(5)))
            }
            reserva.pax?.takeIf { it.isNotBlank() }?.let {
                LinhaDoBalao(stringResource(R.string.embarque_cliente, it))
            }
            reserva.apto?.takeIf { it.isNotBlank() }?.let {
                LinhaDoBalao(stringResource(R.string.embarque_apto_popup, it))
            }
            reserva.bairro?.takeIf { it.isNotBlank() }?.let { LinhaDoBalao(it) }

            Box(modifier = Modifier.padding(top = 4.dp)) {
                Selo(reserva.status?.id, reserva.status?.nome)
            }

            // Igual ao web: o botão aparece sempre (mesmo após check-in) e abre
            // a modal de edição — não some quando o status já está resolvido.
            // Admin é somente leitura: vê o balão, mas não faz check-in.
            if (!bloqueado && !Sessao.ehAdmin) {
                Box(modifier = Modifier.padding(top = 6.dp)) {
                    BotaoPrincipal(
                        texto = stringResource(R.string.check_in_editar),
                        aoClicar = aoEditar,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinhaDoBalao(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * A lista de pontos de embarque, abaixo do mapa (como no web).
 *
 * Ordenada por horário, que é a ordem em que a van passa. À direita ficam as
 * duas informações que o guia consulta de relance: o selo de status e, quando
 * houver, o quanto aquele ponto está atrasado.
 */
@Composable
private fun ListaDePontos(
    pontos: List<Pair<MapaEmbarque, ReservaEmbarque>>,
    dataIso: String,
    ehHoje: Boolean,
    apenasAtrasados: Boolean,
    enviando: Int?,
    aoAlternarFiltro: () -> Unit,
    aoTocarPonto: (MapaEmbarque, ReservaEmbarque) -> Unit,
    aoEditar: (MapaEmbarque, ReservaEmbarque) -> Unit,
    /** Visão "Todos": mostra o guia e o passeio de cada ponto. */
    mostrarGuia: Boolean = false,
    /** Reservas que ainda não são a vez (embarque em sequência). */
    travados: Set<Int> = emptySet(),
    /** Guia: a lista segue a ordem do Mapa de embarque (que define a da vez). */
    ordemDoMapa: Boolean = false,
    /** Guia reordenou os pontos de um mapa (null = sem arrastar). */
    aoReordenar: ((MapaEmbarque, List<Int>) -> Unit)? = null,
) {
    val ordenados = if (ordemDoMapa) {
        val mapasNaOrdem = pontos.map { it.first }.distinctBy { it.id }
        pontos.sortedWith(
            compareBy(
                { (m, _) -> mapasNaOrdem.indexOfFirst { it.id == m.id } },
                { (m, r) -> m.reservas.indexOfFirst { it.id == r.id } },
            ),
        )
    } else {
        pontos
    }
    // Igual ao web: filtro "apenas atrasados" usa previsto × checked_in_at.
    val visiveis = ordenados.filter { (_, r) ->
        if (!ehHoje || !apenasAtrasados) return@filter true
        (calcularAtraso(dataIso, r.hora, r.checked_in_at)?.minutos ?: 0) > 0
    }

    Cartao {
        Column {
            // Título em cima, filtro e contagem embaixo. É o `flex-col
            // sm:flex-row` do web: numa largura de celular os três não cabem
            // lado a lado, e o título quebrava no meio.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.embarque_pontos_titulo),
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                if (ehHoje) {
                    Row(
                        modifier = Modifier
                            .clip(FormaBotaoPequeno)
                            .clickable(onClick = aoAlternarFiltro)
                            .background(
                                if (apenasAtrasados) Color(0xFFFEF3C7) else Color.Transparent
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FilterList,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(
                                if (apenasAtrasados) R.string.embarque_apenas_atrasados
                                else R.string.embarque_filtrar_atrasados
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.embarque_contagem, pontos.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(start = 10.dp),
                )
                }
            }

            // Uma linha da lista; `alca` = modificador de arrastar (null = sem alça).
            val linha: @Composable (MapaEmbarque, ReservaEmbarque, Modifier?, Boolean) -> Unit =
                { mapa, reserva, alca, fixo ->
                    if (reserva.id in travados) {
                        LinhaTravada(reserva, alca = alca, fixo = fixo)
                    } else {
                        LinhaDoPonto(
                            reserva = reserva,
                            // Qualquer dia: atraso = previsto × horário do check-in (web).
                            atraso = calcularAtraso(dataIso, reserva.hora, reserva.checked_in_at),
                            enviando = enviando == reserva.id,
                            bloqueado = mapa.bloqueado,
                            aoTocar = { aoTocarPonto(mapa, reserva) },
                            aoEditar = { aoEditar(mapa, reserva) },
                            guiaEPasseio = if (mostrarGuia) {
                                listOfNotNull(
                                    mapa.guia?.takeIf { it.isNotBlank() },
                                    mapa.tour?.takeIf { it.isNotBlank() },
                                ).joinToString(" · ").ifEmpty { null }
                            } else {
                                null
                            },
                            alca = alca,
                            fixo = fixo,
                        )
                    }
                }
            val divisor: @Composable () -> Unit = {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            }

            // Guia: arrasta para reordenar, igual ao Mapa de embarque — um grupo por
            // mapa (cada embarque tem a sua sequência), o 1º ponto de cada um fixo.
            // Desligado com o filtro "apenas atrasados" (a lista fica incompleta).
            val reordenar = aoReordenar
            if (ordemDoMapa && reordenar != null && !(ehHoje && apenasAtrasados)) {
                val contexto = LocalContext.current
                val grupos = visiveis.groupBy { it.first.id }.values.toList()
                grupos.forEachIndexed { g, grupo ->
                    if (g > 0) divisor()
                    val mapa = grupo.first().first
                    val podeArrastar = !mapa.bloqueado
                    ReorderableColumn(
                        list = grupo,
                        onSettle = { de, para ->
                            if (de == para) return@ReorderableColumn
                            if (de == 0 || para == 0) {
                                Toast.makeText(contexto, "O primeiro ponto de embarque é fixo.", Toast.LENGTH_SHORT).show()
                                return@ReorderableColumn
                            }
                            val nova = grupo.toMutableList().apply { add(para, removeAt(de)) }
                            reordenar(mapa, nova.map { it.second.id })
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { indice, (m, r), _ ->
                        key(r.id) {
                            Column {
                                if (indice > 0) divisor()
                                linha(
                                    m,
                                    r,
                                    if (!podeArrastar) null
                                    else if (indice == 0) Modifier
                                    else Modifier.draggableHandle(),
                                    indice == 0,
                                )
                            }
                        }
                    }
                }
            } else {
                visiveis.forEachIndexed { index, (mapa, reserva) ->
                    if (index > 0) divisor()
                    linha(mapa, reserva, null, false)
                }
            }
        }
    }
}

/** A alça de arrastar da lista (igual ao Mapa); o 1º ponto fica com ela apagada. */
@Composable
private fun AlcaArrastar(alca: Modifier, fixo: Boolean) {
    Icon(
        painter = androidx.compose.ui.res.painterResource(R.drawable.ic_lucide_grip_vertical),
        contentDescription = if (fixo) "Primeiro ponto fixo" else "Arrastar para reordenar",
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (fixo) 0.3f else 1f),
        modifier = Modifier
            .padding(end = 6.dp, top = 2.dp)
            .size(20.dp)
            .then(alca),
    )
}

/** "Todos os passeios" + um item por passeio — o select do web, para o admin. */
@Composable
private fun FiltroPasseio(
    passeios: List<Pair<String, String>>,
    selecionado: String?,
    aoEscolher: (String?) -> Unit,
) {
    var aberto by remember { mutableStateOf(false) }
    val rotulo = passeios.firstOrNull { it.first == selecionado }?.second ?: "Todos os passeios"
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(FormaBotaoPequeno)
                .border(1.dp, MaterialTheme.colorScheme.outline, FormaBotaoPequeno)
                .clickable { aberto = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                rotulo,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Filtrar por passeio")
        }
        androidx.compose.material3.DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            androidx.compose.material3.DropdownMenuItem(
                text = { Text("Todos os passeios") },
                onClick = { aoEscolher(null); aberto = false },
            )
            passeios.forEach { (id, nome) ->
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(nome) },
                    onClick = { aoEscolher(id); aberto = false },
                )
            }
        }
    }
}

@Composable
private fun LinhaDoPonto(
    reserva: ReservaEmbarque,
    atraso: Atraso?,
    enviando: Boolean,
    bloqueado: Boolean,
    aoTocar: () -> Unit,
    aoEditar: () -> Unit,
    /** Visão "Todos": o guia e o passeio do mapa entram no subtítulo (web). */
    guiaEPasseio: String? = null,
    /** Alça de arrastar (null = sem alça). */
    alca: Modifier? = null,
    fixo: Boolean = false,
) {
    val feito = resolvida(reserva.status?.id)
    val qtdPax = reserva.adt + reserva.chd + reserva.inf
    // Igual ao web: nome · Apto · N pax · idioma (· guia · passeio, em "Todos")
    val subtitulo = listOfNotNull(
        reserva.pax?.takeIf { it.isNotBlank() } ?: "—",
        reserva.apto?.takeIf { it.isNotBlank() }
            ?.let { stringResource(R.string.embarque_apto, it) },
        stringResource(R.string.embarque_lista_pax, qtdPax),
        reserva.idioma?.takeIf { it.isNotBlank() }?.uppercase(Locale.US),
        guiaEPasseio,
    ).joinToString(" · ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = aoTocar)
            .padding(start = if (alca != null) 6.dp else 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
    ) {
        alca?.let { AlcaArrastar(it, fixo) }
        Text(
            text = reserva.hora?.take(5) ?: "—",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.width(52.dp),
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = reserva.embarque.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (!bloqueado && !Sessao.ehAdmin) {
                // Web: Button size="sm" h-7 text-[11px] variant="outline" — compacto.
                Text(
                    text = stringResource(R.string.check_in_editar),
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                        .clickable(enabled = !enviando, onClick = aoEditar)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(start = 8.dp),
        ) {
            Selo(reserva.status?.id, reserva.status?.nome)

            // Acerto confirmado: a reserva aparece (visão "Todos") só para consulta.
            if (bloqueado) {
                Text(
                    text = "ACERTO FECHADO",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            when {
                atraso != null && atraso.minutos > 0 -> EtiquetaAtraso(
                    texto = atraso.rotulo,
                    grave = atraso.grave,
                )
                // "No horário" só enquanto o embarque não aconteceu: depois de
                // resolvido, o selo já diz o que houve.
                atraso != null && !feito -> Text(
                    text = stringResource(R.string.embarque_no_horario),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (reserva.latitude == null) {
                Text(
                    text = stringResource(R.string.embarque_sem_gps),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Cores do SeloStatus do web (fundo / texto / borda). */
private fun coresSeloLista(statusId: Int?): Triple<Color, Color, Color> = when (statusId) {
    STATUS_CHECK_IN -> Triple(Color(0xFFD1FAE5), Color(0xFF047857), Color(0xFF6EE7B7))
    STATUS_PARCIAL -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFFCD34D))
    STATUS_NO_SHOW -> Triple(Color(0xFFFCE7EB), Color(0xFFDA4553), Color(0xFFF5A3AB))
    STATUS_RESERVADO -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), Color(0xFF93C5FD))
    else -> Triple(Color(0xFFF1F5F9), Color(0xFF475569), Color(0xFFCBD5E1))
}

/** O selo de status, no mesmo formato do SeloStatus do web (borda mais escura). */
@Composable
private fun Selo(statusId: Int?, nome: String?) {
    val texto = nome?.takeIf { it.isNotBlank() } ?: return
    val (fundo, textoCor, borda) = coresSeloLista(statusId)
    Box(
        modifier = Modifier
            .heightIn(min = 20.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, borda, RoundedCornerShape(4.dp))
            .background(fundo)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto.uppercase(Locale.getDefault()),
            color = textoCor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Badge de atraso — delayBadgeClasses do web (borda mais escura que o fundo). */
@Composable
private fun EtiquetaAtraso(texto: String, grave: Boolean) {
    if (texto.isBlank()) return
    val (fundo, textoCor, borda) = if (grave) {
        Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), Color(0xFFFCA5A5))
    } else {
        Triple(Color(0xFFDBEAFE), Color(0xFF1E40AF), Color(0xFF93C5FD))
    }
    Box(
        modifier = Modifier
            .heightIn(min = 20.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, borda, RoundedCornerShape(4.dp))
            .background(fundo)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texto.uppercase(Locale.getDefault()),
            color = textoCor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
    }
}


/** Hoje em yyyy-MM-dd (fuso local), igual ao filtro do web. */
private fun dataIsoDeHoje(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun formatarDataBr(iso: String): String = try {
    val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val format = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    format.format(parse.parse(iso)!!)
} catch (_: Exception) {
    iso
}

/**
 * DatePicker do Material usa millis em UTC midnight. Converte yyyy-MM-dd
 * local para esse valor sem deslocar o dia.
 */
private fun millisUtcDeIso(iso: String): Long {
    val partes = iso.split("-")
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(Calendar.YEAR, partes.getOrNull(0)?.toIntOrNull() ?: 1970)
        set(Calendar.MONTH, (partes.getOrNull(1)?.toIntOrNull() ?: 1) - 1)
        set(Calendar.DAY_OF_MONTH, partes.getOrNull(2)?.toIntOrNull() ?: 1)
    }
    return cal.timeInMillis
}

private fun isoDeMillisUtc(ms: Long): String {
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = ms
    }
    return "%04d-%02d-%02d".format(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )
}

/**
 * Ponto ainda travado na lista (não é a vez dele) — o mesmo card travado do
 * Mapa de embarque: horário, ponto, cliente e contato. Sem check-in, sem
 * status, sem endereço.
 */
@Composable
private fun LinhaTravada(reserva: ReservaEmbarque, alca: Modifier? = null, fixo: Boolean = false) {
    val telefone = reserva.telefone?.takeIf { it.isNotBlank() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(start = if (alca != null) 6.dp else 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // O guia reordena também os pontos travados (igual ao Mapa de embarque).
        alca?.let { AlcaArrastar(it, fixo) }
        Text(
            text = reserva.hora?.take(5) ?: "—",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.width(52.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = reserva.embarque.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            // Reserva com "+ Pax" no painel: um contato por pax, igual ao web.
            val paxLinhas = paxDaReserva(reserva)
            if (paxLinhas.isNotEmpty()) {
                ListaPax(paxLinhas, modifier = Modifier.padding(top = 4.dp), tamanho = 12.sp)
            } else if (reserva.pax != null || telefone != null) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    reserva.pax?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    telefone?.let { TelefonePax(it, tamanho = 12.sp) }
                }
            }
        }
        Icon(
            painter = androidx.compose.ui.res.painterResource(R.drawable.ic_lucide_lock),
            contentDescription = "Bloqueado",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, top = 2.dp).size(18.dp),
        )
    }
}
