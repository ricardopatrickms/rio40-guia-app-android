package br.com.rio40graus.guiascale

import android.widget.Toast
import sh.calvin.reorderable.ReorderableColumn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.content.Intent
import android.net.Uri
import br.com.rio40graus.guiascale.rede.FormaPagamento
import br.com.rio40graus.guiascale.rede.IdiomaOpcao
import br.com.rio40graus.guiascale.rede.ItemPagamento
import br.com.rio40graus.guiascale.rede.CategoriasPax
import br.com.rio40graus.guiascale.rede.ItemPagamentoFornecedor
import br.com.rio40graus.guiascale.rede.ItemProdutoReserva
import br.com.rio40graus.guiascale.rede.ReservaVitrine
import br.com.rio40graus.guiascale.rede.PedidoQuantidadeReserva
import br.com.rio40graus.guiascale.rede.PedidoQuantidadesFornecedor
import br.com.rio40graus.guiascale.rede.MapaEmbarque
import br.com.rio40graus.guiascale.rede.TaxaGuiaMapa
import br.com.rio40graus.guiascale.rede.TaxaGuiaOpcao
import br.com.rio40graus.guiascale.rede.OcorrenciaMapa
import br.com.rio40graus.guiascale.rede.AtividadeDespesa
import br.com.rio40graus.guiascale.rede.DespesaSemPreco
import br.com.rio40graus.guiascale.rede.PedidoDespesaExtra
import br.com.rio40graus.guiascale.rede.PagamentoFornecedor
import br.com.rio40graus.guiascale.rede.ParcelaOpcao
import br.com.rio40graus.guiascale.rede.ParcialEmbarque
import br.com.rio40graus.guiascale.rede.ReservaEmbarque
import br.com.rio40graus.guiascale.rede.RespostaInicioEmbarque
import br.com.rio40graus.guiascale.rede.RespostaMotivos
import br.com.rio40graus.guiascale.rede.STATUS_CHECK_IN
import br.com.rio40graus.guiascale.rede.STATUS_NO_SHOW
import br.com.rio40graus.guiascale.rede.STATUS_PARCIAL
import br.com.rio40graus.guiascale.rede.STATUS_RESERVADO
import br.com.rio40graus.guiascale.rede.StatusReserva
import br.com.rio40graus.guiascale.rede.Sessao
import br.com.rio40graus.guiascale.ui.tema.FormaBotaoPequeno
import br.com.rio40graus.guiascale.ui.tema.FormaCartao
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.round

