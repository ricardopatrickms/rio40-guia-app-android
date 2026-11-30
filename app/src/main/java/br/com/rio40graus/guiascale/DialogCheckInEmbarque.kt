package br.com.rio40graus.guiascale

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.rio40graus.guiascale.rede.FormaPagamento
import br.com.rio40graus.guiascale.ui.tema.FormaBotao
import br.com.rio40graus.guiascale.ui.tema.FormaBotaoPequeno
import br.com.rio40graus.guiascale.rede.IdiomaOpcao
import br.com.rio40graus.guiascale.rede.ItemPagamento
import br.com.rio40graus.guiascale.rede.ParcelaOpcao
import br.com.rio40graus.guiascale.rede.ReservaEmbarque
import br.com.rio40graus.guiascale.rede.RespostaMotivos
import br.com.rio40graus.guiascale.rede.STATUS_CHECK_IN
import br.com.rio40graus.guiascale.rede.STATUS_NO_SHOW
import br.com.rio40graus.guiascale.rede.STATUS_PARCIAL
import br.com.rio40graus.guiascale.rede.STATUS_RESERVADO
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round

/**
 * Modal de check-in do cliente — espelho do PickupCheckinDialog do web:
 * status (seletor), pagamentos com resumo financeiro e idioma.
 */
data class AcoesCheckIn(
    val carregarMotivos: ((RespostaMotivos?, String?) -> Unit) -> Unit,
    val carregarFormas: ((List<FormaPagamento>?, String?) -> Unit) -> Unit,
    val carregarParcelas: ((List<ParcelaOpcao>?, String?) -> Unit) -> Unit,
    val carregarIdiomas: ((List<IdiomaOpcao>?, String?) -> Unit) -> Unit,
    val trocarStatus: (statusId: Int, motivoId: Int?, parcial: Map<String, Int>?, aoTerminar: (String?) -> Unit) -> Unit,
    val salvarPagamentos: (List<ItemPagamento>, aoTerminar: (String?) -> Unit) -> Unit,
    val salvarIdioma: (idiomaId: Int, aoTerminar: (String?) -> Unit) -> Unit,
)

private data class EntradaPagamento(
    val tipo: String = "",
    val formaId: Int? = null,
    val parcelaId: Int? = null,
    val valor: Double = 0.0,
    val pagId: Int? = null,
    val sugerido: Boolean = false,
)

private data class OpcaoStatus(
    val id: Int,
    val rotulo: String,
    val permitido: Boolean,
    val corAtiva: Color,
)

@Composable
fun DialogCheckInEmbarque(
    reserva: ReservaEmbarque,
    /** Nome do tour do mapa — igual ao `tour_name` do web (não o passeio/produto). */
    nomeTour: String? = null,
    bloqueado: Boolean,
    enviando: Boolean,
    acoes: AcoesCheckIn,
    aoFechar: () -> Unit,
    aoRecarregar: () -> Unit,
    /**
     * Última reserva ainda em aberto do mapa (Geocheck-in): abre sozinha e não
     * fecha até ter status — o mesmo popup obrigatório do Mapa de embarque.
     */
    obrigatorio: Boolean = false,
) {
    val contexto = LocalContext.current
    var erro by remember { mutableStateOf<String?>(null) }
    var pagamentoSalvo by remember { mutableStateOf(false) }
    var salvandoStatus by remember { mutableStateOf(false) }
    var salvandoPagamento by remember { mutableStateOf(false) }
    var salvandoIdioma by remember { mutableStateOf(false) }

    var dialogoMotivo by remember { mutableStateOf(false) }
    var dialogoParcial by remember { mutableStateOf(false) }
    /*
     * Trava de envio, sem tela a mais: o status só vai para a API pelo toque
     * do guia numa opção do seletor (ou no botão do motivo / do parcial), e só
     * para a reserva que estava na tela quando ele ABRIU o seletor. Se o
     * diálogo passar a mostrar outra reserva (no Geocheck-in ele troca do
     * penúltimo para o último ponto sem fechar), nada é enviado.
     */
    var reservaAoAbrir by remember { mutableStateOf<Int?>(null) }
    var reservaArmada by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(reserva.id) {
        reservaArmada = null
        dialogoMotivo = false
        dialogoParcial = false
    }

    var motivos by remember { mutableStateOf<RespostaMotivos?>(null) }
    var carregandoMotivos by remember { mutableStateOf(false) }
    var categoriaId by remember { mutableStateOf<Int?>(null) }
    var motivoId by remember { mutableStateOf<Int?>(null) }

    var adulto by remember { mutableStateOf((reserva.parcial?.adulto ?: 0).toString()) }
    var chd by remember { mutableStateOf((reserva.parcial?.chd ?: 0).toString()) }
    var infantil by remember { mutableStateOf((reserva.parcial?.infantil ?: 0).toString()) }
    var jovem by remember { mutableStateOf((reserva.parcial?.jovem ?: 0).toString()) }
    var idoso by remember { mutableStateOf((reserva.parcial?.idoso ?: 0).toString()) }

    var formas by remember { mutableStateOf<List<FormaPagamento>>(emptyList()) }
    var parcelas by remember { mutableStateOf<List<ParcelaOpcao>>(emptyList()) }
    var idiomas by remember { mutableStateOf<List<IdiomaOpcao>>(emptyList()) }
    var carregandoPag by remember { mutableStateOf(true) }

    val entradas = remember {
        mutableStateListOf<EntradaPagamento>()
    }
    // Só remonta as formas se o conteúdo gravado mudou — um refresh de status
    // não pode apagar o que o guia ainda está digitando no pagamento.
    val assinaturaPagamentos = reserva.pagamentos.joinToString("|") {
        "${it.pag_id}:${it.forma_id}:${it.valor}:${it.parcela_id}:${it.tipo}"
    }
    LaunchedEffect(reserva.id, assinaturaPagamentos) {
        entradas.clear()
        reserva.pagamentos.forEach { p ->
            entradas.add(
                EntradaPagamento(
                    tipo = p.tipo.orEmpty(),
                    formaId = p.forma_id.takeIf { it > 0 },
                    parcelaId = p.parcela_id,
                    valor = p.valor,
                    pagId = p.pag_id.takeIf { it > 0 },
                ),
            )
        }
    }

    var idiomaId by remember {
        mutableStateOf(
            reserva.idioma_id
                ?: idiomas.firstOrNull { it.codigo == reserva.idioma }?.id,
        )
    }

    // Status local: o botão muda na hora; o refresh silencioso confirma depois.
    var statusLocal by remember(reserva.id) { mutableStateOf(reserva.status?.id) }
    LaunchedEffect(reserva.status?.id) {
        statusLocal = reserva.status?.id
    }

    val totalPax = reserva.total ?: (reserva.adt + reserva.chd + reserva.inf + reserva.jovem + reserva.idoso)
    val paxTexto = listOf(
        reserva.adt to "ADT",
        reserva.chd to "CHD",
        reserva.inf to "INF",
        reserva.jovem to "Jovem",
        reserva.idoso to "Idoso",
    ).filter { it.first > 0 }.joinToString(" · ") { "${it.first} ${it.second}" }.ifBlank { "—" }

    val opcoesStatus = listOf(
        OpcaoStatus(STATUS_CHECK_IN, "Check-in", true, Color(0xFF16A34A)),
        OpcaoStatus(STATUS_RESERVADO, "Reservado", false, Color(0xFF3B82F6)),
        // Mesma cor do web / painel rio40graus (#da4553).
        OpcaoStatus(STATUS_NO_SHOW, "No show", true, Color(0xFFDA4553)),
        OpcaoStatus(STATUS_PARCIAL, "Parcial", true, Color(0xFF3B82F6)),
    )
    val statusAtual = statusLocal
    val opcaoAtual = opcoesStatus.firstOrNull { it.id == statusAtual }
        ?: OpcaoStatus(statusAtual ?: 0, reserva.status?.nome ?: "Status", false, Color(0xFF94A3B8))

    LaunchedEffect(Unit) {
        carregandoPag = true
        var pendentes = 3
        fun pronto() {
            pendentes--
            if (pendentes <= 0) carregandoPag = false
        }
        acoes.carregarFormas { lista, falha ->
            if (falha != null) erro = falha else formas = lista.orEmpty()
            pronto()
        }
        acoes.carregarParcelas { lista, falha ->
            if (falha != null) erro = falha else parcelas = lista.orEmpty()
            pronto()
        }
        acoes.carregarIdiomas { lista, falha ->
            if (falha != null) erro = falha
            else {
                idiomas = lista.orEmpty()
                if (idiomaId == null) {
                    idiomaId = lista.orEmpty().firstOrNull { it.codigo == reserva.idioma }?.id
                        ?: reserva.idioma_id
                }
            }
            pronto()
        }
    }

    LaunchedEffect(dialogoMotivo) {
        if (dialogoMotivo && motivos == null && !carregandoMotivos) {
            carregandoMotivos = true
            acoes.carregarMotivos { lista, falha ->
                carregandoMotivos = false
                if (falha != null) erro = falha else motivos = lista
            }
        }
    }

    fun gravarStatus(statusId: Int, motivo: Int? = null, parcial: Map<String, Int>? = null) {
        // Trava: só grava a reserva armada na escolha, e uma vez por toque.
        if (reservaArmada != reserva.id || salvandoStatus) {
            if (reservaArmada != reserva.id) {
                reservaArmada = null
                dialogoMotivo = false
                dialogoParcial = false
            }
            return
        }
        erro = null
        salvandoStatus = true
        acoes.trocarStatus(statusId, motivo, parcial) { falha ->
            salvandoStatus = false
            if (falha == null) {
                // Aviso a cada check-in, com o ponto marcado: o guia sabe que
                // gravou antes de a modal passar para a próxima reserva.
                if (statusId == STATUS_CHECK_IN) {
                    val quem = listOfNotNull(
                        reserva.embarque?.takeIf { it.isNotBlank() },
                        reserva.pax?.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    Toast.makeText(
                        contexto,
                        contexto.getString(R.string.check_in_feito) + if (quem.isBlank()) "" else "\n$quem",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                statusLocal = statusId
                reservaArmada = null
                dialogoMotivo = false
                dialogoParcial = false
                aoRecarregar()
            } else {
                erro = falha
            }
        }
    }

    fun escolherStatus(id: Int) {
        if (bloqueado || salvandoStatus || enviando) return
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

    val tipos = remember(formas) {
        formas.mapNotNull { it.tipo?.takeIf { t -> t.isNotBlank() } }.distinct().sorted()
    }

    fun formaDe(e: EntradaPagamento) = formas.firstOrNull { it.id == e.formaId }
    fun ehCredito(e: EntradaPagamento) = formaDe(e)?.credito == true
    fun taxaDa(e: EntradaPagamento): Double {
        if (!ehCredito(e)) return 0.0
        val p = e.parcelaId?.let { id -> parcelas.firstOrNull { it.id == id } }
            ?: parcelas.firstOrNull { it.id == 1 }
        return p?.taxa ?: 0.0
    }
    fun naMaquina(e: EntradaPagamento): Double {
        val base = e.valor
        return centavos(base + centavos(base * taxaDa(e) / 100.0))
    }
    fun baseQueFecha(idx: Int): Double {
        val outras = entradas.mapIndexed { i, e -> if (i == idx) 0.0 else e.valor }.sum()
        return centavos(max(0.0, reserva.a_receber - outras))
    }

    val somaBases = entradas.sumOf { it.valor }
    val somaRecebido = entradas.sumOf { naMaquina(it) }
    val diferenca = centavos(somaBases - reserva.a_receber)

    AlertDialog(
        onDismissRequest = { if (!obrigatorio && !enviando && !salvandoStatus && !salvandoPagamento) aoFechar() },
        // Último embarque: outra cor, para não se confundir com a modal comum.
        containerColor = if (obrigatorio) Color(0xFFFFFBEB) else AlertDialogDefaults.containerColor,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // A mesma frase do popup dos EMBARQUES DO DIA, em destaque.
                if (obrigatorio) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFBBF24))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "ÚLTIMO EMBARQUE",
                            color = Color(0xFF451A03),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            "Marque o status desta reserva para continuar.",
                            color = Color(0xFF451A03),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lucide_map_pin),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        stringResource(R.string.checkin_titulo),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                // Igual ao web (DialogDescription): hotel, pax/apto e tour centralizados.
                Text(
                    reserva.embarque.orEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    buildString {
                        append(reserva.pax?.takeIf { it.isNotBlank() } ?: stringResource(R.string.checkin_cliente_ausente))
                        reserva.apto?.takeIf { it.isNotBlank() }?.let { append(" · Apto $it") }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                // Web usa `tour_name` (mapa.tour), não o produto/passeio (Premium Mais).
                nomeTour?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        it,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lucide_clock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        reserva.hora?.take(5) ?: "--:--",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (statusAtual == STATUS_CHECK_IN) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            painter = painterResource(R.drawable.ic_lucide_check_circle_2),
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            stringResource(R.string.check_in_feito),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF16A34A),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Secao(
                    titulo = stringResource(R.string.checkin_capacidade),
                    icone = R.drawable.ic_lucide_users,
                ) {
                    Text(paxTexto, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        stringResource(R.string.checkin_total_pax, totalPax),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Secao(
                    titulo = stringResource(R.string.checkin_status),
                    icone = R.drawable.ic_lucide_clipboard_check,
                ) {
                    if (obrigatorio) {
                        Text(
                            "ÚLTIMO EMBARQUE",
                            color = Color(0xFF451A03),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFBBF24))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    SeletorStatus(
                        atual = opcaoAtual,
                        opcoes = opcoesStatus.filter { it.permitido || it.id == statusAtual },
                        bloqueado = bloqueado || salvandoStatus || enviando,
                        carregando = salvandoStatus || enviando,
                        aoAbrir = { reservaAoAbrir = reserva.id },
                        aoEscolher = ::escolherStatus,
                    )
                }

                Secao(
                    titulo = stringResource(R.string.checkin_pagamentos),
                    icone = R.drawable.ic_lucide_wallet,
                ) {
                    if (carregandoPag) {
                        Text(
                            stringResource(R.string.checkin_carregando_formas),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (tipos.isEmpty()) {
                        Text(
                            stringResource(R.string.checkin_formas_erro),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    } else {
                        Text(
                            stringResource(R.string.checkin_formas_pagamento),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (entradas.isEmpty()) {
                            Text(
                                stringResource(R.string.checkin_sem_forma),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        entradas.forEachIndexed { idx, entrada ->
                            CartaoPagamento(
                                entrada = entrada,
                                tipos = tipos,
                                formas = formas,
                                parcelas = parcelas,
                                bloqueado = bloqueado,
                                naMaquina = if (ehCredito(entrada) && taxaDa(entrada) > 0) naMaquina(entrada) else null,
                                taxa = taxaDa(entrada),
                                aoMudarTipo = { t ->
                                    entradas[idx] = entrada.copy(tipo = t, formaId = null, parcelaId = null)
                                },
                                aoMudarForma = { id ->
                                    val forma = formas.firstOrNull { it.id == id }
                                    val sugerir = entrada.valor <= 0
                                    entradas[idx] = entrada.copy(
                                        formaId = id,
                                        parcelaId = if (forma?.credito == true) {
                                            entrada.parcelaId ?: parcelas.firstOrNull()?.id
                                        } else null,
                                        valor = if (sugerir) baseQueFecha(idx) else entrada.valor,
                                        sugerido = sugerir,
                                    )
                                },
                                aoMudarParcela = { id ->
                                    entradas[idx] = entrada.copy(
                                        parcelaId = id,
                                        valor = if (entrada.sugerido) baseQueFecha(idx) else entrada.valor,
                                    )
                                },
                                aoMudarValor = { v ->
                                    entradas[idx] = entrada.copy(valor = v, sugerido = false)
                                },
                                aoRemover = { entradas.removeAt(idx) },
                            )
                        }
                        // Web: outline size="sm", alinhado à esquerda, canto ~md (não pílula).
                        OutlinedButton(
                            onClick = { entradas.add(EntradaPagamento()) },
                            enabled = !bloqueado,
                            shape = FormaBotaoPequeno,
                            modifier = Modifier
                                .align(Alignment.Start)
                                .height(32.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline,
                            ),
                        ) {
                            Text("+ ", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(
                                stringResource(R.string.checkin_adicionar_forma),
                                fontSize = 12.sp,
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(top = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )

                        ResumoFinanceiro(
                            recebido = somaRecebido,
                            aReceber = reserva.a_receber,
                            diferenca = diferenca,
                            faltaOuExcesso = centavos(reserva.a_receber - somaBases),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            Button(
                                onClick = {
                                    salvandoPagamento = true
                                    erro = null
                                    pagamentoSalvo = false
                                    val itens = entradas
                                        .filter { it.formaId != null && it.valor > 0 }
                                        .map {
                                            ItemPagamento(
                                                forma_id = it.formaId!!,
                                                valor = centavos(it.valor),
                                                parcela_id = if (ehCredito(it)) it.parcelaId else null,
                                                pag_id = it.pagId,
                                            )
                                        }
                                    acoes.salvarPagamentos(itens) { falha ->
                                        salvandoPagamento = false
                                        if (falha == null) {
                                            pagamentoSalvo = true
                                            aoRecarregar()
                                        } else {
                                            erro = falha
                                        }
                                    }
                                },
                                // Só habilita com ao menos um pagamento VÁLIDO (forma
                                // escolhida + valor > 0) — mesmo filtro do salvar. Linha
                                // de forma vazia não habilita o botão.
                                enabled = !bloqueado && !salvandoPagamento &&
                                    entradas.any { it.formaId != null && it.valor > 0 },
                                shape = FormaBotao,
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            ) {
                                if (salvandoPagamento) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    stringResource(R.string.checkin_salvar_pagamento),
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }

                Secao(
                    titulo = stringResource(R.string.checkin_idioma),
                    icone = R.drawable.ic_lucide_languages,
                ) {
                    MenuSimples(
                        rotulo = idiomas.firstOrNull { it.id == idiomaId }?.let { rotuloIdiomaBandeira(it) }
                            ?: stringResource(R.string.checkin_selecionar_idioma),
                        opcoes = idiomas.map { it.id to rotuloIdiomaBandeira(it) },
                        selecionadoId = idiomaId,
                        bloqueado = bloqueado || salvandoIdioma,
                        aoEscolher = { id ->
                            idiomaId = id
                            salvandoIdioma = true
                            acoes.salvarIdioma(id) { falha ->
                                salvandoIdioma = false
                                if (falha == null) aoRecarregar() else erro = falha
                            }
                        },
                    )
                }

                erro?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            // Footer: mensagem de sucesso acima do "Fechar", à direita (igual ao iOS).
            Column(horizontalAlignment = Alignment.End) {
                if (pagamentoSalvo && erro == null) {
                    Text(
                        stringResource(R.string.checkin_pagamento_salvo),
                        color = Color(0xFF16A34A),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                // Popup obrigatório: sem "Fechar" — só sai marcando o status.
                if (!obrigatorio) {
                    TextButton(
                        onClick = aoFechar,
                        enabled = !enviando && !salvandoStatus && !salvandoPagamento,
                    ) {
                        Text(stringResource(R.string.fechar))
                    }
                }
            }
        },
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = !obrigatorio,
            dismissOnClickOutside = !obrigatorio,
        ),
    )

    // Gravando o status: nada aceita toque até terminar.
    if (salvandoStatus) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {},
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
            ),
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator()
                Text(stringResource(R.string.salvando))
            }
        }
    }

    if (dialogoMotivo) {
        AlertDialog(
            onDismissRequest = { if (!salvandoStatus) dialogoMotivo = false },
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
                            MenuSimples(
                                rotulo = motivos!!.categorias.firstOrNull { it.id == categoriaId }?.nome
                                    ?: stringResource(R.string.checkin_categoria),
                                opcoes = motivos!!.categorias.map { it.id to (it.nome ?: "#${it.id}") },
                                aoEscolher = { categoriaId = it; motivoId = null },
                            )
                            val filtrados = motivos!!.motivos.filter {
                                categoriaId == null || it.categoria_id == categoriaId
                            }
                            MenuSimples(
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
                    enabled = motivoId != null && !salvandoStatus,
                ) { Text(stringResource(R.string.confirmar)) }
            },
            dismissButton = {
                TextButton(onClick = { dialogoMotivo = false }, enabled = !salvandoStatus) {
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
            onDismissRequest = { if (!salvandoStatus) dialogoParcial = false },
            title = { Text(stringResource(R.string.checkin_parcial_titulo)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    enabled = !invalido && !salvandoStatus,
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
                TextButton(onClick = { dialogoParcial = false }, enabled = !salvandoStatus) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        )
    }
}

@Composable
private fun Secao(
    titulo: String,
    icone: Int? = null,
    conteudo: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icone != null) {
                Icon(
                    painter = painterResource(icone),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                titulo,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            )
        }
        conteudo()
    }
}

@Composable
private fun SeletorStatus(
    atual: OpcaoStatus,
    opcoes: List<OpcaoStatus>,
    bloqueado: Boolean,
    carregando: Boolean = false,
    /** O guia abriu a lista: quem chama guarda para qual reserva foi. */
    aoAbrir: () -> Unit = {},
    aoEscolher: (Int) -> Unit,
) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(atual.corAtiva)
                .clickable(enabled = !bloqueado && !carregando) { aoAbrir(); aberto = true }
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
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = Color.White)
            }
        }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            opcoes.forEach { op ->
                DropdownMenuItem(
                    text = { Text(op.rotulo, fontWeight = FontWeight.SemiBold) },
                    enabled = op.permitido,
                    onClick = {
                        aberto = false
                        if (op.permitido) aoEscolher(op.id)
                    },
                )
            }
        }
    }
}

@Composable
private fun MenuSimples(
    rotulo: String,
    opcoes: List<Pair<Int, String>>,
    bloqueado: Boolean = false,
    selecionadoId: Int? = null,
    aoEscolher: (Int) -> Unit,
) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable(enabled = !bloqueado && opcoes.isNotEmpty()) { aberto = true }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(rotulo, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            opcoes.forEach { (id, nome) ->
                val selecionado = id == selecionadoId
                DropdownMenuItem(
                    text = { Text(nome) },
                    leadingIcon = if (selecionado) {
                        {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                    modifier = if (selecionado) {
                        Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    } else {
                        Modifier
                    },
                    onClick = {
                        aberto = false
                        aoEscolher(id)
                    },
                )
            }
        }
    }
}

/** Igual ao web (`LANG_FLAG` + código): 🇺🇸 EN */
private fun rotuloIdiomaBandeira(opcao: IdiomaOpcao): String {
    val codigo = opcao.codigo?.trim()?.uppercase(Locale.US)?.take(2).orEmpty()
    if (codigo.isEmpty()) return opcao.nome.orEmpty()
    val bandeira = when (codigo) {
        "PT", "BR" -> "🇧🇷"
        "EN" -> "🇺🇸"
        "ES" -> "🇪🇸"
        "FR" -> "🇫🇷"
        "IT" -> "🇮🇹"
        "DE" -> "🇩🇪"
        else -> "🏳️"
    }
    return "$bandeira  $codigo"
}

@Composable
private fun CartaoPagamento(
    entrada: EntradaPagamento,
    tipos: List<String>,
    formas: List<FormaPagamento>,
    parcelas: List<ParcelaOpcao>,
    bloqueado: Boolean,
    naMaquina: Double?,
    taxa: Double,
    aoMudarTipo: (String) -> Unit,
    aoMudarForma: (Int) -> Unit,
    aoMudarParcela: (Int) -> Unit,
    aoMudarValor: (Double) -> Unit,
    aoRemover: () -> Unit,
) {
    val formasDoTipo = formas.filter { it.tipo == entrada.tipo }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MenuTexto(
            rotulo = entrada.tipo.ifBlank { stringResource(R.string.checkin_tipo) },
            opcoes = tipos,
            bloqueado = bloqueado,
            aoEscolher = aoMudarTipo,
        )
        MenuSimples(
            rotulo = formas.firstOrNull { it.id == entrada.formaId }?.nome
                ?: stringResource(R.string.checkin_forma),
            opcoes = formasDoTipo.map { it.id to (it.nome ?: "#${it.id}") },
            bloqueado = bloqueado || entrada.tipo.isBlank(),
            aoEscolher = aoMudarForma,
        )
        if (formas.firstOrNull { it.id == entrada.formaId }?.credito == true) {
            MenuSimples(
                rotulo = parcelas.firstOrNull { it.id == entrada.parcelaId }?.let {
                    buildString {
                        append(it.nome.orEmpty())
                        if (it.taxa > 0) append(" (${formatarPct(it.taxa)}%)")
                    }
                } ?: stringResource(R.string.checkin_parcela),
                opcoes = parcelas.map {
                    it.id to buildString {
                        append(it.nome.orEmpty())
                        if (it.taxa > 0) append(" (${formatarPct(it.taxa)}%)")
                    }
                },
                bloqueado = bloqueado,
                aoEscolher = aoMudarParcela,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = if (entrada.valor == 0.0) "" else String.format(Locale.US, "%.2f", entrada.valor),
                onValueChange = { txt ->
                    aoMudarValor(txt.replace(',', '.').toDoubleOrNull() ?: 0.0)
                },
                label = { Text(stringResource(R.string.checkin_valor)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                enabled = !bloqueado,
            )
            IconButton(onClick = aoRemover, enabled = !bloqueado) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.checkin_remover), tint = MaterialTheme.colorScheme.error)
            }
        }
        if (naMaquina != null && entrada.valor > 0) {
            Text(
                text = stringResource(R.string.checkin_na_maquina, brl(naMaquina), formatarPct(taxa)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MenuTexto(
    rotulo: String,
    opcoes: List<String>,
    bloqueado: Boolean,
    aoEscolher: (String) -> Unit,
) {
    var aberto by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                .clickable(enabled = !bloqueado) { aberto = true }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(rotulo, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
        DropdownMenu(expanded = aberto, onDismissRequest = { aberto = false }) {
            opcoes.forEach { t ->
                DropdownMenuItem(
                    text = { Text(t) },
                    onClick = {
                        aberto = false
                        aoEscolher(t)
                    },
                )
            }
        }
    }
}

@Composable
private fun ResumoFinanceiro(
    recebido: Double,
    aReceber: Double,
    diferenca: Double,
    faltaOuExcesso: Double,
) {
    val rotulo = when {
        abs(diferenca) < 0.005 -> stringResource(R.string.checkin_total)
        diferenca < 0 -> stringResource(R.string.checkin_falta)
        else -> stringResource(R.string.checkin_excesso)
    }
    val cor = when {
        abs(diferenca) < 0.005 -> Color(0xFF16A34A)
        diferenca < 0 -> MaterialTheme.colorScheme.error
        else -> Color(0xFF1D4ED8)
    }
    val formaCard = RoundedCornerShape(6.dp)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.checkin_resumo).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
        // Igual ao web (grid-cols-2): mesma largura e mesma altura nos dois cards.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, formaCard)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        formaCard,
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LinhaResumo(
                    rotulo = stringResource(R.string.checkin_recebido),
                    valor = brl(recebido),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LinhaResumo(
                    rotulo = rotulo,
                    valor = brl(abs(faltaOuExcesso)),
                    cor = cor,
                    negrito = true,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        formaCard,
                    )
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                        formaCard,
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    stringResource(R.string.checkin_a_receber).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    brl(aReceber),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LinhaResumo(
    rotulo: String,
    valor: String,
    cor: Color = Color.Unspecified,
    negrito: Boolean = false,
) {
    // Rótulo em cima e valor embaixo: no card estreito (metade da largura) o
    // valor não cabe ao lado e quebrava/cortava; empilhado, aparece inteiro.
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = rotulo,
            style = MaterialTheme.typography.bodySmall,
            color = if (cor == Color.Unspecified) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                cor
            },
            fontWeight = if (negrito) FontWeight.SemiBold else FontWeight.Normal,
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            color = if (cor == Color.Unspecified) {
                MaterialTheme.colorScheme.onSurface
            } else {
                cor
            },
            fontWeight = if (negrito) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

private fun centavos(v: Double) = round(v * 100.0) / 100.0

private fun brl(v: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(v)

private fun formatarPct(v: Double): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).apply {
        maximumFractionDigits = 2
    }.format(v)