/**
 * Mapa de embarque do app — espelho do `MapaEmbarque.tsx` do web (visão do guia).
 *
 * Abas Em andamento / Finalizados, chip do tour, seções TOUR, FORNECEDORES,
 * EMBARQUES DO DIA, OCORRÊNCIAS e INFORMAÇÕES. O check-in de cada ponto reusa
 * o mesmo dialog do Geocheck-in.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TelaMapaEmbarque(
    aoCarregar: (data: String, aoTerminar: (List<MapaEmbarque>?, String?) -> Unit) -> Unit,
    aoOrdenarReservas: (mapaId: Int, ids: List<Int>, aoTerminar: (String?) -> Unit) -> Unit = { _, _, _ -> },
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
    aoSalvarTaxas: (mapaId: Int, taxIds: List<Int>, aoTerminar: (String?) -> Unit) -> Unit = { _, _, aoTerminar -> aoTerminar(null) },
    aoSalvarIdioma: (Int, Int, (String?) -> Unit) -> Unit,
    aoCarregarOcorrencias: (mapaId: Int, aoTerminar: (List<OcorrenciaMapa>?, String?) -> Unit) -> Unit,
    aoCriarOcorrencia: (mapaId: Int, relato: String, aoTerminar: (String?) -> Unit) -> Unit,
    aoEditarOcorrencia: (id: Int, relato: String, aoTerminar: (String?) -> Unit) -> Unit,
    aoExcluirOcorrencia: (id: Int, aoTerminar: (String?) -> Unit) -> Unit,
    aoCarregarAtividadesDespesa: ((List<AtividadeDespesa>?, String?) -> Unit) -> Unit = { it(emptyList(), null) },
    aoCarregarDespesasSemPreco: (
        atividadeId: Int,
        aoTerminar: (List<DespesaSemPreco>?, String?) -> Unit,
    ) -> Unit = { _, aoTerminar -> aoTerminar(emptyList(), null) },
    aoAdicionarDespesaExtra: (
        mapaId: Int,
        despesa: PedidoDespesaExtra,
        aoTerminar: (String?) -> Unit,
    ) -> Unit = { _, _, aoTerminar -> aoTerminar(null) },
    aoExcluirDespesaExtra: (id: Int, aoTerminar: (String?) -> Unit) -> Unit = { _, aoTerminar -> aoTerminar(null) },
    aoSalvarPagamentoFornecedor: (
        acertoFornecedorId: Int,
        itens: List<ItemPagamentoFornecedor>,
        aoTerminar: (String?) -> Unit,
    ) -> Unit,
    aoSalvarQuantidadesFornecedor: (
        acertoFornecedorId: Int,
        quantidades: PedidoQuantidadesFornecedor,
        aoTerminar: (String?) -> Unit,
    ) -> Unit = { _, _, aoTerminar -> aoTerminar(null) },
    aoSalvarQuantidadeReserva: (
        reservaId: Int,
        quantidades: PedidoQuantidadeReserva,
        aoTerminar: (String?) -> Unit,
    ) -> Unit = { _, _, aoTerminar -> aoTerminar(null) },
    aoCarregarNomeGuia: ((String?) -> Unit) -> Unit = {},
    aoCarregarProdutos: (
        mapaId: Int,
        aoTerminar: (List<ReservaVitrine>?, String?) -> Unit,
    ) -> Unit = { _, aoTerminar -> aoTerminar(null, null) },
    aoSalvarProdutos: (
        mapaId: Int,
        reservaId: Int,
        itens: List<ItemProdutoReserva>,
        aoTerminar: (String?) -> Unit,
    ) -> Unit = { _, _, _, aoTerminar -> aoTerminar(null) },
    /** Sessão de Geocheck-in (GPS) ativa — o mesmo estado do botão do Geocheck-in. */
    embarqueAtivo: Boolean = false,
    /** Liga/desliga o rastreio; mapaId do mapa em curso, ou null ao parar. */
    aoAlternarEmbarque: (mapaId: Int?) -> Unit = {},
    /**
     * Espelho da trava de um aparelho por vez. Sem isto o botão "Iniciar"
     * apareceria livre enquanto outro aparelho já detém a sessão.
     */
    aoCarregarStatusEmbarque: ((RespostaInicioEmbarque?) -> Unit) -> Unit = { it(null) },
) {
    val hojeIso = remember { dataIsoMapaHoje() }
    var dataSelecionada by remember { mutableStateOf(hojeIso) }
    var mostrarCalendario by remember { mutableStateOf(false) }
    var mapas by remember { mutableStateOf<List<MapaEmbarque>?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var carregando by remember { mutableStateOf(true) }
    var recarregar by remember { mutableStateOf(0) }
    var abaFinalizados by remember { mutableStateOf(false) }
    var mapaSelecionadoId by remember { mutableStateOf<Int?>(null) }
    var enviando by remember { mutableStateOf<Int?>(null) }
    var editando by remember { mutableStateOf<Pair<MapaEmbarque, ReservaEmbarque>?>(null) }
    var bloqueioOutroAparelho by remember { mutableStateOf<String?>(null) }
    var ocorrencias by remember { mutableStateOf<List<OcorrenciaMapa>>(emptyList()) }
    var relatoNovo by remember { mutableStateOf("") }
    var salvandoOcorrencia by remember { mutableStateOf(false) }
    var editandoOcorrenciaId by remember { mutableStateOf<Int?>(null) }
    var relatoEdicao by remember { mutableStateOf("") }
    var salvandoEdicao by remember { mutableStateOf(false) }
    var excluirOcorrenciaId by remember { mutableStateOf<Int?>(null) }
    var erroOcorrencia by remember { mutableStateOf<String?>(null) }
    var editandoFornecedor by remember { mutableStateOf<FornecedorUi?>(null) }
    var marcandoMeia by remember { mutableStateOf<FornecedorUi?>(null) }
    // "Faltou alguma despesa?": a despesa entra no acerto e volta em fornecedores.
    var adicionandoDespesa by remember { mutableStateOf(false) }
    // Taxas de acesso do dia (decisão do guia, por mapa).
    var taxasDialogAberto by remember { mutableStateOf(false) }
    var taxasSalvando by remember { mutableStateOf(false) }
    // Vitrine de produtos do mapa (mapaId → reservas que podem receber produto).
    var vitrine by remember { mutableStateOf<Pair<Int, List<ReservaVitrine>>?>(null) }
    var vitrineReservaId by remember { mutableStateOf<Int?>(null) }
    var produtosSalvando by remember { mutableStateOf(false) }
    val contextoTela = LocalContext.current
    // Só uma seção expansível aberta por vez (TOUR / FORNECEDORES / …).
    var secaoAbertaId by remember(mapaSelecionadoId) {
        mutableStateOf<String?>(SecaoMapaIds.TOUR)
    }
    var nomeGuia by remember {
        mutableStateOf(Sessao.nomeExibicao ?: "")
    }
    var meuUsuId by remember { mutableStateOf(Sessao.usuId) }

    val dataExibicao = remember(dataSelecionada) { formatarDataMapaBr(dataSelecionada) }
    val ehHoje = dataSelecionada == hojeIso
    val semNome = stringResource(R.string.conta_sem_nome)

    LaunchedEffect(Unit) {
        aoCarregarNomeGuia { nome ->
            nomeGuia = nome?.takeIf { it.isNotBlank() }
                ?: Sessao.nomeExibicao
                ?: semNome
            meuUsuId = Sessao.usuId
        }
    }

    fun sincronizarTrava() {
        if (Sessao.ehAdmin || !ehHoje) {
            bloqueioOutroAparelho = null
            return
        }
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

    fun aplicarMapas(resultado: List<MapaEmbarque>?) {
        mapas = resultado
        val lista = resultado.orEmpty()
        val emAndamento = lista.filter { !it.bloqueado }
        val finalizados = lista.filter { it.bloqueado }
        val alvo = if (abaFinalizados) finalizados else emAndamento
        if (alvo.none { it.id == mapaSelecionadoId }) {
            mapaSelecionadoId = alvo.firstOrNull()?.id
        }
    }

    /** Sem spinner de tela cheia — só atualiza os dados por baixo. */
    fun recarregarSilencioso() {
        aoCarregar(dataSelecionada) { resultado, falha ->
            if (resultado != null) aplicarMapas(resultado)
            if (falha != null) erro = falha
        }
    }

    fun atualizarStatusLocal(
        reservaId: Int,
        statusId: Int,
        parcial: Map<String, Int>?,
    ) {
        val nome = when (statusId) {
            STATUS_CHECK_IN -> "Check-in"
            STATUS_NO_SHOW -> "No show"
            STATUS_PARCIAL -> "Parcial"
            STATUS_RESERVADO -> "Reservado"
            else -> null
        }
        val parcialNovo = parcial?.let {
            ParcialEmbarque(
                adulto = it["adulto"] ?: 0,
                chd = it["chd"] ?: 0,
                infantil = it["infantil"] ?: 0,
                jovem = it["jovem"] ?: 0,
                idoso = it["idoso"] ?: 0,
            )
        }
        mapas = mapas?.map { mapa ->
            mapa.copy(
                reservas = mapa.reservas.map { r ->
                    if (r.id != reservaId) r
                    else r.copy(
                        status = StatusReserva(
                            id = statusId,
                            nome = nome ?: r.status?.nome,
                            cor = r.status?.cor,
                        ),
                        parcial = parcialNovo ?: r.parcial,
                    )
                },
            )
        }
    }

    LaunchedEffect(dataSelecionada, recarregar) {
        carregando = true
        erro = null
        aoCarregar(dataSelecionada) { resultado, falha ->
            aplicarMapas(resultado)
            erro = falha
            carregando = false
        }
    }

    /*
     * Tempo real (Reverb) — o mesmo do Geocheck-in / web (useRealtimeMapa).
     * Quando o painel altera a reserva, o aviso chega aqui e a tela rebusca
     * pela API sem spinner. Sem isto o guia só via a mudança no pull-to-refresh.
     */
    val idsMapas = remember(mapas) { mapas.orEmpty().map { it.id } }
    val canaisTempoReal = remember(idsMapas, meuUsuId) {
        buildList {
            idsMapas.distinct().sorted().forEach { add("mapa.$it") }
            meuUsuId?.let { add("guia.$it") }
        }
    }
    DisposableEffect(canaisTempoReal, dataSelecionada) {
        val conexao = br.com.rio40graus.guiascale.rede.TempoReal(canaisTempoReal) { _, evento, _ ->
            when (evento) {
                "reserva.atualizada", "acerto.atualizado", "mapa.atualizado" -> {
                    recarregarSilencioso()
                }
                "guia.inicio", "guia.encerramento" -> sincronizarTrava()
            }
        }
        conexao.ligar()
        onDispose { conexao.desligar() }
    }

    val todos = mapas.orEmpty()
    val emAndamento = remember(todos) { todos.filter { !it.bloqueado } }
    val finalizados = remember(todos) { todos.filter { it.bloqueado } }
    val daAba = if (abaFinalizados) finalizados else emAndamento
    val mapaAtual = daAba.firstOrNull { it.id == mapaSelecionadoId } ?: daAba.firstOrNull()

    /** Mapa dono do rastro — próximo ponto aberto, ou o primeiro do dia. */
    val mapaParaRastreio = remember(todos) {
        if (todos.isEmpty()) return@remember null
        val proximo = todos
            .flatMap { mapa -> mapa.reservas.map { mapa to it } }
            .filter { !statusEmbarqueResolvido(it.second.status?.id) }
            .minByOrNull { it.second.hora ?: "99:99" }
        proximo?.first?.id ?: todos.first().id
    }
    val reservasPendentes = remember(todos) {
        todos.sumOf { mapa ->
            mapa.reservas.count { !statusEmbarqueResolvido(it.status?.id) }
        }
    }
    val aoIniciarOuParar: () -> Unit = {
        if (embarqueAtivo) {
            if (reservasPendentes > 0) {
                Toast.makeText(
                    contextoTela,
                    contextoTela.getString(R.string.mapa_embarque_finalize_antes, reservasPendentes),
                    Toast.LENGTH_LONG,
                ).show()
            } else {
                aoAlternarEmbarque(null)
            }
        } else if (mapaParaRastreio != null) {
            aoAlternarEmbarque(mapaParaRastreio)
        }
    }

    val (paxPresentes, paxReservados) = remember(mapaAtual) {
        val reservas = mapaAtual?.reservas.orEmpty()
        val reservados = reservas.sumOf { it.adt + it.chd + it.inf + it.jovem + it.idoso }
        val presentes = reservas.sumOf { r -> paxPresentesDaReserva(r) }
        presentes to reservados
    }

    fun recarregarOcorrencias() {
        val id = mapaAtual?.id ?: return
        aoCarregarOcorrencias(id) { lista, falha ->
            if (lista != null) ocorrencias = lista
            if (falha != null) erroOcorrencia = falha
        }
    }

    LaunchedEffect(mapaAtual?.id, recarregar) {
        val id = mapaAtual?.id ?: return@LaunchedEffect
        aoCarregarOcorrencias(id) { lista, _ ->
            ocorrencias = lista.orEmpty()
        }
    }

    // A rota de produtos é do guia; o admin (somente leitura) fica sem a vitrine.
    fun recarregarProdutos() {
        val id = mapaAtual?.id ?: return
        if (Sessao.ehAdmin) return
        aoCarregarProdutos(id) { lista, _ ->
            if (lista != null) vitrine = id to lista
        }
    }

    LaunchedEffect(mapaAtual?.id, recarregar) { recarregarProdutos() }

    // Reservas com produto no passeio. Fora daqui = passeio sem produto (sem chip).
    val vitrineDoMapa: Map<Int, ReservaVitrine> = vitrine
        ?.takeIf { it.first == mapaAtual?.id }
        ?.second
        ?.associateBy { it.id }
        .orEmpty()

    /** quantidade × valor da vitrine; sem vitrine, o total que veio no mapa. */
    fun produtosValorDe(reserva: ReservaEmbarque): Double =
        vitrineDoMapa[reserva.id]?.valorTotal ?: reserva.produtos

    if (mostrarCalendario) {
        val estadoData = rememberDatePickerState(
            initialSelectedDateMillis = millisUtcMapa(dataSelecionada),
        )
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoData.selectedDateMillis?.let { dataSelecionada = isoDeMillisMapa(it) }
                    mostrarCalendario = false
                }) { Text(stringResource(R.string.confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarCalendario = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        ) { DatePicker(state = estadoData) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            carregando -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
            }

            erro != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(erro!!, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { recarregar++ }) {
                    Text(stringResource(R.string.embarque_recarregar))
                }
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp)
                    .padding(top = 8.dp, bottom = ESPACO_DA_BARRA + 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.mapa_embarque_titulo),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildString {
                            append(stringResource(R.string.mapa_embarque_guia))
                            append(' ')
                            append(nomeGuia.ifBlank { semNome })
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    )
                    Row(
                        modifier = Modifier
                            .clip(FormaBotaoPequeno)
                            .border(1.dp, MaterialTheme.colorScheme.outline, FormaBotaoPequeno)
                            .clickable { mostrarCalendario = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(dataExibicao, style = MaterialTheme.typography.labelLarge)
                        Icon(Icons.Filled.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                BotaoIniciarEmbarqueMapa(
                    ehHoje = ehHoje,
                    embarqueAtivo = embarqueAtivo,
                    temMapa = mapaParaRastreio != null,
                    bloqueioOutroAparelho = bloqueioOutroAparelho,
                    aoAlternar = aoIniciarOuParar,
                )

                LegendaAtrasoMapa(
                    paxPresentes = if (mapaAtual != null) paxPresentes else null,
                    paxReservados = if (mapaAtual != null) paxReservados else null,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AbaChip(
                        texto = stringResource(R.string.mapa_embarque_em_andamento, emAndamento.size),
                        ativa = !abaFinalizados,
                        aoClicar = {
                            abaFinalizados = false
                            mapaSelecionadoId = emAndamento.firstOrNull()?.id
                        },
                        modifier = Modifier.weight(1f),
                    )
                    AbaChip(
                        texto = stringResource(R.string.mapa_embarque_finalizados, finalizados.size),
                        ativa = abaFinalizados,
                        aoClicar = {
                            abaFinalizados = true
                            mapaSelecionadoId = finalizados.firstOrNull()?.id
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (daAba.isEmpty()) {
                    Cartao {
                        Box(
                            Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(R.string.mapa_embarque_sem_mapa),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        daAba.forEach { m ->
                            val pax = m.totais?.pax ?: m.ocupacao?.pax ?: m.reservas.sumOf { it.total ?: 0 }
                            val hora = m.reservas.mapNotNull { it.hora }.minOrNull()?.take(5) ?: "--:--"
                            val ativo = m.id == mapaAtual?.id
                            // Igual ao web: borda primary + fundo primary/10 + texto primary.
                            val formaChip = RoundedCornerShape(8.dp)
                            val corBorda = if (ativo) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                            val corFundo = if (ativo) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                            else MaterialTheme.colorScheme.surface
                            val corTexto = if (ativo) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                            val corSecundaria = if (ativo) MaterialTheme.colorScheme.primary.copy(alpha = 0.70f)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                            Row(
                                modifier = Modifier
                                    .clip(formaChip)
                                    .background(corFundo)
                                    .border(1.dp, corBorda, formaChip)
                                    .clickable { mapaSelecionadoId = m.id }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    m.tour.orEmpty().ifBlank { "Passeio" },
                                    color = corTexto,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (ativo) FontWeight.SemiBold else FontWeight.Medium,
                                )
                                if (m.eh_apoio) {
                                    Text(
                                        stringResource(R.string.mapa_embarque_apoio),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFEEE0FF))
                                            .border(1.dp, Color(0xFFC4B5FD), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF6D28D9),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Text(
                                    "· $hora · $pax pax",
                                    color = corSecundaria,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }

                    mapaAtual?.let { mapa ->
                        if (mapa.bloqueado) {
                            Text(
                                stringResource(R.string.mapa_embarque_acerto),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        // Seções arrastáveis (ordem local, persistida) — igual ao web.
                        val ctxSecoes = LocalContext.current
                        var ordemSecoes by remember { mutableStateOf(carregarOrdemSecoes(ctxSecoes)) }

                        val ctx = LocalContext.current
                        // Ordem do servidor (ordem_mapa_embarque); arrastável só
                        // quando não está bloqueado nem em modo admin (leitura).
                        val podeReordenar = !mapa.bloqueado && !Sessao.ehAdmin
                        var ordenadas by remember(mapa.id, mapa.reservas) {
                            mutableStateOf(mapa.reservas)
                        }
                        val capacidadeVeiculo = mapa.veiculo?.capacidade?.takeIf { it > 0 }
                        // Infantil não ocupa lugar no transporte — mesma conta da SecaoTour.
                        val lugaresOcupados = remember(mapa.reservas) {
                            val presentes = acumularPax(mapa.reservas.map { paxPresentesCategorias(it) })
                            presentes.total - presentes.inf
                        }

                        /*
                         * Embarques em sequência (igual ao web): o guia só abre a
                         * reserva seguinte depois de marcar o status da anterior.
                         * A da vez é a primeira ainda em aberto; as de trás ficam
                         * só com nome e endereço. Admin e acerto confirmado veem tudo.
                         */
                        val sequencial = !mapa.bloqueado && !Sessao.ehAdmin
                        val indiceDaVez = if (sequencial) {
                            ordenadas.indexOfFirst { !statusEmbarqueResolvido(it.status?.id) }
                        } else {
                            -1
                        }
                        // A última reserva ainda em aberto abre em popup, sem saída.
                        val reservaObrigatoria =
                            if (sequencial && indiceDaVez >= 0 && indiceDaVez == ordenadas.lastIndex) {
                                ordenadas[indiceDaVez]
                            } else {
                                null
                            }

                        // O card de cada reserva, reusado nos dois modos.
                        val cartao: @Composable (ReservaEmbarque, Modifier, Boolean, Boolean, Boolean) -> Unit =
                            { reserva, handle, travado, popup, fixo ->
                                if (travado) {
                                    CartaoEmbarqueTravado(reserva, handle)
                                } else
                                CartaoEmbarque(
                                    modoPopup = popup,
                                    fixo = fixo,
                                    abertoInicial = popup,
                                    reserva = reserva,
                                    dataMapa = dataSelecionada,
                                    bloqueado = mapa.bloqueado,
                                    enviando = enviando == reserva.id,
                                    aoEditar = { editando = mapa to reserva },
                                    aoTrocarStatus = { statusId, motivoId, parcial, aoTerminar ->
                                        enviando = reserva.id
                                        aoTrocarStatus(
                                            reserva.id,
                                            mapa.id,
                                            statusId,
                                            motivoId,
                                            parcial,
                                        ) { falha ->
                                            enviando = null
                                            aoTerminar(falha)
                                            if (falha == null) {
                                                atualizarStatusLocal(reserva.id, statusId, parcial)
                                                recarregarSilencioso()
                                            }
                                        }
                                    },
                                    aoCarregarMotivos = aoCarregarMotivos,
                                    capacidadeVeiculo = capacidadeVeiculo,
                                    lugaresOcupados = lugaresOcupados,
                                    produtosQtd = vitrineDoMapa[reserva.id]?.quantidadeTotal,
                                    produtosValor = produtosValorDe(reserva),
                                    aoAbrirProdutos = { vitrineReservaId = reserva.id },
                                    aoSalvarQuantidade = { quantidades, aoTerminar ->
                                        enviando = reserva.id
                                        aoSalvarQuantidadeReserva(reserva.id, quantidades) { falha ->
                                            enviando = null
                                            aoTerminar(falha)
                                            if (falha == null) recarregarSilencioso()
                                        }
                                    },
                                    dragHandleModifier = handle,
                                )
                            }

                        // Popup obrigatório da última reserva: sem voltar, sem tocar
                        // fora. Fecha sozinho quando o status é gravado (a reserva
                        // deixa de estar em aberto e reservaObrigatoria vira null).
                        if (reservaObrigatoria != null) {
                            Dialog(
                                onDismissRequest = {},
                                properties = DialogProperties(
                                    dismissOnBackPress = false,
                                    dismissOnClickOutside = false,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(12.dp)
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        "Último embarque",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        "Marque o status desta reserva para continuar.",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    key(reservaObrigatoria.id) {
                                        cartao(reservaObrigatoria, Modifier, false, true, false)
                                    }
                                }
                            }
                        }

                        val secaoDoMapa: @Composable (String, Modifier) -> Unit = { secaoId, handle ->
                            when (secaoId) {
                                SecaoMapaIds.TOUR -> SecaoExpansivel(
                            titulo = "${stringResource(R.string.mapa_embarque_tour)}: ${mapa.tour.orEmpty()}",
                            aberta = secaoAbertaId == SecaoMapaIds.TOUR,
                            aoAlternar = {
                                secaoAbertaId =
                                    if (secaoAbertaId == SecaoMapaIds.TOUR) null else SecaoMapaIds.TOUR
                            },
                            dragHandleModifier = handle,
                        ) { SecaoTour(mapa, produtosValor = ::produtosValorDe) }

                                SecaoMapaIds.FORNECEDORES -> SecaoExpansivel(
                            titulo = stringResource(R.string.mapa_embarque_fornecedores),
                            aberta = secaoAbertaId == SecaoMapaIds.FORNECEDORES,
                            aoAlternar = {
                                secaoAbertaId =
                                    if (secaoAbertaId == SecaoMapaIds.FORNECEDORES) null
                                    else SecaoMapaIds.FORNECEDORES
                            },
                            dragHandleModifier = handle,
                        ) {
                            SecaoFornecedores(
                                mapa = mapa,
                                aoInformarPagamento = { editandoFornecedor = it },
                                aoMarcarMeia = { marcandoMeia = it },
                                podeAdicionarDespesa = !mapa.bloqueado && !Sessao.ehAdmin,
                                aoAdicionarDespesa = { adicionandoDespesa = true },
                                aoExcluirDespesa = { acertoFornecedorId ->
                                    aoExcluirDespesaExtra(acertoFornecedorId) { falha ->
                                        if (falha == null) recarregarSilencioso()
                                    }
                                },
                            )
                        }

                                SecaoMapaIds.EMBARQUES -> SecaoExpansivel(
                            titulo = stringResource(R.string.mapa_embarque_embarques),
                            aberta = secaoAbertaId == SecaoMapaIds.EMBARQUES,
                            aoAlternar = {
                                secaoAbertaId =
                                    if (secaoAbertaId == SecaoMapaIds.EMBARQUES) null
                                    else SecaoMapaIds.EMBARQUES
                            },
                            dragHandleModifier = handle,
                        ) {
                            // Taxas de acesso do dia (decisão do guia) — no topo da lista,
                            // igual ao web: vale p/ todas as reservas do mapa.
                            mapa.taxa_guia?.takeIf { it.opcoes.isNotEmpty() }?.let { tg ->
                                CardTaxasDoDia(
                                    taxa = tg,
                                    habilitado = !mapa.bloqueado && !Sessao.ehAdmin,
                                    aoAbrir = { taxasDialogAberto = true },
                                )
                            }
                            if (mapa.reservas.isEmpty()) {
                                Text(
                                    stringResource(R.string.mapa_embarque_sem_embarque),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            } else {

                                if (podeReordenar) {
                                    ReorderableColumn(
                                        list = ordenadas,
                                        onSettle = { from, to ->
                                            // O primeiro ponto é fixo: não sai do lugar e nenhum
                                            // outro passa para o topo (a lista volta ao que era).
                                            if (from == 0 || to == 0) {
                                                if (from != to) {
                                                    Toast.makeText(
                                                        ctx,
                                                        "O primeiro ponto de embarque é fixo.",
                                                        Toast.LENGTH_SHORT,
                                                    ).show()
                                                }
                                                return@ReorderableColumn
                                            }
                                            val nova = ordenadas.toMutableList()
                                                .apply { add(to, removeAt(from)) }
                                            ordenadas = nova
                                            aoOrdenarReservas(mapa.id, nova.map { it.id }) { falha ->
                                                if (falha != null) {
                                                    ordenadas = mapa.reservas // reverte
                                                    Toast.makeText(ctx, falha, Toast.LENGTH_SHORT).show()
                                                } else {
                                                    recarregarSilencioso()
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) { indice, reserva, _ ->
                                        key(reserva.id) {
                                            cartao(
                                                reserva,
                                                // O primeiro ponto não tem alça: é fixo.
                                                if (indice == 0) Modifier else Modifier.draggableHandle(),
                                                sequencial && indiceDaVez >= 0 && indice > indiceDaVez,
                                                false,
                                                indice == 0,
                                            )
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ordenadas.forEachIndexed { indice, reserva ->
                                            key(reserva.id) {
                                                cartao(
                                                    reserva,
                                                    Modifier,
                                                    sequencial && indiceDaVez >= 0 && indice > indiceDaVez,
                                                    false,
                                                    indice == 0,
                                                )
                                            }
                                        }
                                    }
                                }

                            }
                        }

                                SecaoMapaIds.OCORRENCIAS -> SecaoExpansivel(
                            titulo = stringResource(R.string.mapa_embarque_ocorrencias),
                            aberta = secaoAbertaId == SecaoMapaIds.OCORRENCIAS,
                            aoAlternar = {
                                secaoAbertaId =
                                    if (secaoAbertaId == SecaoMapaIds.OCORRENCIAS) null
                                    else SecaoMapaIds.OCORRENCIAS
                            },
                            dragHandleModifier = handle,
                        ) {
                            SecaoOcorrencias(
                                ocorrencias = ocorrencias,
                                bloqueado = mapa.bloqueado,
                                relatoNovo = relatoNovo,
                                salvando = salvandoOcorrencia,
                                editandoId = editandoOcorrenciaId,
                                relatoEdicao = relatoEdicao,
                                salvandoEdicao = salvandoEdicao,
                                erro = erroOcorrencia,
                                meuUsuId = meuUsuId,
                                aoMudarRelato = { relatoNovo = it },
                                aoSalvar = {
                                    val texto = relatoNovo.trim()
                                    if (texto.isEmpty() || salvandoOcorrencia) return@SecaoOcorrencias
                                    salvandoOcorrencia = true
                                    erroOcorrencia = null
                                    aoCriarOcorrencia(mapa.id, texto) { falha ->
                                        salvandoOcorrencia = false
                                        if (falha == null) {
                                            relatoNovo = ""
                                            recarregarOcorrencias()
                                        } else {
                                            erroOcorrencia = falha
                                        }
                                    }
                                },
                                aoIniciarEdicao = { o ->
                                    editandoOcorrenciaId = o.id
                                    relatoEdicao = o.relato.orEmpty()
                                },
                                aoCancelarEdicao = {
                                    editandoOcorrenciaId = null
                                    relatoEdicao = ""
                                },
                                aoMudarEdicao = { relatoEdicao = it },
                                aoSalvarEdicao = { id ->
                                    val texto = relatoEdicao.trim()
                                    if (texto.isEmpty() || salvandoEdicao) return@SecaoOcorrencias
                                    salvandoEdicao = true
                                    erroOcorrencia = null
                                    aoEditarOcorrencia(id, texto) { falha ->
                                        salvandoEdicao = false
                                        if (falha == null) {
                                            editandoOcorrenciaId = null
                                            relatoEdicao = ""
                                            recarregarOcorrencias()
                                        } else {
                                            erroOcorrencia = falha
                                        }
                                    }
                                },
                                aoPedirExcluir = { excluirOcorrenciaId = it },
                            )
                        }

                                SecaoMapaIds.INFORMACOES -> SecaoExpansivel(
                            titulo = stringResource(R.string.mapa_embarque_informacoes),
                            aberta = secaoAbertaId == SecaoMapaIds.INFORMACOES,
                            aoAlternar = {
                                secaoAbertaId =
                                    if (secaoAbertaId == SecaoMapaIds.INFORMACOES) null
                                    else SecaoMapaIds.INFORMACOES
                            },
                            dragHandleModifier = handle,
                        ) {
                            // API ainda não envia info_importante (igual ao web).
                            Text(
                                stringResource(R.string.mapa_embarque_sem_info),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                            }
                        }

                        ReorderableColumn(
                            list = ordemSecoes,
                            onSettle = { from, to ->
                                val nova = ordemSecoes.toMutableList().apply { add(to, removeAt(from)) }
                                ordemSecoes = nova
                                salvarOrdemSecoes(ctxSecoes, nova)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) { _, secaoId, _ ->
                            key(secaoId) { secaoDoMapa(secaoId, Modifier.draggableHandle()) }
                        }
                    }
                }
            }
        }

        editando?.let { (mapaAberto, reserva) ->
            // Sempre lê o mapa fresco do estado — senão o realtime atualiza a
            // lista e o dialog continua com o snapshot antigo.
            val mapa = mapas.orEmpty().firstOrNull { it.id == mapaAberto.id } ?: mapaAberto
            val atual = mapa.reservas.firstOrNull { it.id == reserva.id } ?: reserva
            DialogCheckInEmbarque(
                // A conferência fecha contra o saldo + produtos, como no web
                // (PagamentosReserva recebe aReceber = totalNum).
                reserva = atual.copy(a_receber = atual.a_receber + produtosValorDe(atual)),
                nomeTour = mapa.tour,
                bloqueado = mapa.bloqueado,
                enviando = enviando == atual.id,
                acoes = AcoesCheckIn(
                    carregarMotivos = aoCarregarMotivos,
                    carregarFormas = aoCarregarFormas,
                    carregarParcelas = aoCarregarParcelas,
                    carregarIdiomas = aoCarregarIdiomas,
                    trocarStatus = { statusId, motivoId, parcial, aoTerminar ->
                        enviando = atual.id
                        aoTrocarStatus(atual.id, mapa.id, statusId, motivoId, parcial) { falha ->
                            enviando = null
                            aoTerminar(falha)
                        }
                    },
                    salvarPagamentos = { itens, aoTerminar ->
                        aoSalvarPagamentos(atual.id, itens, aoTerminar)
                    },
                    salvarIdioma = { idiomaId, aoTerminar ->
                        aoSalvarIdioma(atual.id, idiomaId, aoTerminar)
                    },
                ),
                aoFechar = { if (enviando != atual.id) editando = null },
                aoRecarregar = { recarregarSilencioso() },
            )
        }

        if (taxasDialogAberto) {
            mapaAtual?.taxa_guia?.let { tg ->
                DialogTaxasDoDia(
                    taxa = tg,
                    salvando = taxasSalvando,
                    aoFechar = { if (!taxasSalvando) taxasDialogAberto = false },
                    aoSalvar = { ids ->
                        val idMapa = mapaAtual?.id ?: return@DialogTaxasDoDia
                        taxasSalvando = true
                        aoSalvarTaxas(idMapa, ids) { falha ->
                            taxasSalvando = false
                            if (falha == null) {
                                taxasDialogAberto = false
                                recarregarSilencioso()
                                Toast.makeText(contextoTela, "Taxas do dia atualizadas.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(contextoTela, falha, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                )
            }
        }

        val mapaVitrine = mapaAtual
        val reservaVitrine = vitrineReservaId?.let { vitrineDoMapa[it] }
        if (mapaVitrine != null && reservaVitrine != null) {
            val idMapa = mapaVitrine.id
            val reservaId = reservaVitrine.id
            DialogProdutosReserva(
                reserva = reservaVitrine,
                bloqueado = mapaVitrine.bloqueado || Sessao.ehAdmin,
                salvando = produtosSalvando,
                aoFechar = { if (!produtosSalvando) vitrineReservaId = null },
                aoSalvar = { itens ->
                    produtosSalvando = true
                    aoSalvarProdutos(idMapa, reservaId, itens) { falha ->
                        produtosSalvando = false
                        if (falha == null) {
                            vitrineReservaId = null
                            recarregarProdutos()
                            recarregarSilencioso()
                            Toast.makeText(contextoTela, "Produtos gravados na reserva.", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(contextoTela, falha, Toast.LENGTH_LONG).show()
                        }
                    }
                },
            )
        }

        excluirOcorrenciaId?.let { idExcluir ->
            AlertDialog(
                onDismissRequest = { excluirOcorrenciaId = null },
                title = { Text(stringResource(R.string.mapa_embarque_excluir_titulo)) },
                text = { Text(stringResource(R.string.mapa_embarque_excluir_texto)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            aoExcluirOcorrencia(idExcluir) { falha ->
                                if (falha == null) {
                                    excluirOcorrenciaId = null
                                    if (editandoOcorrenciaId == idExcluir) {
                                        editandoOcorrenciaId = null
                                        relatoEdicao = ""
                                    }
                                    recarregarOcorrencias()
                                } else {
                                    erroOcorrencia = falha
                                    excluirOcorrenciaId = null
                                }
                            }
                        },
                    ) { Text(stringResource(R.string.confirmar)) }
                },
                dismissButton = {
                    TextButton(onClick = { excluirOcorrenciaId = null }) {
                        Text(stringResource(R.string.cancelar))
                    }
                },
            )
        }

        editandoFornecedor?.let { forn ->
            val acertoId = forn.acertoFornecedorId ?: return@let
            DialogPagamentoFornecedor(
                empresa = forn.empresa,
                total = forn.total ?: 0.0,
                pagamentosIniciais = forn.pagamentos,
                aoCarregarFormas = aoCarregarFormas,
                aoCarregarParcelas = aoCarregarParcelas,
                aoSalvar = { itens, aoTerminar ->
                    aoSalvarPagamentoFornecedor(acertoId, itens, aoTerminar)
                },
                aoFechar = { editandoFornecedor = null },
                aoRecarregar = { recarregarSilencioso() },
            )
        }

        marcandoMeia?.let { forn ->
            val acertoId = forn.acertoFornecedorId ?: return@let
            val reservado = forn.gerado ?: return@let
            DialogMeiaFornecedor(
                empresa = forn.empresa,
                reservado = reservado,
                atual = CategoriasPax(
                    adt = forn.adt ?: 0,
                    chd = forn.chd ?: 0,
                    inf = forn.inf ?: 0,
                    jovem = forn.jovem ?: 0,
                    idoso = forn.idoso ?: 0,
                ),
                aoSalvar = { quantidades, aoTerminar ->
                    aoSalvarQuantidadesFornecedor(acertoId, quantidades, aoTerminar)
                },
                aoFechar = { marcandoMeia = null },
                aoRecarregar = { recarregarSilencioso() },
            )
        }

        if (adicionandoDespesa) {
            mapaAtual?.id?.let { mapaId ->
                DialogDespesaExtra(
                    aoCarregarAtividades = aoCarregarAtividadesDespesa,
                    aoCarregarDespesas = aoCarregarDespesasSemPreco,
                    aoAdicionar = { despesa, aoTerminar ->
                        aoAdicionarDespesaExtra(mapaId, despesa) { falha ->
                            if (falha == null) recarregarSilencioso()
                            aoTerminar(falha)
                        }
                    },
                    aoFechar = { adicionandoDespesa = false },
                )
            }
        }
    }
}

/** Espelho do `OcorrenciasSection.tsx` do web. */
@Composable
private fun SecaoOcorrencias(
    ocorrencias: List<OcorrenciaMapa>,
    bloqueado: Boolean,
    relatoNovo: String,
    salvando: Boolean,
    editandoId: Int?,
    relatoEdicao: String,
    salvandoEdicao: Boolean,
    erro: String?,
    meuUsuId: Int?,
    aoMudarRelato: (String) -> Unit,
    aoSalvar: () -> Unit,
    aoIniciarEdicao: (OcorrenciaMapa) -> Unit,
    aoCancelarEdicao: () -> Unit,
    aoMudarEdicao: (String) -> Unit,
    aoSalvarEdicao: (Int) -> Unit,
    aoPedirExcluir: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Admin é somente leitura: vê as ocorrências, mas não registra.
        if (!bloqueado && !Sessao.ehAdmin) {
            OutlinedTextField(
                value = relatoNovo,
                onValueChange = aoMudarRelato,
                placeholder = { Text(stringResource(R.string.mapa_embarque_relato_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5,
                enabled = !salvando,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = aoSalvar,
                    enabled = relatoNovo.isNotBlank() && !salvando,
                ) {
                    if (salvando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.mapa_embarque_salvando_relato))
                    } else {
                        Text(stringResource(R.string.mapa_embarque_salvar_relato))
                    }
                }
            }
        }

        erro?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        if (ocorrencias.isEmpty()) {
            Text(
                stringResource(R.string.mapa_embarque_sem_ocorrencia),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ocorrencias.forEach { o ->
                    val resolvida = o.status.equals("RESOLVIDA", ignoreCase = true)
                    val podeEditar = !bloqueado && !resolvida && !Sessao.ehAdmin &&
                        meuUsuId != null && o.usuario_id == meuUsuId
                    val editando = editandoId == o.id

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val criadoFmt = formatarDataOcorrencia(o.data_adicionado)
                            val alteradoFmt = formatarDataOcorrencia(o.data_alterado)
                            val criado = parseDataOcorrencia(o.data_adicionado)
                            val alterado = parseDataOcorrencia(o.data_alterado)
                            val editadoSufixo = if (
                                criado != null && alterado != null &&
                                alterado.time - criado.time > 60_000 &&
                                alteradoFmt != null
                            ) {
                                stringResource(R.string.mapa_embarque_editado_em, alteradoFmt)
                            } else {
                                ""
                            }
                            val resolvidaSufixo = if (resolvida) {
                                " · ${stringResource(R.string.mapa_embarque_resolvida)}"
                            } else {
                                ""
                            }
                            Text(
                                buildString {
                                    append(o.autor_nome?.takeIf { it.isNotBlank() } ?: "—")
                                    if (criadoFmt != null) {
                                        append(" · ")
                                        append(criadoFmt)
                                    }
                                    append(editadoSufixo)
                                    append(resolvidaSufixo)
                                },
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (resolvida) Color(0xFF059669)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (podeEditar) {
                                if (editando) {
                                    IconButton(
                                        onClick = { aoSalvarEdicao(o.id) },
                                        enabled = relatoEdicao.isNotBlank() && !salvandoEdicao,
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        if (salvandoEdicao) {
                                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = stringResource(R.string.confirmar),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = aoCancelarEdicao,
                                        enabled = !salvandoEdicao,
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Close,
                                            contentDescription = stringResource(R.string.cancelar),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = { aoIniciarEdicao(o) },
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Edit,
                                            contentDescription = stringResource(R.string.mapa_embarque_editar_ocorrencia),
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { aoPedirExcluir(o.id) },
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = stringResource(R.string.mapa_embarque_excluir_ocorrencia),
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                        if (editando) {
                            OutlinedTextField(
                                value = relatoEdicao,
                                onValueChange = aoMudarEdicao,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                minLines = 4,
                                enabled = !salvandoEdicao,
                            )
                        } else {
                            Text(
                                o.relato.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun parseDataOcorrencia(valor: String?): Date? {
    if (valor.isNullOrBlank()) return null
    val bruto = valor.trim()
    val candidatos = listOf(bruto, bruto.replace(' ', 'T'))
    val formatos = listOf(
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd",
    )
    for (texto in candidatos) {
        for (padrao in formatos) {
            val data = runCatching {
                SimpleDateFormat(padrao, Locale.US).apply { isLenient = true }.parse(texto)
            }.getOrNull()
            if (data != null) return data
        }
    }
    return null
}

private fun formatarDataOcorrencia(valor: String?): String? {
    val data = parseDataOcorrencia(valor) ?: return null
    return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(data)
}

/** Igual a `presentes()` / `reservados()` do web (paxDaReserva.ts). */
private data class PaxPorCategoria(
    val adt: Int = 0,
    val chd: Int = 0,
    val inf: Int = 0,
    val jovem: Int = 0,
    val idoso: Int = 0,
) {
    val total: Int get() = adt + chd + inf + jovem + idoso
}

private fun paxReservadosDaReserva(r: ReservaEmbarque): PaxPorCategoria =
    PaxPorCategoria(r.adt, r.chd, r.inf, r.jovem, r.idoso)

private fun paxPresentesCategorias(
    r: ReservaEmbarque,
    statusId: Int? = r.status?.id,
): PaxPorCategoria {
    if (statusId == STATUS_NO_SHOW) return PaxPorCategoria()
    val total = paxReservadosDaReserva(r)
    if (statusId != STATUS_PARCIAL) return total
    val p = r.parcial
    return PaxPorCategoria(
        adt = maxOf(0, r.adt - (p?.adulto ?: 0)),
        chd = maxOf(0, r.chd - (p?.chd ?: 0)),
        inf = maxOf(0, r.inf - (p?.infantil ?: 0)),
        jovem = maxOf(0, r.jovem - (p?.jovem ?: 0)),
        idoso = maxOf(0, r.idoso - (p?.idoso ?: 0)),
    )
}

/** Igual a `presentes()` do web (paxDaReserva.ts), usando ids de status da API. */
private fun paxPresentesDaReserva(r: ReservaEmbarque): Int = paxPresentesCategorias(r).total

private fun acumularPax(lista: List<PaxPorCategoria>): PaxPorCategoria {
    var adt = 0
    var chd = 0
    var inf = 0
    var jovem = 0
    var idoso = 0
    lista.forEach {
        adt += it.adt
        chd += it.chd
        inf += it.inf
        jovem += it.jovem
        idoso += it.idoso
    }
    return PaxPorCategoria(adt, chd, inf, jovem, idoso)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LegendaAtrasoMapa(
    paxPresentes: Int? = null,
    paxReservados: Int? = null,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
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
                text = stringResource(R.string.mapa_embarque_legenda_atraso),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ChipAtraso(
            texto = stringResource(R.string.embarque_atraso_ate_15),
            bolinha = Color(0xFF3B82F6),
            fundo = Color(0xFFDBEAFE),
            textoCor = Color(0xFF1E40AF),
            borda = Color(0xFF93C5FD),
        )
        ChipAtraso(
            texto = stringResource(R.string.embarque_atraso_acima_15),
            bolinha = Color(0xFFEF4444),
            fundo = Color(0xFFFEE2E2),
            textoCor = Color(0xFFB91C1C),
            borda = Color(0xFFFCA5A5),
        )
        if (paxPresentes != null && paxReservados != null) {
            Text(
                stringResource(R.string.mapa_embarque_pax, paxPresentes, paxReservados),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFDCFCE7))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                color = Color(0xFF15803D),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ChipAtraso(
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
private fun SecaoTour(
    mapa: MapaEmbarque,
    /** Produtos da reserva (quantidade × valor), somados por cima do saldo. */
    produtosValor: (ReservaEmbarque) -> Double = { it.produtos },
) {
    val reservas = mapa.reservas
    val paxPresentes = remember(reservas) {
        acumularPax(reservas.map { paxPresentesCategorias(it) })
    }
    val paxReservados = remember(reservas) {
        acumularPax(reservas.map { paxReservadosDaReserva(it) })
    }
    val totalPresentes = paxPresentes.total
    val totalReservados = paxReservados.total
    // Infantil não ocupa lugar (regra do web / cliente).
    val capacidadeVeiculo = mapa.veiculo?.capacidade?.takeIf { it > 0 }
    val lugaresOcupados = totalPresentes - paxPresentes.inf
    val vagasLivres = capacidadeVeiculo?.let { it - lugaresOcupados }

    val saida = reservas.mapNotNull { it.hora }.minOrNull()?.take(5) ?: "--:--"
    // Igual ao web (MapaEmbarque.tsx): a_receber já inclui taxas de cais;
    // só se soma a taxa de cartão dos pagamentos lançados (taxaCartaoLancada)
    // e os produtos, que ficam fora do saldo.
    val totalAReceber = reservas.sumOf { r ->
        r.a_receber + r.pagamentos.sumOf { it.taxa } + produtosValor(r)
    }
    val porForma = mutableMapOf<String, Double>()
    var totalRecebido = 0.0
    reservas.forEach { r ->
        r.pagamentos.forEach { p ->
            // Valor na máquina = base + taxa, como rotuloDoPagamento no web.
            val naMaquina = p.valor + p.taxa
            val nome = listOfNotNull(p.tipo, p.forma).joinToString(" - ").ifBlank { "Pagamento" }
            porForma[nome] = (porForma[nome] ?: 0.0) + naMaquina
            totalRecebido += naMaquina
        }
    }
    val saldo = round2(totalAReceber - totalRecebido)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                buildString {
                    append(stringResource(R.string.mapa_embarque_ocupacao))
                    append(' ')
                    append(totalPresentes)
                    if (totalPresentes != totalReservados) {
                        append(stringResource(R.string.mapa_embarque_ocupacao_de, totalReservados))
                    }
                },
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        vagasLivres?.let { livres ->
            val capacidade = capacidadeVeiculo!!
            val (fundo, textoCor, borda) = when {
                livres < 0 -> Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), Color(0xFFFCA5A5))
                livres == 0 -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFFCD34D))
                else -> Triple(Color(0xFFDCFCE7), Color(0xFF15803D), Color(0xFF86EFAC))
            }
            val rotulo = when {
                livres < 0 -> stringResource(
                    R.string.mapa_embarque_capacidade_veiculo_acima,
                    capacidade,
                    -livres,
                )
                livres == 0 -> stringResource(
                    R.string.mapa_embarque_capacidade_veiculo_lotado,
                    capacidade,
                )
                livres == 1 -> stringResource(
                    R.string.mapa_embarque_capacidade_veiculo_livre,
                    capacidade,
                    livres,
                )
                else -> stringResource(
                    R.string.mapa_embarque_capacidade_veiculo_livres,
                    capacidade,
                    livres,
                )
            }
            Text(
                text = rotulo.uppercase(Locale.getDefault()),
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, borda, RoundedCornerShape(4.dp))
                    .background(fundo)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                color = textoCor,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                softWrap = false,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LinhaCyanComReferencia(
                stringResource(R.string.mapa_embarque_adultos),
                paxPresentes.adt,
                paxReservados.adt,
            )
            LinhaCyanComReferencia(
                stringResource(R.string.mapa_embarque_chd),
                paxPresentes.chd,
                paxReservados.chd,
            )
            LinhaCyanComReferencia(
                stringResource(R.string.mapa_embarque_inf),
                paxPresentes.inf,
                paxReservados.inf,
            )
        }
        if (paxPresentes.jovem > 0 || paxPresentes.idoso > 0 ||
            paxReservados.jovem > 0 || paxReservados.idoso > 0
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinhaCyanComReferencia(
                    stringResource(R.string.mapa_embarque_jovem),
                    paxPresentes.jovem,
                    paxReservados.jovem,
                )
                LinhaCyanComReferencia(
                    stringResource(R.string.mapa_embarque_idoso),
                    paxPresentes.idoso,
                    paxReservados.idoso,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LinhaCyan(stringResource(R.string.mapa_embarque_saida), saida)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Spacer(Modifier.height(6.dp))
        LinhaCyan(stringResource(R.string.mapa_embarque_total_receber), dinheiro(totalAReceber))
        if (porForma.isNotEmpty()) {
            LinhaCyan(stringResource(R.string.mapa_embarque_total_recebido), dinheiro(totalRecebido))
            porForma.forEach { (nome, valor) ->
                Text(
                    "$nome: ${dinheiro(valor)}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        LinhaCyan(
            stringResource(R.string.mapa_embarque_saldo_receber),
            dinheiro(saldo),
            destaque = saldo > 0.009,
        )
        mapa.caixa?.let { caixa ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinhaCyan(stringResource(R.string.mapa_embarque_saldo_cash), dinheiro(caixa.saldo))
                Spacer(Modifier.width(4.dp))
                Text(
                    stringResource(R.string.mapa_embarque_saldo_cash_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SecaoFornecedores(
    mapa: MapaEmbarque,
    aoInformarPagamento: (FornecedorUi) -> Unit,
    aoMarcarMeia: (FornecedorUi) -> Unit = {},
    podeAdicionarDespesa: Boolean = false,
    aoAdicionarDespesa: () -> Unit = {},
    /** Recebe o acerto_fornecedor_id da despesa que o guia lançou. */
    aoExcluirDespesa: (Int) -> Unit = {},
) {
    // Mesma montagem do web (`paraFornecedores`): transporte do mapa + demais.
    val fornecedoresUi = remember(mapa) { fornecedoresDoMapa(mapa) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (fornecedoresUi.isEmpty()) {
            Text(
                stringResource(R.string.mapa_embarque_sem_fornecedor),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            fornecedoresUi.forEach { f ->
                BlocoFornecedor(
                    f = f,
                    bloqueado = mapa.bloqueado,
                    aoInformarPagamento = { aoInformarPagamento(f) },
                    aoMarcarMeia = { aoMarcarMeia(f) },
                    aoExcluir = f.acertoFornecedorId
                        ?.takeIf { f.podeExcluir && podeAdicionarDespesa }
                        ?.let { id -> { aoExcluirDespesa(id) } },
                )
            }
        }

        // "Faltou alguma despesa?" — mesmo bloco do web (`AdicionarDespesa`).
        if (podeAdicionarDespesa) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    stringResource(R.string.despesa_extra_faltou),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.despesa_extra_adicionar),
                    modifier = Modifier.clickable(onClick = aoAdicionarDespesa),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                )
            }
        }

        // Rodapé igual ao web (`MapaEmbarque.tsx`): TOTAL PAGO / SALDO vêm de
        // `payment_method` via parsePaymentMethod. No adapter (`paraFornecedores`)
        // esse campo é sempre null — o pago real mora em `pagamentos` e só
        // aparece no card ("Ver pagamentos · pago …"). Espelhar o web aqui.
        val totalAPagar = fornecedoresUi.sumOf { it.total ?: 0.0 }
        val totalPago = 0.0
        val saldo = round2(totalAPagar - totalPago)
        if (fornecedoresUi.isNotEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                LinhaCyan(stringResource(R.string.mapa_embarque_valor_pagar), dinheiro(totalAPagar))
                LinhaCyan(
                    stringResource(R.string.mapa_embarque_saldo_pagar),
                    dinheiro(saldo),
                    destaque = saldo > 0.009,
                )
            }
        }
    }
}

/**
 * Espelho de `paraFornecedores` no web: 1º o transporte do mapa, depois a lista.
 */
private fun fornecedoresDoMapa(mapa: MapaEmbarque): List<FornecedorUi> {
    val temTransporte = !mapa.fornecedor.isNullOrBlank() ||
        mapa.motorista?.nome != null ||
        mapa.veiculo?.modelo != null
    val demais = mapa.fornecedores.mapIndexed { i, f ->
        FornecedorUi(
            id = "forn-$i",
            ehTransporte = false,
            empresa = f.nome ?: "—",
            atividade = f.atividade,
            contato = null,
            motorista = null,
            telefone = null,
            carroModelo = null,
            capacidade = null,
            placa = null,
            pax = f.pax,
            total = f.valor,
            observacao = f.descricao,
            acertoFornecedorId = f.acerto_fornecedor_id,
            permitePagamento = f.permite_pagamento,
            podeExcluir = f.pode_excluir,
            pagamentos = f.pagamentos,
            adt = f.adt,
            chd = f.chd,
            inf = f.inf,
            jovem = f.jovem,
            idoso = f.idoso,
            gerado = f.gerado,
        )
    }
    if (!temTransporte) return demais

    val transporte = mapa.transporte_despesa
    val totalTransporte = when {
        transporte != null -> transporte.valor
        (mapa.totais?.a_pagar ?: 0.0) > 0 -> mapa.totais!!.a_pagar
        else -> null
    }
    val carro = listOfNotNull(mapa.veiculo?.tipo, mapa.veiculo?.modelo)
        .joinToString(" · ")
        .ifBlank { null }

    val linhaTransporte = FornecedorUi(
        id = "transporte",
        ehTransporte = true,
        empresa = mapa.fornecedor ?: "—",
        atividade = mapa.tour,
        contato = mapa.motorista?.nome,
        motorista = mapa.motorista?.nome,
        telefone = mapa.motorista?.telefone,
        carroModelo = carro,
        capacidade = mapa.veiculo?.capacidade?.toString(),
        placa = mapa.veiculo?.placa,
        pax = mapa.totais?.pax,
        total = totalTransporte,
        observacao = transporte?.descricao,
        acertoFornecedorId = transporte?.acerto_fornecedor_id?.takeIf { it > 0 },
        permitePagamento = transporte?.permite_pagamento != false && transporte != null,
        pagamentos = transporte?.pagamentos.orEmpty(),
    )
    return listOf(linhaTransporte) + demais
}

private data class FornecedorUi(
    val id: String,
    val ehTransporte: Boolean,
    val empresa: String,
    val atividade: String?,
    val contato: String?,
    val motorista: String?,
    val telefone: String?,
    val carroModelo: String?,
    val capacidade: String?,
    val placa: String?,
    val pax: Int?,
    val total: Double?,
    val observacao: String?,
    val acertoFornecedorId: Int?,
    val permitePagamento: Boolean,
    val pagamentos: List<PagamentoFornecedor>,
    /** Despesa que este guia lançou ("Faltou alguma despesa?"), sem pagamento. */
    val podeExcluir: Boolean = false,
    // Breakdown por categoria e o "reservado (gerado)" — só na cobrança por
    // pessoa. Nulo no transporte e nas despesas por serviço.
    val adt: Int? = null,
    val chd: Int? = null,
    val inf: Int? = null,
    val jovem: Int? = null,
    val idoso: Int? = null,
    val gerado: CategoriasPax? = null,
)

@Composable
private fun BlocoFornecedor(
    f: FornecedorUi,
    bloqueado: Boolean,
    aoInformarPagamento: () -> Unit,
    aoMarcarMeia: () -> Unit = {},
    /** Só na despesa que o guia lançou; null esconde a lixeira. */
    aoExcluir: (() -> Unit)? = null,
) {
    // Admin é somente leitura: não lança pagamento a fornecedor.
    val podeLancar = f.acertoFornecedorId != null && f.permitePagamento && !bloqueado && !Sessao.ehAdmin
    val pago = f.pagamentos.sumOf { it.valor }
    val total = f.total ?: 0.0

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (aoExcluir != null) {
            var confirmar by remember { mutableStateOf(false) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    LinhaCampo(stringResource(R.string.mapa_embarque_empresa), f.empresa)
                }
                IconButton(onClick = { confirmar = true }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.despesa_extra_excluir),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            // Confirma antes de tirar do acerto; com pagamento, avisa que sai junto.
            if (confirmar) {
                AlertDialog(
                    onDismissRequest = { confirmar = false },
                    title = { Text(stringResource(R.string.despesa_extra_excluir_titulo)) },
                    text = {
                        Text(
                            if (pago > 0.009) {
                                stringResource(R.string.despesa_extra_excluir_com_pagamento, f.empresa, dinheiro(pago))
                            } else {
                                f.empresa
                            },
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmar = false
                            aoExcluir()
                        }) { Text(stringResource(R.string.despesa_extra_excluir_botao)) }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmar = false }) { Text(stringResource(R.string.cancelar)) }
                    },
                )
            }
        } else {
            LinhaCampo(stringResource(R.string.mapa_embarque_empresa), f.empresa)
        }
        if (!f.ehTransporte) {
            f.atividade?.takeIf { it.isNotBlank() }?.let {
                LinhaCampo(stringResource(R.string.mapa_embarque_atividade), it)
            }
        }
        f.contato?.takeIf { it.isNotBlank() }?.let {
            LinhaCampo(stringResource(R.string.mapa_embarque_contato), it)
        }
        if (f.motorista != null) {
            LinhaCampo(
                stringResource(R.string.mapa_embarque_motorista_rotulo),
                f.motorista,
            )
        }
        if (f.telefone != null) {
            LinhaCampo(
                stringResource(R.string.mapa_embarque_telefone_rotulo),
                f.telefone,
            )
        }
        if (f.carroModelo != null) {
            LinhaCampo(
                stringResource(R.string.mapa_embarque_carro_rotulo),
                f.carroModelo,
            )
        }
        if (f.capacidade != null) {
            LinhaCampo(stringResource(R.string.mapa_embarque_capacidade), f.capacidade)
        }
        f.placa?.takeIf { it.isNotBlank() }?.let {
            LinhaCampo(stringResource(R.string.mapa_embarque_placa), it)
        }
        f.pax?.let {
            LinhaCampo(stringResource(R.string.mapa_embarque_qtd_pax), it.toString())
        }
        // Breakdown por categoria (só cobrança por pessoa). Clicável para marcar
        // quem pagou meia (jovem/idoso), como no web.
        if (f.gerado != null) {
            val balde = f.gerado.adt + f.gerado.chd + f.gerado.inf + f.gerado.jovem + f.gerado.idoso
            val podeEditarMeia = f.acertoFornecedorId != null && f.permitePagamento &&
                !bloqueado && !Sessao.ehAdmin && balde > 0
            LinhaBreakdownMeia(f = f, podeEditar = podeEditarMeia, aoClicar = aoMarcarMeia)
        }
        if (f.total != null) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (podeLancar) Modifier.clickable(onClick = aoInformarPagamento)
                        else Modifier,
                    ),
                text = buildString {
                    append(stringResource(R.string.mapa_embarque_total))
                    append(' ')
                    append(dinheiro(f.total))
                },
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        if (podeLancar) {
            val falta = round2(total - pago)
            Text(
                text = when {
                    pago > 0 && falta > 0.005 -> stringResource(
                        R.string.mapa_embarque_ver_pagamentos_falta,
                        dinheiro(pago),
                        dinheiro(falta),
                    )
                    pago > 0 -> stringResource(R.string.mapa_embarque_ver_pagamentos, dinheiro(pago))
                    else -> stringResource(R.string.mapa_embarque_informar_pagamento)
                },
                modifier = Modifier.clickable(onClick = aoInformarPagamento),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
            )
        }
        // Igual ao web (`s.observations`): descrição abaixo do pagamento.
        // No acerto a API manda atividade === descricao; não filtrar isso,
        // senão some o texto que o guia lê embaixo de "Informar pagamento".
        f.observacao?.takeIf { it.isNotBlank() }?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LinhaCampo(
    rotulo: String,
    valor: String,
    valorSublinhado: Boolean = false,
) {
    Row {
        Text(
            rotulo,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            valor,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            textDecoration = if (valorSublinhado) TextDecoration.Underline else null,
        )
    }
}

/**
 * Linha ADT/CHD/INF (+ JOVEM/IDOSO) do fornecedor por pessoa.
 *
 * Espelha o web: JOVEM/IDOSO só aparecem quando têm valor ou quando dá para
 * editar. Quando clicável, ganha um fundo de destaque e abre a marcação de meia.
 */
@Composable
private fun LinhaBreakdownMeia(
    f: FornecedorUi,
    podeEditar: Boolean,
    aoClicar: () -> Unit,
) {
    val mostraMeia = (f.jovem ?: 0) > 0 || (f.idoso ?: 0) > 0 || podeEditar
    val texto = buildAnnotatedString {
        fun par(rotulo: String, valor: Int, comEspaco: Boolean = true) {
            if (comEspaco) append("  ")
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("$rotulo: ") }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(valor.toString()) }
        }
        par("ADT", f.adt ?: 0, comEspaco = false)
        par("CHD", f.chd ?: 0)
        par("INF", f.inf ?: 0)
        if (mostraMeia) {
            par("JOVEM", f.jovem ?: 0)
            par("IDOSO", f.idoso ?: 0)
        }
    }
    val modificador = if (podeEditar) {
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            .clickable(onClick = aoClicar)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    } else {
        Modifier
    }
    Text(
        texto,
        modifier = modificador,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium,
    )
}

/**
 * "Quem pagou meia" — mesma pegada do parcial: Categoria / Reservado / Meia.
 *
 * O guia distribui os pax reservados entre as categorias; a soma tem que ser
 * igual ao reservado. Só as quantidades vão à API, que recalcula o valor.
 */
@Composable
private fun DialogMeiaFornecedor(
    empresa: String,
    reservado: CategoriasPax,
    atual: CategoriasPax,
    aoSalvar: (PedidoQuantidadesFornecedor, (String?) -> Unit) -> Unit,
    aoFechar: () -> Unit,
    aoRecarregar: () -> Unit,
) {
    val balde = reservado.adt + reservado.chd + reservado.inf + reservado.jovem + reservado.idoso
    // Abre com o que já foi definido; se ainda não há nada, parte do reservado.
    val inicio = if (atual.adt + atual.chd + atual.inf + atual.jovem + atual.idoso > 0) atual else reservado
    var adt by remember { mutableStateOf(inicio.adt.toString()) }
    var chd by remember { mutableStateOf(inicio.chd.toString()) }
    var inf by remember { mutableStateOf(inicio.inf.toString()) }
    var jovem by remember { mutableStateOf(inicio.jovem.toString()) }
    var idoso by remember { mutableStateOf(inicio.idoso.toString()) }
    var salvando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    fun n(v: String) = v.toIntOrNull() ?: 0
    val soma = n(adt) + n(chd) + n(inf) + n(jovem) + n(idoso)
    val invalido = soma != balde

    AlertDialog(
        onDismissRequest = { if (!salvando) aoFechar() },
        title = { Text(stringResource(R.string.mapa_meia_titulo, empresa)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row {
                    Text(
                        stringResource(R.string.mapa_meia_categoria),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.mapa_meia_reservado),
                        modifier = Modifier.padding(end = 8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.mapa_meia_meia),
                        modifier = Modifier.width(80.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                listOf(
                    Triple("ADT", reservado.adt, adt to { v: String -> adt = v }),
                    Triple("CHD", reservado.chd, chd to { v: String -> chd = v }),
                    Triple("INF", reservado.inf, inf to { v: String -> inf = v }),
                    Triple("Jovem", reservado.jovem, jovem to { v: String -> jovem = v }),
                    Triple("Idoso", reservado.idoso, idoso to { v: String -> idoso = v }),
                ).forEach { (rotulo, res, campo) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(rotulo, modifier = Modifier.weight(1f))
                        Text("$res", modifier = Modifier.padding(end = 8.dp))
                        OutlinedTextField(
                            value = campo.first,
                            onValueChange = { campo.second(it.filter { c -> c.isDigit() }) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(80.dp),
                        )
                    }
                }
                if (invalido) {
                    Text(
                        if (soma < balde) {
                            stringResource(R.string.mapa_meia_falta, balde, balde - soma)
                        } else {
                            stringResource(R.string.mapa_meia_excede, balde)
                        },
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                erro?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !invalido && !salvando,
                onClick = {
                    salvando = true
                    erro = null
                    aoSalvar(
                        PedidoQuantidadesFornecedor(
                            adt = n(adt),
                            chd = n(chd),
                            inf = n(inf),
                            jovem = n(jovem),
                            idoso = n(idoso),
                        ),
                    ) { falha ->
                        salvando = false
                        if (falha == null) {
                            aoFechar()
                            aoRecarregar()
                        } else {
                            erro = falha
                        }
                    }
                },
            ) { Text(stringResource(R.string.mapa_pag_forn_salvar)) }
        },
        dismissButton = {
            TextButton(onClick = aoFechar, enabled = !salvando) {
                Text(stringResource(R.string.cancelar))
            }
        },
    )
}

private data class OpcaoStatusEmbarque(
    val id: Int,
    val rotulo: String,
    val permitido: Boolean,
    val corAtiva: Color,
)

/**
 * Botão Iniciar/Parar embarque do Mapa — o mesmo do Geocheck-in.
 * Fica fora de [TelaMapaEmbarque] para não inchá-la ainda mais (limite ART).
 */
@Composable
private fun BotaoIniciarEmbarqueMapa(
    ehHoje: Boolean,
    embarqueAtivo: Boolean,
    temMapa: Boolean,
    bloqueioOutroAparelho: String?,
    aoAlternar: () -> Unit,
) {
    val bloqueadoPorOutro = bloqueioOutroAparelho != null && !embarqueAtivo
    val mostrarIniciarOuParar = !bloqueadoPorOutro && ehHoje && !Sessao.ehAdmin &&
        (temMapa || embarqueAtivo)
    if (!mostrarIniciarOuParar && !bloqueadoPorOutro) return

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        if (bloqueadoPorOutro) {
            Text(
                text = bloqueioOutroAparelho!!,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(FormaBotaoPequeno)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
        if (mostrarIniciarOuParar) {
            val fundo = if (embarqueAtivo) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }
            val texto = if (embarqueAtivo) {
                MaterialTheme.colorScheme.onError
            } else {
                MaterialTheme.colorScheme.onPrimary
            }
            Text(
                text = stringResource(
                    if (embarqueAtivo) R.string.embarque_parar else R.string.embarque_iniciar,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = texto,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(FormaBotaoPequeno)
                    .background(fundo)
                    .clickable(onClick = aoAlternar)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}

/**
 * "O guia já resolveu esta reserva" — mesma noção do web (STATUS_RESOLVIDOS):
 * check-in, no-show, parcial e cancelada. Repasse (5) também conta: não é
 * decisão do guia, e ele nunca conseguiria marcá-la — travaria a fila.
 */
internal fun statusEmbarqueResolvido(id: Int?): Boolean =
    id == STATUS_CHECK_IN || id == STATUS_NO_SHOW || id == STATUS_PARCIAL || id == 4 || id == 5

/**
 * Reserva ainda não liberada: ponto de embarque, horário, cliente e telefone.
 * Nada de endereço, pax, idioma, apartamento ou status.
 */
@Composable
private fun CartaoEmbarqueTravado(reserva: ReservaEmbarque, dragHandleModifier: Modifier = Modifier) {
    val hotel = reserva.embarque?.takeIf { it.isNotBlank() }
        ?: reserva.endereco?.takeIf { it.isNotBlank() }
        ?: "—"
    val hora = reserva.hora?.take(5) ?: "—"
    val cliente = reserva.pax?.takeIf { it.isNotBlank() }
    val telefone = reserva.telefone?.takeIf { it.isNotBlank() }
    // Reserva com "+ Pax" no painel: um contato por pax, igual ao web.
    val paxLinhas = paxDaReserva(reserva)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(end = 12.dp, top = 8.dp, bottom = 8.dp, start = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Mesma ordem do web: a alça primeiro (o guia reordena mesmo travado), depois o pino.
        Icon(
            painter = painterResource(R.drawable.ic_lucide_grip_vertical),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
                .then(dragHandleModifier),
        )
        Icon(
            painter = painterResource(R.drawable.ic_lucide_map_pin),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp).size(20.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            // Nome do ponto + horário na ponta direita, como no card liberado.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Text(
                    hotel,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                )
                Text(hora, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 18.sp, maxLines = 1, softWrap = false)
            }
            // Cliente e contato — o resto da reserva (inclusive o endereço) continua escondido.
            if (paxLinhas.isNotEmpty()) {
                ListaPax(paxLinhas, modifier = Modifier.padding(top = 4.dp))
            } else if (cliente != null || telefone != null) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    cliente?.let {
                        Text(it, modifier = Modifier.weight(1f, fill = false), fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                    telefone?.let { TelefonePax(it) }
                }
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_lucide_lock),
            contentDescription = "Bloqueado",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp).size(18.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartaoEmbarque(
    reserva: ReservaEmbarque,
    dataMapa: String,
    bloqueado: Boolean,
    enviando: Boolean,
    aoEditar: () -> Unit,
    aoTrocarStatus: (
        statusId: Int,
        motivoId: Int?,
        parcial: Map<String, Int>?,
        aoTerminar: (String?) -> Unit,
    ) -> Unit,
    aoCarregarMotivos: ((RespostaMotivos?, String?) -> Unit) -> Unit,
    /** Capacidade de assentos do veículo; null = sem cadastro. */
    capacidadeVeiculo: Int? = null,
    /** Assentos já ocupados no mapa (INF não entra). */
    lugaresOcupados: Int = 0,
    /** Soma das quantidades de produto da reserva. null = passeio sem produto. */
    produtosQtd: Int? = null,
    /** Soma quantidade × valor. Pode estar à frente de reserva.produtos até o mapa recarregar. */
    produtosValor: Double = reserva.produtos,
    aoAbrirProdutos: () -> Unit = {},
    aoSalvarQuantidade: (PedidoQuantidadeReserva, (String?) -> Unit) -> Unit = { _, t -> t(null) },
    dragHandleModifier: Modifier = Modifier,
    /** Dentro do popup obrigatório da última reserva: sem alça de arrastar. */
    modoPopup: Boolean = false,
    /** Primeiro ponto da rota: fixo, a alça de arrastar fica apagada. */
    fixo: Boolean = false,
    abertoInicial: Boolean = false,
) {
    var aberto by remember(reserva.id) { mutableStateOf(abertoInicial) }
    var dialogoMotivo by remember { mutableStateOf(false) }
    var dialogoParcial by remember { mutableStateOf(false) }
    // Modal do QTD: quantos EMBARCAM por categoria (mesma cara do PARCIAL).
    // Menor que o reservado → PARCIAL. Maior → aumenta a reserva (com vaga).
    var dialogoQtd by remember { mutableStateOf(false) }
    var embarcouAdt by remember { mutableStateOf("0") }
    var embarcouChd by remember { mutableStateOf("0") }
    var embarcouInf by remember { mutableStateOf("0") }
    // Assentos (sem INF) que já contavam ao abrir o modal: o delta de vagas é
    // só o que o guia aumentou em relação a isto, não o total digitado.
    var assentosBaseAoAbrir by remember { mutableStateOf(0) }
    var motivos by remember { mutableStateOf<RespostaMotivos?>(null) }
    var carregandoMotivos by remember { mutableStateOf(false) }
    var categoriaId by remember { mutableStateOf<Int?>(null) }
    var motivoId by remember { mutableStateOf<Int?>(null) }
    var adulto by remember { mutableStateOf("0") }
    var chd by remember { mutableStateOf("0") }
    var infantil by remember { mutableStateOf("0") }
    var jovem by remember { mutableStateOf("0") }
    var idoso by remember { mutableStateOf("0") }
    var statusLocal by remember(reserva.id) { mutableStateOf(reserva.status?.id) }
    var erroStatus by remember { mutableStateOf<String?>(null) }
    /*
     * Trava de envio, sem tela a mais: o status só vai para a API pelo toque
     * do guia numa opção do seletor (ou no botão do motivo / parcial / QTD), e
     * só para a reserva que estava no card quando ele ABRIU o seletor.
     */
    var reservaAoAbrir by remember { mutableStateOf<Int?>(null) }
    var reservaArmada by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(reserva.id) {
        reservaArmada = null
        dialogoMotivo = false
        dialogoParcial = false
    }

    LaunchedEffect(reserva.status?.id) {
        statusLocal = reserva.status?.id
    }

    LaunchedEffect(dialogoMotivo) {
        if (dialogoMotivo && motivos == null && !carregandoMotivos) {
            carregandoMotivos = true
            aoCarregarMotivos { lista, falha ->
                carregandoMotivos = false
                if (falha != null) erroStatus = falha else motivos = lista
            }
        }
    }

    val contexto = LocalContext.current
    val uriHandler = LocalUriHandler.current

    // Os produtos não estão no saldo (a_receber) — entram por cima, como no web.
    val situacao = situacaoFinanceira(
        reserva.a_receber + produtosValor,
        reserva.pagamentos.sumOf { it.valor },
    )
    val (fundo, borda) = when (situacao) {
        SituacaoFinanceira.RECEBIDO -> Color(0xFFDCFCE7) to Color(0xFF86EFAC)
        SituacaoFinanceira.PARCIAL -> Color(0xFFFEF3C7) to Color(0xFFFCD34D)
        SituacaoFinanceira.ABERTO -> Color(0xFFFEE2E2) to Color(0xFFFCA5A5)
    }
    val (seloFundo, seloTexto, seloBorda) = coresSeloStatus(statusLocal)
    val hotel = reserva.embarque?.takeIf { it.isNotBlank() }
        ?: reserva.endereco?.takeIf { it.isNotBlank() }
        ?: "—"
    val enderecoExtra = reserva.endereco?.takeIf {
        it.isNotBlank() && !reserva.embarque.isNullOrBlank() && it != reserva.embarque
    }
    val hora = reserva.hora?.take(5) ?: "—"
    val opcoesStatus = listOf(
        OpcaoStatusEmbarque(STATUS_CHECK_IN, "Check-in", true, Color(0xFF16A34A)),
        OpcaoStatusEmbarque(STATUS_RESERVADO, "Reservado", false, Color(0xFF3B82F6)),
        OpcaoStatusEmbarque(STATUS_NO_SHOW, "No show", true, Color(0xFFDA4553)),
        OpcaoStatusEmbarque(STATUS_PARCIAL, "Parcial", true, Color(0xFF3B82F6)),
    )
    val opcaoAtual = opcoesStatus.firstOrNull { it.id == statusLocal }
        ?: OpcaoStatusEmbarque(
            statusLocal ?: 0,
            reserva.status?.nome ?: "Status",
            false,
            Color(0xFF94A3B8),
        )
    val statusNome = opcaoAtual.rotulo.uppercase(Locale.getDefault())
    val ehParcial = statusLocal == STATUS_PARCIAL
    // Em PARCIAL o QTD mostra quem EMBARCOU (o número que o guia confere no
    // ônibus), igual ao web; quem não embarcou fica no modal do PARCIAL.
    val embarcados = paxPresentesCategorias(reserva, statusLocal)
    val qtdAdt = if (ehParcial) embarcados.adt else reserva.adt
    val qtdChd = if (ehParcial) embarcados.chd else reserva.chd
    val qtdInf = if (ehParcial) embarcados.inf else reserva.inf
    val bandeira = bandeiraIdioma(reserva.idioma)
    // a_receber é o saldo da venda, sem produtos; o total deles entra por cima.
    val totalBase = reserva.a_receber + reserva.pagamentos.sumOf { it.taxa }
    val taxasCadastro = reserva.taxas
    val taxasNoSaldo = minOf(taxasCadastro, totalBase)
    val passeioNoSaldo = maxOf(0.0, totalBase - taxasNoSaldo)
    val produtosNoSaldo = produtosValor
    val totalCobrar = totalBase + produtosNoSaldo
    val mostrarBreakdown = taxasNoSaldo > 0.005 || produtosNoSaldo > 0.005

    val resolvido = statusLocal == STATUS_CHECK_IN
        || statusLocal == STATUS_NO_SHOW
        || statusLocal == STATUS_PARCIAL
    val referenciaAtraso = parseCheckedInAtMs(reserva.checked_in_at)
    val atraso = if (resolvido && referenciaAtraso != null) {
        calcularAtrasoEmbarque(dataMapa, reserva.hora, referenciaAtraso)
    } else {
        null
    }
    val checkInQuando = formatarCheckInEm(reserva.checked_in_at)
    // Reserva com "+ Pax" no painel: um contato por pax (2 e o "+N pax"), igual ao web.
    val paxLinhas = paxDaReserva(reserva)
    val temContato = !reserva.telefone.isNullOrBlank()
        || paxLinhas.isNotEmpty()
        || !reserva.observacao.isNullOrBlank()
        || statusLocal == STATUS_CHECK_IN

    fun gravarStatus(statusId: Int, motivo: Int? = null, parcial: Map<String, Int>? = null) {
        // Trava: só grava a reserva armada na escolha.
        if (reservaArmada != reserva.id || enviando) {
            if (reservaArmada != reserva.id) {
                reservaArmada = null
                dialogoMotivo = false
                dialogoParcial = false
            }
            return
        }
        erroStatus = null
        aoTrocarStatus(statusId, motivo, parcial) { falha ->
            if (falha == null) {
                statusLocal = statusId
                reservaArmada = null
                dialogoMotivo = false
                dialogoParcial = false
                dialogoQtd = false
            } else {
                erroStatus = falha
            }
        }
    }

    val podeEditarQtd = !bloqueado && !enviando && !Sessao.ehAdmin
    val nEmbarcou = { valor: String -> maxOf(0, valor.toIntOrNull() ?: 0) }
    val lugaresNovos = nEmbarcou(embarcouAdt) + nEmbarcou(embarcouChd) +
        // Jovem/idoso não são editáveis aqui — mantém o que já contava na base.
        embarcados.jovem + embarcados.idoso
    val lugaresAMais = maxOf(0, lugaresNovos - assentosBaseAoAbrir)
    val ocupacaoPrevista = lugaresOcupados - assentosBaseAoAbrir + lugaresNovos
    val qtdExcedeVeiculo = capacidadeVeiculo != null &&
        lugaresAMais > 0 &&
        ocupacaoPrevista > capacidadeVeiculo

    fun abrirQuantidade() {
        if (!podeEditarQtd) return
        assentosBaseAoAbrir = embarcados.adt + embarcados.chd + embarcados.jovem + embarcados.idoso
        embarcouAdt = embarcados.adt.toString()
        embarcouChd = embarcados.chd.toString()
        embarcouInf = embarcados.inf.toString()
        erroStatus = null
        // O "Salvar" do QTD também troca o status (PARCIAL / CHECK-IN).
        reservaArmada = reserva.id
        dialogoQtd = true
    }

    /*
     * Maior que o reservado → aumenta a reserva (API de quantidades).
     * Menor que o reservado → PARCIAL com quem não embarcou (API de status).
     */
    fun salvarQuantidade() {
        if (qtdExcedeVeiculo || enviando) return
        val novo = mapOf(
            "adulto" to nEmbarcou(embarcouAdt),
            "chd" to nEmbarcou(embarcouChd),
            "infantil" to nEmbarcou(embarcouInf),
        )
        val reservado = mapOf(
            "adulto" to reserva.adt,
            "chd" to reserva.chd,
            "infantil" to reserva.inf,
        )
        val aumentou = novo.any { (chave, n) -> n > reservado.getValue(chave) }
        val diminuiu = novo.any { (chave, n) -> n < reservado.getValue(chave) }
        val naoEmbarcaram = mutableMapOf(
            "jovem" to (reserva.parcial?.jovem ?: 0),
            "idoso" to (reserva.parcial?.idoso ?: 0),
        )
        novo.forEach { (chave, n) ->
            naoEmbarcaram[chave] = maxOf(reservado.getValue(chave), n) - n
        }
        val parcialIgual = (naoEmbarcaram["adulto"] ?: 0) == (reserva.parcial?.adulto ?: 0) &&
            (naoEmbarcaram["chd"] ?: 0) == (reserva.parcial?.chd ?: 0) &&
            (naoEmbarcaram["infantil"] ?: 0) == (reserva.parcial?.infantil ?: 0)

        if (!aumentou && !diminuiu && (statusLocal != STATUS_PARCIAL || parcialIgual)) {
            dialogoQtd = false
            return
        }

        fun gravarStatusDaQuantidade() {
            val temAusente = naoEmbarcaram.values.any { it > 0 }
            when {
                temAusente || diminuiu -> gravarStatus(STATUS_PARCIAL, parcial = naoEmbarcaram)
                statusLocal == STATUS_PARCIAL -> gravarStatus(STATUS_CHECK_IN)
                else -> dialogoQtd = false
            }
        }

        erroStatus = null
        if (aumentou) {
            aoSalvarQuantidade(
                PedidoQuantidadeReserva(
                    adulto = maxOf(reserva.adt, novo.getValue("adulto")),
                    chd = maxOf(reserva.chd, novo.getValue("chd")),
                    infantil = maxOf(reserva.inf, novo.getValue("infantil")),
                    jovem = reserva.jovem,
                    idoso = reserva.idoso,
                ),
            ) { falha ->
                if (falha != null) erroStatus = falha else gravarStatusDaQuantidade()
            }
        } else {
            gravarStatusDaQuantidade()
        }
    }

    fun escolherStatus(id: Int) {
        if (bloqueado || enviando || id == statusLocal) return
        // Trava: o seletor foi aberto para ESTA reserva?
        if (reservaAoAbrir != reserva.id) return
        reservaAoAbrir = null
        reservaArmada = reserva.id
        when (id) {
            STATUS_CHECK_IN -> gravarStatus(STATUS_CHECK_IN)
            STATUS_NO_SHOW -> {
                categoriaId = null
                motivoId = null
                dialogoMotivo = true
            }
            STATUS_PARCIAL -> {
                adulto = (reserva.parcial?.adulto ?: 0).toString()
                chd = (reserva.parcial?.chd ?: 0).toString()
                infantil = (reserva.parcial?.infantil ?: 0).toString()
                jovem = (reserva.parcial?.jovem ?: 0).toString()
                idoso = (reserva.parcial?.idoso ?: 0).toString()
                dialogoParcial = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(fundo)
            .border(1.dp, borda, RoundedCornerShape(8.dp)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            if (modoPopup) {
                Spacer(Modifier.width(8.dp))
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_lucide_grip_vertical),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (fixo) 0.3f else 1f),
                    modifier = Modifier
                        .padding(start = 6.dp, top = 14.dp)
                        .size(20.dp)
                        .then(dragHandleModifier),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { aberto = !aberto }
                .padding(start = 6.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_lucide_map_pin),
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp),
                )
                // Nome quebra linha (break-words do web); horário fica fixo à direita.
                Text(
                    hotel,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                )
                Text(
                    hora,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    softWrap = false,
                    maxLines = 1,
                )
            }
            enderecoExtra?.let { end ->
                Text(
                    end,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 28.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    softWrap = true,
                    overflow = TextOverflow.Visible,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                statusNome,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(seloFundo)
                    .border(1.dp, seloBorda, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                color = seloTexto,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
            )
            if (atraso != null && atraso.minutos > 0) {
                val (atrasoFundo, atrasoTexto, atrasoBorda) = if (atraso.grave) {
                    Triple(Color(0xFFFEE2E2), Color(0xFFB91C1C), Color(0xFFFCA5A5))
                } else {
                    Triple(Color(0xFFDBEAFE), Color(0xFF1E40AF), Color(0xFF93C5FD))
                }
                Text(
                    atraso.rotulo,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(atrasoFundo)
                        .border(1.dp, atrasoBorda, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    color = atrasoTexto,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // Mesma grade do web: minmax(0,1.2fr) | minmax(0,1fr) | auto
        // Fontes compactas (10/7/16sp) para caber como no web sem quebrar "IDIOMA".
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = if (temContato) 4.dp else 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CampoCaixaEmbarque(
                modifier = Modifier
                    // Com o chip de produto a grade do web vira 1fr|1fr|auto|auto.
                    .weight(if (produtosQtd == null) 1.2f else 1f)
                    .widthIn(min = 0.dp),
                rotulo = "Apto",
            ) {
                Text(
                    reserva.apto?.takeIf { it.isNotBlank() } ?: "—",
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            CampoCaixaEmbarque(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 0.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(enabled = podeEditarQtd) { abrirQuantidade() },
                rotulo = null,
                paddingHorizontal = 6.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                ) {
                    listOf(
                        "ADT" to qtdAdt,
                        "CHD" to qtdChd,
                        "INF" to qtdInf,
                    ).forEachIndexed { i, (rotulo, valor) ->
                        if (i > 0) {
                            Text(
                                "·",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                lineHeight = 18.sp,
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                rotulo,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 7.sp,
                                lineHeight = 8.sp,
                                letterSpacing = 0.3.sp,
                            )
                            Text(
                                "$valor",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }
            }
            if (produtosQtd != null) {
                CampoCaixaEmbarque(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { aoAbrirProdutos() },
                    rotulo = null,
                    centralizado = true,
                    paddingHorizontal = 8.dp,
                ) {
                    Text(
                        "Produto: $produtosQtd",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 15.sp,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            CampoCaixaEmbarque(
                modifier = Modifier.widthIn(min = 52.dp),
                rotulo = stringResource(R.string.mapa_embarque_idioma),
                centralizado = true,
                paddingHorizontal = 6.dp,
            ) {
                Text(
                    if (bandeira.isNotEmpty()) bandeira else "—",
                    fontSize = 18.sp,
                    lineHeight = 20.sp,
                )
            }
        }

        if (temContato) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (paxLinhas.isNotEmpty()) {
                    ListaPax(paxLinhas, modifier = Modifier.weight(1f), limite = 2, tamanho = 14.sp)
                } else {
                    reserva.telefone?.takeIf { it.isNotBlank() }?.let { TelefonePax(it, tamanho = 14.sp) }
                    Spacer(Modifier.weight(1f))
                }
                if (!reserva.observacao.isNullOrBlank()) {
                    Box {
                        Icon(
                            painter = painterResource(R.drawable.ic_lucide_mail),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444)),
                        )
                    }
                }
                if (statusLocal == STATUS_CHECK_IN) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lucide_check_circle_2),
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        if (aberto) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                )
                Row {
                    Text(
                        "ID ",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "${reserva.id}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    reserva.voucher?.takeIf { it.isNotBlank() }?.let { v ->
                        Text(" · ", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Voucher: ",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(v, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    }
                }
                reserva.pax?.takeIf { it.isNotBlank() }?.let {
                    LinhaCampo(stringResource(R.string.mapa_embarque_nome), it)
                }
                reserva.passeio?.takeIf { it.isNotBlank() }?.let {
                    LinhaCampo(stringResource(R.string.mapa_embarque_pacote), it)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        // Admin é somente leitura: não abre o diálogo de check-in/edição.
                        .clickable(enabled = !bloqueado && !Sessao.ehAdmin) { aoEditar() }
                        .padding(vertical = 2.dp),
                ) {
                    // Uma linha corrida, igual ao web:
                    // A RECEBER: x + TAXAS: y + PRODUTOS: z = TOTAL: t
                    val corRotulo = MaterialTheme.colorScheme.primary
                    val estiloRotulo = SpanStyle(
                        color = corRotulo,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = MaterialTheme.typography.labelMedium.fontSize,
                    )
                    val estiloValor = SpanStyle(color = corRotulo)
                    val rotuloAReceber = stringResource(R.string.mapa_embarque_a_receber_rotulo)
                    Text(
                        buildAnnotatedString {
                            withStyle(estiloRotulo) { append(rotuloAReceber) }
                            append(' ')
                            withStyle(
                                SpanStyle(
                                    color = corRotulo,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline,
                                ),
                            ) { append(dinheiro(if (mostrarBreakdown) passeioNoSaldo else totalCobrar)) }
                            if (mostrarBreakdown) {
                                if (taxasNoSaldo > 0.005) {
                                    append(" + ")
                                    withStyle(estiloRotulo) { append("TAXAS:") }
                                    append(' ')
                                    withStyle(estiloValor) { append(dinheiro(taxasNoSaldo)) }
                                }
                                if (produtosNoSaldo > 0.005) {
                                    append(" + ")
                                    withStyle(estiloRotulo) { append("PRODUTOS:") }
                                    append(' ')
                                    withStyle(estiloValor) { append(dinheiro(produtosNoSaldo)) }
                                }
                                append(" = ")
                                withStyle(estiloRotulo) { append("TOTAL:") }
                                append(' ')
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append(dinheiro(totalCobrar))
                                }
                            }
                            if (statusLocal == STATUS_NO_SHOW && totalCobrar > 0.005) {
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                    ),
                                ) { append(" (taxa de no-show)") }
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if ((reserva.cortesia ?: 0.0) > 0.005) {
                        Text(
                            "Cortesia",
                            color = Color(0xFF047857),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                reserva.observacao?.takeIf { it.isNotBlank() }?.let { obs ->
                    Row {
                        Text(
                            stringResource(R.string.mapa_embarque_obs),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            obs,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (statusLocal == STATUS_CHECK_IN && checkInQuando != null) {
                    Text(
                        stringResource(R.string.mapa_embarque_checkin_em, checkInQuando),
                        color = Color(0xFF16A34A),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }

                // Admin é somente leitura: não altera o status (o status continua
                // visível no selo acima). Só o guia muda no embarque.
                if (!Sessao.ehAdmin) {
                    erroStatus?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Text(
                        stringResource(R.string.mapa_embarque_alterar_status),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    SeletorStatusEmbarque(
                        atual = opcaoAtual,
                        opcoes = opcoesStatus.filter { it.permitido || it.id == statusLocal },
                        bloqueado = bloqueado || enviando,
                        carregando = enviando,
                        aoAbrir = { reservaAoAbrir = reserva.id },
                        aoEscolher = ::escolherStatus,
                    )
                }
            }
            }
        }
    }
    }

    if (dialogoMotivo) {
        AlertDialog(
            onDismissRequest = { if (!enviando) dialogoMotivo = false },
            title = { Text(stringResource(R.string.checkin_motivo_titulo)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when {
                        carregandoMotivos -> CircularProgressIndicator(strokeWidth = 2.dp)
                        motivos == null -> Text(
                            stringResource(R.string.checkin_motivo_erro),
                            color = MaterialTheme.colorScheme.error,
                        )
                        else -> {
                            MenuSimplesEmbarque(
                                rotulo = motivos!!.categorias.firstOrNull { it.id == categoriaId }?.nome
                                    ?: stringResource(R.string.checkin_categoria),
                                opcoes = motivos!!.categorias.map { it.id to (it.nome ?: "#${it.id}") },
                                aoEscolher = { categoriaId = it; motivoId = null },
                            )
                            val filtrados = motivos!!.motivos.filter {
                                categoriaId == null || it.categoria_id == categoriaId
                            }
                            MenuSimplesEmbarque(
                                rotulo = filtrados.firstOrNull { it.mot_id == motivoId }?.mot_nome
                                    ?: stringResource(R.string.checkin_motivo),
                                opcoes = filtrados.map { it.mot_id to (it.mot_nome ?: "#${it.mot_id}") },
                                aoEscolher = { motivoId = it },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { motivoId?.let { gravarStatus(STATUS_NO_SHOW, motivo = it) } },
                    enabled = motivoId != null && !enviando,
                ) { Text(stringResource(R.string.confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { dialogoMotivo = false }, enabled = !enviando) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        )
    }

    if (dialogoQtd) {
        AlertDialog(
            onDismissRequest = { if (!enviando) dialogoQtd = false },
            title = { Text(stringResource(R.string.qtd_pax_titulo)) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.qtd_pax_categoria),
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            stringResource(R.string.qtd_pax_reservado),
                            modifier = Modifier.padding(end = 16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            stringResource(R.string.qtd_pax_embarcou),
                            modifier = Modifier.width(80.dp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    listOf(
                        Triple("ADT", reserva.adt, embarcouAdt to { v: String -> embarcouAdt = v }),
                        Triple("CHD", reserva.chd, embarcouChd to { v: String -> embarcouChd = v }),
                        Triple("INF", reserva.inf, embarcouInf to { v: String -> embarcouInf = v }),
                    ).forEach { (rotulo, reservado, campo) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(rotulo, modifier = Modifier.weight(1f))
                            Text("$reservado", modifier = Modifier.padding(end = 16.dp))
                            OutlinedTextField(
                                value = campo.first,
                                onValueChange = { v -> campo.second(v.filter(Char::isDigit).take(3)) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(80.dp),
                            )
                        }
                    }

                    capacidadeVeiculo?.let { capacidade ->
                        val sobra = capacidade - ocupacaoPrevista
                        val sufixo = when {
                            sobra > 0 -> stringResource(R.string.qtd_pax_livres, sobra)
                            sobra == 0 -> stringResource(R.string.qtd_pax_lotado)
                            else -> stringResource(R.string.qtd_pax_acima, -sobra)
                        }
                        Text(
                            stringResource(R.string.qtd_pax_assentos, ocupacaoPrevista, capacidade, sufixo),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (qtdExcedeVeiculo) {
                            Text(
                                stringResource(R.string.qtd_pax_sem_assento, lugaresOcupados, capacidade, lugaresAMais),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }

                    erroStatus?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = ::salvarQuantidade,
                    enabled = !enviando && !qtdExcedeVeiculo,
                ) { Text(stringResource(R.string.salvar)) }
            },
            dismissButton = {
                TextButton(onClick = { dialogoQtd = false }, enabled = !enviando) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        )
    }

    if (dialogoParcial) {
        val invalido = listOf(
            (adulto.toIntOrNull() ?: 0) to reserva.adt,
            (chd.toIntOrNull() ?: 0) to reserva.chd,
            (infantil.toIntOrNull() ?: 0) to reserva.inf,
            (jovem.toIntOrNull() ?: 0) to reserva.jovem,
            (idoso.toIntOrNull() ?: 0) to reserva.idoso,
        ).any { it.first > it.second }

        AlertDialog(
            onDismissRequest = { if (!enviando) dialogoParcial = false },
            title = { Text(stringResource(R.string.checkin_parcial_titulo)) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        Triple("ADT", reserva.adt, adulto to { v: String -> adulto = v }),
                        Triple("CHD", reserva.chd, chd to { v: String -> chd = v }),
                        Triple("INF", reserva.inf, infantil to { v: String -> infantil = v }),
                        Triple("Jovem", reserva.jovem, jovem to { v: String -> jovem = v }),
                        Triple("Idoso", reserva.idoso, idoso to { v: String -> idoso = v }),
                    ).filter { it.second > 0 }.forEach { (rotulo, reservado, campo) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(rotulo, modifier = Modifier.weight(1f))
                            Text("$reservado", modifier = Modifier.padding(end = 8.dp))
                            OutlinedTextField(
                                value = campo.first,
                                onValueChange = campo.second,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(80.dp),
                            )
                        }
                    }
                    if (invalido) {
                        Text(
                            stringResource(R.string.checkin_parcial_invalido),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !invalido && !enviando,
                    onClick = {
                        gravarStatus(
                            STATUS_PARCIAL,
                            parcial = mapOf(
                                "adulto" to (adulto.toIntOrNull() ?: 0),
                                "chd" to (chd.toIntOrNull() ?: 0),
                                "infantil" to (infantil.toIntOrNull() ?: 0),
                                "jovem" to (jovem.toIntOrNull() ?: 0),
                                "idoso" to (idoso.toIntOrNull() ?: 0),
                            ),
                        )
                    },
                ) { Text(stringResource(R.string.confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { dialogoParcial = false }, enabled = !enviando) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        )
    }
}

@Composable
private fun SeletorStatusEmbarque(
    atual: OpcaoStatusEmbarque,
    opcoes: List<OpcaoStatusEmbarque>,
    bloqueado: Boolean,
    carregando: Boolean = false,
    /** O guia abriu a lista: quem chama guarda para qual reserva foi. */
    aoAbrir: () -> Unit = {},
    aoEscolher: (Int) -> Unit,
) {
    var menuAberto by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(atual.corAtiva)
                .clickable(enabled = !bloqueado && !carregando) { aoAbrir(); menuAberto = true }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = atual.rotulo,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            if (carregando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color.White,
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_lucide_chevron_down),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
            opcoes.forEach { op ->
                DropdownMenuItem(
                    text = { Text(op.rotulo, fontWeight = FontWeight.SemiBold) },
                    enabled = op.permitido,
                    onClick = {
                        menuAberto = false
                        if (op.permitido) aoEscolher(op.id)
                    },
                )
            }
        }
    }
}

@Composable
private fun MenuSimplesEmbarque(
    rotulo: String,
    opcoes: List<Pair<Int, String>>,
    aoEscolher: (Int) -> Unit,
) {
    var menuAberto by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable(enabled = opcoes.isNotEmpty()) { menuAberto = true }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(rotulo, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Icon(
                painter = painterResource(R.drawable.ic_lucide_chevron_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
            opcoes.forEach { (id, nome) ->
                DropdownMenuItem(
                    text = { Text(nome) },
                    onClick = {
                        menuAberto = false
                        aoEscolher(id)
                    },
                )
            }
        }
    }
}

private enum class SituacaoFinanceira { RECEBIDO, PARCIAL, ABERTO }

/** Igual a `situacaoFinanceira` do web: cor do card = dinheiro, não status. */
private fun situacaoFinanceira(aReceber: Double, recebido: Double): SituacaoFinanceira {
    val alvo = aReceber
    if (alvo <= 0.005 || recebido >= alvo - 0.005) return SituacaoFinanceira.RECEBIDO
    if (recebido > 0.005) return SituacaoFinanceira.PARCIAL
    return SituacaoFinanceira.ABERTO
}

private fun coresSeloStatus(statusId: Int?): Triple<Color, Color, Color> = when (statusId) {
    STATUS_CHECK_IN -> Triple(Color(0xFFD1FAE5), Color(0xFF047857), Color(0xFF6EE7B7))
    STATUS_PARCIAL -> Triple(Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFFCD34D))
    STATUS_NO_SHOW -> Triple(Color(0xFFFCE7EB), Color(0xFFDA4553), Color(0xFFF5A3AB))
    STATUS_RESERVADO -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), Color(0xFF93C5FD))
    else -> Triple(Color(0xFFF1F5F9), Color(0xFF475569), Color(0xFFCBD5E1))
}

private fun bandeiraIdioma(idioma: String?): String {
    if (idioma.isNullOrBlank()) return ""
    val chave = idioma.trim().uppercase(Locale.US).take(2)
    return when (chave) {
        "PT", "BR" -> "🇧🇷"
        "EN" -> "🇺🇸"
        "ES" -> "🇪🇸"
        "FR" -> "🇫🇷"
        "IT" -> "🇮🇹"
        "DE" -> "🇩🇪"
        else -> "🏳️"
    }
}

private fun digitosTelefone(telefone: String): String =
    telefone.filter { it.isDigit() }

internal fun linkWhatsapp(telefone: String): String? {
    val numero = digitosTelefone(telefone)
    if (numero.length < 10) return null
    val internacional = telefone.trim().startsWith("+") || numero.length > 11
    return "https://wa.me/${if (internacional) numero else "55$numero"}"
}

internal fun linkLigacao(telefone: String): String? {
    val numero = digitosTelefone(telefone)
    if (numero.length < 8) return null
    val prefixo = if (telefone.trim().startsWith("+")) "+" else ""
    return "tel:$prefixo$numero"
}

private object SecaoMapaIds {
    const val TOUR = "tour"
    const val FORNECEDORES = "fornecedores"
    const val EMBARQUES = "embarques"
    const val OCORRENCIAS = "ocorrencias"
    const val INFORMACOES = "informacoes"
}

// Ordem das seções do mapa (arrastar): preferência local, como o localStorage
// do web. Sempre garante que todas as seções apareçam (novas entram no fim).
private val ORDEM_SECOES_PADRAO = listOf(
    SecaoMapaIds.TOUR,
    SecaoMapaIds.FORNECEDORES,
    SecaoMapaIds.EMBARQUES,
    SecaoMapaIds.OCORRENCIAS,
    SecaoMapaIds.INFORMACOES,
)
private const val PREFS_MAPA = "guiascale.mapa"
private const val CHAVE_ORDEM_SECOES = "ordem_secoes_v1"

private fun carregarOrdemSecoes(contexto: android.content.Context): List<String> {
    val salvo = contexto.getSharedPreferences(PREFS_MAPA, android.content.Context.MODE_PRIVATE)
        .getString(CHAVE_ORDEM_SECOES, null)
        ?.split(",")
        ?.filter { it in ORDEM_SECOES_PADRAO }
        ?: emptyList()
    return salvo + ORDEM_SECOES_PADRAO.filter { it !in salvo }
}

private fun salvarOrdemSecoes(contexto: android.content.Context, ordem: List<String>) {
    contexto.getSharedPreferences(PREFS_MAPA, android.content.Context.MODE_PRIVATE)
        .edit()
        .putString(CHAVE_ORDEM_SECOES, ordem.joinToString(","))
        .apply()
}

@Composable
private fun SecaoExpansivel(
    titulo: String,
    aberta: Boolean,
    aoAlternar: () -> Unit,
    dragHandleModifier: Modifier = Modifier,
    conteudo: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FormaCartao)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, FormaCartao)
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = aoAlternar)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_lucide_grip_vertical),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp).then(dragHandleModifier),
            )
            Text(
                titulo,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            // Igual ao web: círculo primary; fechada →; aberta ↓
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_lucide_chevron_down),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(if (aberta) 0f else -90f),
                )
            }
        }
        if (aberta) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant),
            )
            // Column (não Box): o conteúdo de uma seção pode ter mais de um filho
            // (ex.: EMBARQUES tem o card de Taxas do dia + a lista). Num Box eles
            // se sobrepõem e o primeiro fica escondido atrás da lista.
            Column(modifier = Modifier.padding(12.dp)) { conteudo() }
        }
    }
}

@Composable
private fun AbaChip(
    texto: String,
    ativa: Boolean,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (ativa) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
            )
            .clickable(onClick = aoClicar)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            texto,
            color = if (ativa) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun LinhaCyan(rotulo: String, valor: String, destaque: Boolean = false) {
    Row {
        Text(
            rotulo,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            valor,
            color = if (destaque) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Presentes com referência da reserva (ex.: 41/44), igual ao web. */
@Composable
private fun LinhaCyanComReferencia(rotulo: String, presentes: Int, reservados: Int) {
    Row {
        Text(
            rotulo,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            "$presentes",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
        if (presentes != reservados) {
            Text(
                "/$reservados",
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun CampoCaixaEmbarque(
    modifier: Modifier = Modifier,
    rotulo: String?,
    centralizado: Boolean = false,
    paddingHorizontal: Dp = 8.dp,
    conteudo: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, Color.Black.copy(alpha = 0.06f), RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.05f))
            .padding(horizontal = paddingHorizontal, vertical = 4.dp),
        horizontalAlignment = if (centralizado) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        if (rotulo != null) {
            Text(
                rotulo.uppercase(Locale.getDefault()),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
        conteudo()
    }
}

/**
 * Atraso = previsto × horário do check-in (igual ao `computeDelay` do web).
 * Só aparece depois do check-in / parcial / no-show.
 */
private data class AtrasoEmbarque(val minutos: Int, val rotulo: String, val grave: Boolean)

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

private fun calcularAtrasoEmbarque(
    dataIso: String?,
    hora: String?,
    referenciaMs: Long,
): AtrasoEmbarque? {
    if (dataIso.isNullOrBlank() || hora.isNullOrBlank()) return null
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
    if (minutos <= 0) return AtrasoEmbarque(minutos, "", false)

    val rotulo = when {
        minutos >= 60 -> "+%dh %02d".format(minutos / 60, minutos % 60)
        minutos == 1 -> "+1 minuto"
        else -> "+$minutos minutos"
    }
    return AtrasoEmbarque(minutos, rotulo, minutos >= 15)
}

private fun formatarCheckInEm(checkedInAt: String?): String? {
    val ms = parseCheckedInAtMs(checkedInAt) ?: return null
    return SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")).format(Date(ms))
}

private fun dinheiro(valor: Double): String =
    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(valor)

private fun round2(v: Double): Double = round(v * 100.0) / 100.0

private fun dataIsoMapaHoje(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun formatarDataMapaBr(iso: String): String = try {
    val parse = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val format = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    format.format(parse.parse(iso)!!)
} catch (_: Exception) {
    iso
}

private fun millisUtcMapa(iso: String): Long {
    val partes = iso.split("-")
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(Calendar.YEAR, partes.getOrNull(0)?.toIntOrNull() ?: 1970)
        set(Calendar.MONTH, (partes.getOrNull(1)?.toIntOrNull() ?: 1) - 1)
        set(Calendar.DAY_OF_MONTH, partes.getOrNull(2)?.toIntOrNull() ?: 1)
    }
    return cal.timeInMillis
}

private fun isoDeMillisMapa(ms: Long): String {
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = ms
    }
    return "%04d-%02d-%02d".format(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )
}

/** Card "TAXAS DO DIA" no topo do mapa: mostra as taxas marcadas e abre a seleção. */
@Composable
private fun CardTaxasDoDia(
    taxa: TaxaGuiaMapa,
    habilitado: Boolean,
    aoAbrir: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "TAXAS DO DIA",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                if (habilitado) {
                    OutlinedButton(onClick = aoAbrir) {
                        Text(
                            if (taxa.escolhidas.isEmpty()) "Marcar" else "Alterar",
                            fontSize = 12.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            if (taxa.escolhidas.isEmpty()) {
                Text(
                    "Nenhuma taxa marcada para cobrar hoje.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                taxa.escolhidas.forEach { t ->
                    Text(
                        "${t.nome.orEmpty()} · ${dinheiro(t.valor)} / pessoa",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/** Diálogo para marcar quais taxas de acesso serão cobradas no passeio (por mapa). */
@Composable
private fun DialogTaxasDoDia(
    taxa: TaxaGuiaMapa,
    salvando: Boolean,
    aoFechar: () -> Unit,
    aoSalvar: (List<Int>) -> Unit,
) {
    var marcados by remember { mutableStateOf(taxa.escolhidas_ids.toSet()) }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text("Taxas do dia") },
        text = {
            Column {
                Text(
                    "Marque todas as taxas cobradas no passeio. Elas entram no valor a receber de cada reserva.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                taxa.opcoes.forEach { op ->
                    val marcado = op.id in marcados
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !salvando) {
                                marcados = if (marcado) marcados - op.id else marcados + op.id
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = marcado,
                            onCheckedChange = null,
                            enabled = !salvando,
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(op.nome.orEmpty(), fontWeight = FontWeight.SemiBold)
                            Text(
                                "${dinheiro(op.valor)} por pessoa",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { aoSalvar(marcados.toList()) },
                enabled = !salvando,
            ) {
                if (salvando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = aoFechar, enabled = !salvando) {
                Text("Cancelar")
            }
        },
    )
}
