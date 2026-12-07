package br.com.rio40graus.guiascale

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import android.widget.Toast
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonPin
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import br.com.rio40graus.guiascale.dados.BancoLocal
import br.com.rio40graus.guiascale.dados.Posicao
import br.com.rio40graus.guiascale.rastreio.Aparelho
import br.com.rio40graus.guiascale.rastreio.EstadoRastreio
import br.com.rio40graus.guiascale.push.Avisos
import br.com.rio40graus.guiascale.push.Dispositivo
import br.com.rio40graus.guiascale.rastreio.RastreioService
import br.com.rio40graus.guiascale.radar.TelaRadar
import br.com.rio40graus.guiascale.rede.AgendaDoGuia
import br.com.rio40graus.guiascale.rede.PaginaFaturas
import br.com.rio40graus.guiascale.rede.BloqueioGuia
import br.com.rio40graus.guiascale.rede.DiasSemanaGuia
import br.com.rio40graus.guiascale.rede.FichaGuia
import br.com.rio40graus.guiascale.rede.FormaPagamento
import br.com.rio40graus.guiascale.rede.TaxasAutonomiaBody
import br.com.rio40graus.guiascale.rede.IdiomaOpcao
import br.com.rio40graus.guiascale.rede.ItemPagamento
import br.com.rio40graus.guiascale.rede.ItemPagamentoFornecedor
import br.com.rio40graus.guiascale.rede.ItemProdutoReserva
import br.com.rio40graus.guiascale.rede.PedidoProdutosReserva
import br.com.rio40graus.guiascale.rede.ReservaVitrine
import br.com.rio40graus.guiascale.rede.KpisDoPainel
import br.com.rio40graus.guiascale.rede.MapaEmbarque
import br.com.rio40graus.guiascale.rede.OcorrenciaMapa
import br.com.rio40graus.guiascale.rede.ParcelaOpcao
import br.com.rio40graus.guiascale.rede.PasseiosDoGuia
import br.com.rio40graus.guiascale.rede.PedidoBloqueios
import br.com.rio40graus.guiascale.rede.PedidoOrdemReservas
import br.com.rio40graus.guiascale.rede.PedidoIdioma
import br.com.rio40graus.guiascale.rede.PedidoInicioEmbarque
import br.com.rio40graus.guiascale.rede.PedidoLogin
import br.com.rio40graus.guiascale.rede.PedidoOcorrencia
import br.com.rio40graus.guiascale.rede.PedidoPagamentos
import br.com.rio40graus.guiascale.rede.PedidoPagamentosFornecedor
import br.com.rio40graus.guiascale.rede.PedidoQuantidadeReserva
import br.com.rio40graus.guiascale.rede.PedidoQuantidadesFornecedor
import br.com.rio40graus.guiascale.rede.PedidoRemoverBloqueios
import br.com.rio40graus.guiascale.rede.PedidoSolicitacoes
import br.com.rio40graus.guiascale.rede.PedidoStatus
import br.com.rio40graus.guiascale.rede.PedidoChecklistFeito
import br.com.rio40graus.guiascale.rede.ProgressoDaLei
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.runtime.key
import br.com.rio40graus.guiascale.rede.CandidatoItem
import br.com.rio40graus.guiascale.rede.GuiaSelectItem
import br.com.rio40graus.guiascale.rede.Rede
import br.com.rio40graus.guiascale.rede.AtividadeDespesa
import br.com.rio40graus.guiascale.rede.DespesaSemPreco
import br.com.rio40graus.guiascale.rede.PedidoDespesaExtra
import androidx.activity.compose.rememberLauncherForActivityResult
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import br.com.rio40graus.guiascale.rede.RespostaMotivos
import br.com.rio40graus.guiascale.rede.STATUS_CHECK_IN
import br.com.rio40graus.guiascale.rede.Sessao
import br.com.rio40graus.guiascale.rede.SolicitacaoTrabalho
import br.com.rio40graus.guiascale.rede.TarefaChecklist
import br.com.rio40graus.guiascale.rede.mensagemDeErro
import br.com.rio40graus.guiascale.rede.mensagemDeErroLogin
import br.com.rio40graus.guiascale.rede.nomeDoGuia
import br.com.rio40graus.guiascale.rede.usuIdDoGuia
import br.com.rio40graus.guiascale.ui.tema.CoresExtras
import br.com.rio40graus.guiascale.ui.tema.FormaBotao
import br.com.rio40graus.guiascale.ui.tema.FormaBotaoPequeno
import br.com.rio40graus.guiascale.ui.tema.FormaCampo
import br.com.rio40graus.guiascale.ui.tema.FormaCartao
import br.com.rio40graus.guiascale.ui.tema.TemaGuiaScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

/**
 * A única tela do app, por enquanto.
 *
 * Login, o botão que liga o rastreio e o estado da fila. Nada de mapa nem de
 * embarques: isso o guia já tem no app web, e este existe para a função que a
 * web não faz — capturar com o aparelho no bolso.
 *
 * A aparência acompanha a do app web (ver ui/tema/): mesma paleta, mesmas duas
 * fontes e o mesmo desenho de tela de entrada. É o mesmo guia usando os dois
 * no mesmo dia, e a troca não deve parecer troca de sistema.
 */
/** Aviso quando o admin ainda não escolheu um guia para inspecionar. */
private const val AVISO_SELECIONE_GUIA = "Selecione um guia para inspecionar."

/** Guia operacional sem login: só o mapa de embarque é inspecionável. */
private const val AVISO_GUIA_SEM_LOGIN =
    "Este guia não tem login; só o mapa de embarque está disponível."

class MainActivity : ComponentActivity() {

    /*
     * As permissões vêm em duas etapas, e a ordem não é escolha nossa: o
     * Android recusa o pedido de "o tempo todo" se a permissão comum ainda não
     * foi concedida. Por isso são dois lançadores, um chamando o outro.
     */
    // Um "iniciar embarque"/check-in pode estar esperando a resposta da
    // permissão para só então subir o rastreio (senão o app cai no Android 14+).
    private var aguardandoPermissaoParaRastrear = false
    private var mapaPendenteRastreio: Int? = null

    private val pedirLocalizacao = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { concedidas ->
        val fine = concedidas[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = concedidas[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        // Só agora, com a permissão concedida, é seguro subir o serviço: o FGS
        // do tipo `location` exige a permissão já dada no Android 14+.
        if ((fine || coarse) && aguardandoPermissaoParaRastrear) {
            RastreioService.iniciar(this, mapaPendenteRastreio)
        }
        aguardandoPermissaoParaRastrear = false
        mapaPendenteRastreio = null

        if (fine) pedirSegundoPlano()
    }

    private val pedirEmSegundoPlano = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* o estado é relido pela tela */ }

    // Recusou? Os avisos só não aparecem; o resto do app segue igual.
    private val pedirNotificacoes = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    /**
     * Android 13+ pede permissão para notificar. Pedida com o guia já logado
     * (antes disso o aviso não teria para quem ir), no login e a cada abertura
     * enquanto faltar. Não vira insistência: depois de duas recusas o próprio
     * sistema para de mostrar o diálogo.
     */
    private fun pedirPermissaoDeNotificacao() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (Avisos.podeNotificar(this)) return
        pedirNotificacoes.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        /*
         * Splash do sistema: fundo azul + ícone no centro (o SO arredonda).
         * Sem arte em tela cheia — só a marca circular sobre o azul.
         */
        var manterSplash = true
        installSplashScreen().setKeepOnScreenCondition { manterSplash }

        super.onCreate(savedInstanceState)
        /*
         * A partir do Android 15 o sistema desenha por baixo das barras quer o
         * app peça, quer não. Declarar aqui é o que permite tratar isso com
         * safeDrawingPadding lá embaixo, em vez de o título nascer colado no
         * relógio.
         */
        enableEdgeToEdge()
        Sessao.carregar(this)
        lifecycleScope.launch {
            delay(900)
            manterSplash = false
        }
        if (Sessao.autenticado && Sessao.nome.isNullOrBlank()) {
            atualizarPerfil()
        }
        if (Sessao.autenticado && !Sessao.ehAdmin) {
            pedirPermissaoDeNotificacao()
            // A cada abertura: conserta um registro que falhou sem sinal.
            lifecycleScope.launch { Dispositivo.registrar(this@MainActivity) }
        }

        setContent {
            TemaGuiaScale {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Tela(
                        aoEntrar = ::entrar,
                        aoSair = ::sair,
                        aoCarregarMapas = ::carregarMapas,
                        aoOrdenarReservas = ::ordenarReservas,
                        aoCarregarTrajeto = ::carregarTrajeto,
                        aoCheckIn = ::checkIn,
                        aoCarregarMotivos = ::carregarMotivos,
                        aoCarregarFormas = ::carregarFormas,
                        aoCarregarParcelas = ::carregarParcelas,
                        aoCarregarIdiomas = ::carregarIdiomas,
                        aoSalvarPagamentos = ::salvarPagamentos,
                        aoSalvarTaxas = ::salvarTaxasAutonomia,
                        aoSalvarIdioma = ::salvarIdioma,
                        aoCarregarOcorrencias = ::carregarOcorrencias,
                        aoCriarOcorrencia = ::criarOcorrencia,
                        aoEditarOcorrencia = ::editarOcorrencia,
                        aoExcluirOcorrencia = ::excluirOcorrencia,
                        aoCarregarAtividadesDespesa = ::carregarAtividadesDespesa,
                        aoCarregarDespesasSemPreco = ::carregarDespesasSemPreco,
                        aoAdicionarDespesaExtra = ::adicionarDespesaExtra,
                        aoExcluirDespesaExtra = ::excluirDespesaExtra,
                        aoCarregarChecklist = ::carregarChecklist,
                        aoMarcarChecklist = ::marcarChecklist,
                        aoCarregarPainel = ::carregarPainel,
                        aoCarregarPasseiosGuia = ::carregarPasseiosGuia,
                        aoCarregarAgenda = ::carregarAgenda,
                        aoCarregarFicha = ::carregarFicha,
                        aoCarregarFaturas = ::carregarFaturas,
                        aoEnviarComprovanteFatura = ::enviarComprovanteFatura,
                        aoBaixarComprovanteFatura = ::baixarComprovanteFatura,
                        aoCarregarLei = ::carregarLei,
                        aoSalvarLei = ::salvarLei,
                        aoCarregarBloqueios = ::carregarBloqueios,
                        aoCarregarDiasSemana = ::carregarDiasSemana,
                        aoCarregarDiasOcupados = ::carregarDiasOcupados,
                        aoSalvarBloqueios = ::salvarBloqueios,
                        aoRemoverBloqueios = ::removerBloqueios,
                        aoCarregarSolicitacoes = ::carregarSolicitacoes,
                        aoCriarSolicitacoes = ::criarSolicitacoes,
                        aoSalvarPagamentoFornecedor = ::salvarPagamentoFornecedor,
                        aoSalvarQuantidadesFornecedor = ::salvarQuantidadesFornecedor,
                        aoSalvarQuantidadeReserva = ::salvarQuantidadeReserva,
                        aoCarregarProdutos = ::carregarProdutos,
                        aoSalvarProdutos = ::salvarProdutos,
                        aoCarregarNomeGuia = ::carregarNomeGuia,
                        aoPedirPermissoes = ::pedirPermissoes,
                        aoLigar = { mapaId -> iniciarEmbarqueComTrava(mapaId) },
                        aoDesligar = { RastreioService.parar(this) },
                        aoAbrirBateria = ::abrirIsencaoDeBateria,
                    )
                }
            }
        }
    }

    private fun entrar(login: String, senha: String, aoTerminar: (String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.acesso(PedidoLogin(login = login, senha = senha))
                val token = resposta.access_token

                if (token.isNullOrBlank()) {
                    aoTerminar(getString(R.string.erro_login))
                } else if (resposta.tipo == "admin") {
                    // Admin: token vale nas rotas escala/*; entra em modo leitura.
                    Sessao.guardar(
                        this@MainActivity,
                        token,
                        login,
                        resposta.funcionario?.nome,
                        null,
                        tipo = "admin",
                    )
                    aoTerminar(null)
                } else {
                    Sessao.guardar(
                        this@MainActivity,
                        token,
                        login,
                        nomeDoGuia(resposta.user, resposta.guia),
                        usuIdDoGuia(resposta.user, resposta.guia),
                        tipo = "guia",
                    )
                    aoTerminar(null)
                    pedirPermissaoDeNotificacao()
                    Dispositivo.registrar(this@MainActivity)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErroLogin(this@MainActivity, erro))
            }
        }
    }

    /** Preenche o nome do guia quando a sessão antiga só tinha o login/e-mail. */
    private fun atualizarPerfil() {
        // Admin não tem guia/me (o token não vale nessa rota); nome já veio no login.
        if (Sessao.ehAdmin) return
        lifecycleScope.launch {
            try {
                val me = Rede.api.me()
                Sessao.guardarPerfil(
                    this@MainActivity,
                    nomeDoGuia(me.user, me.guia),
                    usuIdDoGuia(me.user, me.guia),
                    me.user?.user_metadata?.foto,
                )
            } catch (_: Exception) {
                // Sem nome o app continua; só exibe o login.
            }
        }
    }

    private fun carregarNomeGuia(aoTerminar: (String?) -> Unit) {
        // Admin: sem guia/me; usa o nome já guardado no login.
        if (Sessao.ehAdmin) {
            aoTerminar(Sessao.nomeExibicao)
            return
        }
        lifecycleScope.launch {
            try {
                val me = Rede.api.me()
                Sessao.guardarPerfil(
                    this@MainActivity,
                    nomeDoGuia(me.user, me.guia),
                    usuIdDoGuia(me.user, me.guia),
                    me.user?.user_metadata?.foto,
                )
                aoTerminar(Sessao.nomeExibicao)
            } catch (_: Exception) {
                aoTerminar(Sessao.nomeExibicao)
            }
        }
    }

    /**
     * Sair.
     *
     * A ordem importa. A captura é desligada ANTES de o token sumir: um serviço
     * em primeiro plano que continue gravando sem sessão enche a fila com
     * pontos que o envio vai recusar para sempre, e a notificação permanente
     * ficaria na barra de um guia que acha que saiu.
     *
     * O aviso ao servidor é o último passo e o único dispensável. Ele falha
     * sempre que não há sinal — que é metade do dia de trabalho — e nada disso
     * pode impedir alguém de sair do próprio app. O token expira sozinho.
     */
    private fun sair(aoTerminar: () -> Unit) {
        lifecycleScope.launch {
            RastreioService.parar(this@MainActivity)
            // Antes do logout: a rota precisa da sessão ainda viva.
            Dispositivo.remover(this@MainActivity)
            runCatching { Rede.api.logout() }
            Sessao.limpar(this@MainActivity)
            aoTerminar()
        }
    }

    private fun carregarMapas(data: String, aoTerminar: (List<MapaEmbarque>?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val mapas = if (Sessao.ehAdmin) {
                    val usuId = Sessao.guiaInspecionadoId
                    val parId = Sessao.guiaInspecionadoParId
                    if (usuId == null && parId == null) {
                        return@launch aoTerminar(null, AVISO_SELECIONE_GUIA)
                    }
                    Rede.api.mapaEmbarqueAdmin(usuId, parId, data).mapas
                } else {
                    Rede.api.mapaEmbarque(data).mapas
                }
                aoTerminar(mapas, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    /**
     * Trajeto já no servidor, um por mapa — cada embarque tem o seu rastro.
     */
    /** Salva a nova ordem das reservas do mapa (arrastar-para-ordenar). */
    private fun ordenarReservas(mapaId: Int, ids: List<Int>, aoTerminar: (String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.ordenarReservas(mapaId, PedidoOrdemReservas(ids))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarTrajeto(
        data: String,
        mapaIds: List<Int>,
        aoTerminar: (List<Pair<Double, Double>>?, String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                if (mapaIds.isEmpty()) {
                    aoTerminar(emptyList(), null)
                    return@launch
                }
                val pontos = mapaIds.flatMap { mapaId ->
                    Rede.api.listarPosicoes(data = data, mapaId = mapaId)
                        .posicoes
                        .map { it.latitude to it.longitude }
                }
                aoTerminar(pontos, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    /**
     * Troca de status no embarque (check-in, no-show ou parcial).
     *
     * O primeiro CHECK-IN do dia liga o rastreio (se ainda não estiver ligado
     * pelo "Iniciar embarque"), carimbando o mapa da reserva. Do primeiro
     * embarque em diante, cada ponto sai vinculado a esse mapa.
     */
    private fun checkIn(
        reservaId: Int,
        mapaId: Int,
        statusId: Int,
        motivoId: Int?,
        parcial: Map<String, Int>?,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val corpo = PedidoStatus(
                    status_id = statusId,
                    motivo_id = motivoId,
                    adulto = parcial?.get("adulto"),
                    chd = parcial?.get("chd"),
                    infantil = parcial?.get("infantil"),
                    jovem = parcial?.get("jovem"),
                    idoso = parcial?.get("idoso"),
                )
                val resposta = Rede.api.trocarStatus(reservaId, corpo)

                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                    return@launch
                }

                if (statusId == STATUS_CHECK_IN && !EstadoRastreio.ativo(this@MainActivity)) {
                    // Pela trava também: o check-in entra, mas o GPS só liga
                    // se nenhum outro aparelho já estiver rastreando.
                    iniciarEmbarqueComTrava(mapaId)
                }

                aoTerminar(null)
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarMotivos(aoTerminar: (RespostaMotivos?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.statusMotivos(), null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarFormas(aoTerminar: (List<FormaPagamento>?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.formasPagamento().formas, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarParcelas(aoTerminar: (List<ParcelaOpcao>?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.parcelas().parcelas, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarIdiomas(aoTerminar: (List<IdiomaOpcao>?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.idiomas().idiomas, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarPagamentos(
        reservaId: Int,
        itens: List<ItemPagamento>,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.salvarPagamentos(reservaId, PedidoPagamentos(itens))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarTaxasAutonomia(
        mapaId: Int,
        taxIds: List<Int>,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.salvarTaxasAutonomia(mapaId, TaxasAutonomiaBody(taxIds))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarQuantidadeReserva(
        reservaId: Int,
        quantidades: PedidoQuantidadeReserva,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.salvarQuantidadeReserva(reservaId, quantidades)
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarProdutos(
        mapaId: Int,
        aoTerminar: (List<ReservaVitrine>?, String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.produtosMapa(mapaId).reservas.orEmpty(), null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarProdutos(
        mapaId: Int,
        reservaId: Int,
        itens: List<ItemProdutoReserva>,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.salvarProdutosReserva(mapaId, reservaId, PedidoProdutosReserva(itens))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarPagamentoFornecedor(
        acertoFornecedorId: Int,
        itens: List<ItemPagamentoFornecedor>,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.salvarPagamentosFornecedor(
                    acertoFornecedorId,
                    PedidoPagamentosFornecedor(itens),
                )
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarQuantidadesFornecedor(
        acertoFornecedorId: Int,
        quantidades: PedidoQuantidadesFornecedor,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.salvarQuantidadesFornecedor(
                    acertoFornecedorId,
                    quantidades,
                )
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarIdioma(
        reservaId: Int,
        idiomaId: Int,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.salvarIdioma(reservaId, PedidoIdioma(idiomaId))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarOcorrencias(
        mapaId: Int,
        aoTerminar: (List<OcorrenciaMapa>?, String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val itens = if (Sessao.ehAdmin) Rede.api.ocorrenciasAdmin(mapaId).ocorrencias
                    else Rede.api.listarOcorrencias(mapaId).ocorrencias
                aoTerminar(itens, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun criarOcorrencia(
        mapaId: Int,
        relato: String,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.criarOcorrencia(mapaId, PedidoOcorrencia(relato))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun editarOcorrencia(
        id: Int,
        relato: String,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.editarOcorrencia(id, PedidoOcorrencia(relato))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun excluirOcorrencia(
        id: Int,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.excluirOcorrencia(id)
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    /*
     * Despesa extra do passeio ("Faltou alguma despesa?"). Rotas só do guia:
     * o admin inspecionando o mapa não vê o botão. A despesa entra no acerto e
     * volta na lista de fornecedores do mapa.
     */
    private fun carregarAtividadesDespesa(aoTerminar: (List<AtividadeDespesa>?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.atividadesDespesa().atividades, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarDespesasSemPreco(
        atividadeId: Int,
        aoTerminar: (List<DespesaSemPreco>?, String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.despesasSemPreco(atividadeId).despesas, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun adicionarDespesaExtra(
        mapaId: Int,
        despesa: PedidoDespesaExtra,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.adicionarDespesaExtra(mapaId, despesa)
                aoTerminar(if (resposta.isSuccessful) null else mensagemDeErro(this@MainActivity, resposta))
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun excluirDespesaExtra(
        id: Int,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.excluirDespesaExtra(id)
                aoTerminar(if (resposta.isSuccessful) null else mensagemDeErro(this@MainActivity, resposta))
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarChecklist(
        tourId: Int,
        data: String,
        mapaId: Int?,
        aoTerminar: (List<TarefaChecklist>?, String?) -> Unit,
    ) {
        // Não há endpoint de check-list por guia para o admin; na inspeção, avisa.
        if (Sessao.ehAdmin) {
            aoTerminar(null, "Check list não disponível na inspeção do administrador.")
            return
        }
        lifecycleScope.launch {
            try {
                aoTerminar(
                    Rede.api.checklist(tourId = tourId, data = data, mapaId = mapaId).tarefas,
                    null,
                )
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun marcarChecklist(
        tarefaId: String,
        mapaId: Int,
        data: String,
        done: Boolean,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.marcarChecklist(
                    tarefaId,
                    PedidoChecklistFeito(mapa_id = mapaId, data = data, done = done),
                )
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarPainel(periodo: String, aoTerminar: (KpisDoPainel?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val kpis = if (Sessao.ehAdmin) {
                    val id = Sessao.guiaInspecionadoId
                        ?: return@launch aoTerminar(
                            null,
                            if (Sessao.guiaInspecionadoParId != null) AVISO_GUIA_SEM_LOGIN
                            else AVISO_SELECIONE_GUIA,
                        )
                    Rede.api.painelAdmin(id, periodo)
                } else {
                    Rede.api.painel(periodo)
                }
                aoTerminar(kpis, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarPasseiosGuia(periodo: String, aoTerminar: (PasseiosDoGuia?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val passeios = if (Sessao.ehAdmin) {
                    val id = Sessao.guiaInspecionadoId
                        ?: return@launch aoTerminar(
                            null,
                            if (Sessao.guiaInspecionadoParId != null) AVISO_GUIA_SEM_LOGIN
                            else AVISO_SELECIONE_GUIA,
                        )
                    Rede.api.passeiosGuiaAdmin(id, periodo)
                } else {
                    Rede.api.passeiosGuia(periodo)
                }
                aoTerminar(passeios, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarAgenda(de: String, ate: String, aoTerminar: (AgendaDoGuia?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val ag = if (Sessao.ehAdmin) {
                    val id = Sessao.guiaInspecionadoId
                        ?: return@launch aoTerminar(
                            null,
                            if (Sessao.guiaInspecionadoParId != null) AVISO_GUIA_SEM_LOGIN
                            else AVISO_SELECIONE_GUIA,
                        )
                    Rede.api.agendaAdmin(id, de, ate)
                } else {
                    Rede.api.agenda(de, ate)
                }
                aoTerminar(ag, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarFicha(aoTerminar: (FichaGuia?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val f = if (Sessao.ehAdmin) {
                    val id = Sessao.guiaInspecionadoId
                        ?: return@launch aoTerminar(
                            null,
                            if (Sessao.guiaInspecionadoParId != null) AVISO_GUIA_SEM_LOGIN
                            else AVISO_SELECIONE_GUIA,
                        )
                    Rede.api.fichaAdmin(id)
                } else {
                    Rede.api.ficha()
                }
                aoTerminar(f, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    /* ---- Financeiro: faturas do guia ---- */

    private fun carregarFaturas(pagina: Int, aoTerminar: (PaginaFaturas?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val dados = if (Sessao.ehAdmin) {
                    val usuId = Sessao.guiaInspecionadoId
                    val parId = Sessao.guiaInspecionadoParId
                    if (usuId == null && parId == null) {
                        return@launch aoTerminar(null, AVISO_SELECIONE_GUIA)
                    }
                    Rede.api.faturasAdmin(usuId, parId, pagina)
                } else {
                    Rede.api.faturas(pagina)
                }
                aoTerminar(dados, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    /**
     * O guia solicita o pagamento de uma linha da fatura. Só o próprio guia
     * envia: o admin inspecionando não tem esse token (a tela já desabilita).
     */
    private fun enviarComprovanteFatura(
        faturaId: String,
        valor: Double,
        formaId: Int,
        arquivo: Uri,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val resposta = withContext(Dispatchers.IO) {
                    val tipo = contentResolver.getType(arquivo) ?: "application/octet-stream"
                    val ext = when {
                        tipo.contains("pdf") -> "pdf"
                        tipo.contains("png") -> "png"
                        else -> "jpg"
                    }
                    val bytes = contentResolver.openInputStream(arquivo)?.use { it.readBytes() }
                        ?: return@withContext null
                    // Mesmo teto do servidor: 5 MB.
                    if (bytes.isEmpty() || bytes.size > 5 * 1024 * 1024) return@withContext null

                    val parte = MultipartBody.Part.createFormData(
                        "arquivo",
                        "comprovante.$ext",
                        bytes.toRequestBody(tipo.toMediaTypeOrNull()),
                    )
                    val texto = "text/plain".toMediaTypeOrNull()
                    Rede.api.enviarComprovanteFatura(
                        faturaId,
                        parte,
                        String.format(Locale.US, "%.2f", valor).toRequestBody(texto),
                        formaId.toString().toRequestBody(texto),
                    )
                }
                when {
                    resposta == null -> aoTerminar("Não foi possível ler o arquivo (máximo de 5 MB).")
                    !resposta.isSuccessful -> aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                    else -> aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    /**
     * Baixa o comprovante para o cache e devolve um Uri do FileProvider, que o
     * visualizador do aparelho consegue abrir. `solicitacao`: o id é de uma
     * solicitação do guia, e não de um pagamento já lançado.
     */
    private fun baixarComprovanteFatura(
        id: Int,
        solicitacao: Boolean,
        nome: String,
        aoTerminar: (Uri?, String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val arquivo = withContext(Dispatchers.IO) {
                    val sol = if (solicitacao) 1 else null
                    val resposta = if (Sessao.ehAdmin) {
                        Rede.api.baixarComprovanteFaturaAdmin(
                            id,
                            Sessao.guiaInspecionadoId,
                            Sessao.guiaInspecionadoParId,
                            sol,
                        )
                    } else {
                        Rede.api.baixarComprovanteFatura(id, sol)
                    }
                    val corpo = resposta.body()
                    if (!resposta.isSuccessful || corpo == null) return@withContext null

                    val pasta = java.io.File(cacheDir, "comprovantes").apply { mkdirs() }
                    // O nome vem da tela; troca o que o sistema de arquivos não aceita.
                    val destino = java.io.File(pasta, nome.replace(Regex("[^A-Za-z0-9._-]"), "_"))
                    corpo.byteStream().use { entrada ->
                        destino.outputStream().use { saida -> entrada.copyTo(saida) }
                    }
                    destino
                }
                if (arquivo == null) {
                    aoTerminar(null, "Comprovante não encontrado.")
                } else {
                    aoTerminar(
                        androidx.core.content.FileProvider.getUriForFile(
                            this@MainActivity,
                            "$packageName.arquivos",
                            arquivo,
                        ),
                        null,
                    )
                }
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarLei(aoTerminar: (ProgressoDaLei?, String?) -> Unit) {
        // Admin: o progresso da Lei é do guia; na inspeção usa o padrão (tudo fechado).
        if (Sessao.ehAdmin) {
            aoTerminar(ProgressoDaLei(), null)
            return
        }
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.leiProgresso(), null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarLei(dados: ProgressoDaLei, aoTerminar: (Boolean) -> Unit) {
        // Admin não grava o progresso do guia.
        if (Sessao.ehAdmin) {
            aoTerminar(true)
            return
        }
        lifecycleScope.launch {
            try {
                Rede.api.salvarLeiProgresso(dados)
                aoTerminar(true)
            } catch (_: Exception) {
                aoTerminar(false)
            }
        }
    }

    private fun carregarBloqueios(from: String?, aoTerminar: (List<BloqueioGuia>?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val blo = if (Sessao.ehAdmin) {
                    val id = Sessao.guiaInspecionadoId
                        ?: return@launch aoTerminar(
                            null,
                            if (Sessao.guiaInspecionadoParId != null) AVISO_GUIA_SEM_LOGIN
                            else AVISO_SELECIONE_GUIA,
                        )
                    Rede.api.bloqueiosAdmin(id, from).bloqueios
                } else {
                    Rede.api.listarBloqueios(from).bloqueios
                }
                aoTerminar(blo, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarDiasSemana(aoTerminar: (DiasSemanaGuia?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.diasSemana(), null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarDiasOcupados(from: String?, aoTerminar: (List<String>?, String?) -> Unit) {
        lifecycleScope.launch {
            try {
                aoTerminar(Rede.api.diasOcupados(from).dias, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun salvarBloqueios(
        datas: List<String>,
        motivo: String?,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                Rede.api.criarBloqueios(
                    PedidoBloqueios(dates = datas, reason = motivo, source = "app-guia"),
                )
                aoTerminar(null)
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun removerBloqueios(datas: List<String>, aoTerminar: (String?) -> Unit) {
        lifecycleScope.launch {
            try {
                val resposta = Rede.api.removerBloqueios(PedidoRemoverBloqueios(dates = datas))
                if (!resposta.isSuccessful) {
                    aoTerminar(mensagemDeErro(this@MainActivity, resposta))
                } else {
                    aoTerminar(null)
                }
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun carregarSolicitacoes(
        from: String?,
        aoTerminar: (List<SolicitacaoTrabalho>?, String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                val sols = if (Sessao.ehAdmin) {
                    val id = Sessao.guiaInspecionadoId
                        ?: return@launch aoTerminar(
                            null,
                            if (Sessao.guiaInspecionadoParId != null) AVISO_GUIA_SEM_LOGIN
                            else AVISO_SELECIONE_GUIA,
                        )
                    Rede.api.solicitacoesAdmin(id, from).solicitacoes
                } else {
                    Rede.api.listarSolicitacoes(from).solicitacoes
                }
                aoTerminar(sols, null)
            } catch (erro: Exception) {
                aoTerminar(null, mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun criarSolicitacoes(
        datas: List<String>,
        motivo: String?,
        aoTerminar: (String?) -> Unit,
    ) {
        lifecycleScope.launch {
            try {
                Rede.api.criarSolicitacoes(
                    PedidoSolicitacoes(dates = datas, reason = motivo, source = "app-guia"),
                )
                aoTerminar(null)
            } catch (erro: Exception) {
                aoTerminar(mensagemDeErro(this@MainActivity, erro))
            }
        }
    }

    private fun pedirPermissoes() {
        pedirLocalizacao.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        )
    }

    /**
     * O "Iniciar embarque" com a trava de um aparelho por vez.
     *
     * Antes de ligar o GPS, pede a sessão ao servidor: se outro aparelho da
     * mesma conta já iniciou, ele responde 409 e aqui só mostramos a frase —
     * o serviço nem sobe. Sem rede (ou com o servidor falhando), inicia assim
     * mesmo: a conferência acontece no primeiro lote de posições que subir,
     * e é o SincronizadorPosicoes quem para este aparelho se houver conflito.
     * O guia em área sem sinal não pode ficar sem rastreio por causa da trava.
     */
    private fun iniciarEmbarqueComTrava(mapaId: Int?) {
        // Admin não rastreia (a inspeção é só leitura): mantém o caminho de
        // sempre, sem passar pela trava.
        if (Sessao.ehAdmin) {
            iniciarRastreio(mapaId)
            return
        }

        lifecycleScope.launch {
            val liberado = try {
                val resposta = Rede.api.iniciarEmbarque(
                    PedidoInicioEmbarque(
                        dispositivo_id = Aparelho.id(this@MainActivity),
                        aparelho = Aparelho.rotulo(),
                        mapa_id = mapaId,
                    ),
                )
                when {
                    resposta.isSuccessful -> true
                    resposta.code() == 409 -> {
                        Toast.makeText(
                            this@MainActivity,
                            mensagemDeErro(this@MainActivity, resposta),
                            Toast.LENGTH_LONG,
                        ).show()
                        false
                    }
                    // Outro erro do servidor: a trava não pode travar o guia.
                    else -> true
                }
            } catch (erro: Exception) {
                // Sem rede: liga agora e confere na sincronização.
                true
            }

            if (liberado) iniciarRastreio(mapaId)
        }
    }

    /**
     * Liga o rastreio com segurança.
     *
     * Se a permissão de localização já existe, sobe o serviço agora. Se não,
     * pede a permissão e só sobe quando o guia conceder (ver pedirLocalizacao).
     * Ligar o serviço ANTES da resposta derrubava o app no Android 14+, porque o
     * serviço em primeiro plano do tipo `location` exige a permissão concedida.
     */
    private fun iniciarRastreio(mapaId: Int?) {
        if (temPermissaoLocalizacao(this)) {
            RastreioService.iniciar(this, mapaId)
        } else {
            aguardandoPermissaoParaRastrear = true
            mapaPendenteRastreio = mapaId
            pedirPermissoes()
        }
    }

    private fun pedirSegundoPlano() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        if (temPermissaoDeFundo(this)) return

        /*
         * A partir do Android 11 o sistema NÃO mostra mais o diálogo aqui: ele
         * manda o usuário para as configurações do app, onde a opção se chama
         * "Permitir o tempo todo". O lançador continua sendo o caminho certo —
         * é ele que abre essa tela.
         */
        pedirEmSegundoPlano.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    }

    /**
     * A tela de economia de bateria do fabricante.
     *
     * Samsung e Xiaomi matam serviço legítimo para poupar energia, e é a causa
     * mais comum de rastro interrompido no meio do dia. Não dá para resolver em
     * código: só levando o guia até a configuração.
     */
    private fun abrirIsencaoDeBateria() {
        val intencao = Intent(
            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
            Uri.parse("package:$packageName"),
        )
        runCatching { startActivity(intencao) }
    }

    companion object {
        /** Localização comum concedida (fina OU aproximada) — o mínimo do FGS. */
        fun temPermissaoLocalizacao(contexto: Context): Boolean =
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    contexto,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED

        fun temPermissaoDeFundo(contexto: Context): Boolean =
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                true
            } else {
                ContextCompat.checkSelfPermission(
                    contexto,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION,
                ) == PackageManager.PERMISSION_GRANTED
            }
    }
}

/**
 * Espaço reservado embaixo de cada tela.
 *
 * O menu inferior agora entra no fluxo do layout (não sobrepõe o conteúdo),
 * então só sobra uma folga pequena para o último item não colar na borda.
 */
internal val ESPACO_DA_BARRA = 12.dp

@Composable
private fun Tela(
    aoEntrar: (String, String, (String?) -> Unit) -> Unit,
    aoSair: (() -> Unit) -> Unit,
    aoCarregarMapas: (String, (List<MapaEmbarque>?, String?) -> Unit) -> Unit,
    aoOrdenarReservas: (Int, List<Int>, (String?) -> Unit) -> Unit,
    aoCarregarTrajeto: (String, List<Int>, (List<Pair<Double, Double>>?, String?) -> Unit) -> Unit,
    aoCheckIn: (Int, Int, Int, Int?, Map<String, Int>?, (String?) -> Unit) -> Unit,
    aoCarregarMotivos: ((RespostaMotivos?, String?) -> Unit) -> Unit,
    aoCarregarFormas: ((List<FormaPagamento>?, String?) -> Unit) -> Unit,
    aoCarregarParcelas: ((List<ParcelaOpcao>?, String?) -> Unit) -> Unit,
    aoCarregarIdiomas: ((List<IdiomaOpcao>?, String?) -> Unit) -> Unit,
    aoSalvarPagamentos: (Int, List<ItemPagamento>, (String?) -> Unit) -> Unit,
    aoSalvarTaxas: (Int, List<Int>, (String?) -> Unit) -> Unit,
    aoSalvarIdioma: (Int, Int, (String?) -> Unit) -> Unit,
    aoCarregarOcorrencias: (Int, (List<OcorrenciaMapa>?, String?) -> Unit) -> Unit,
    aoCriarOcorrencia: (Int, String, (String?) -> Unit) -> Unit,
    aoEditarOcorrencia: (Int, String, (String?) -> Unit) -> Unit,
    aoExcluirOcorrencia: (Int, (String?) -> Unit) -> Unit,
    aoCarregarAtividadesDespesa: ((List<AtividadeDespesa>?, String?) -> Unit) -> Unit,
    aoCarregarDespesasSemPreco: (Int, (List<DespesaSemPreco>?, String?) -> Unit) -> Unit,
    aoAdicionarDespesaExtra: (Int, PedidoDespesaExtra, (String?) -> Unit) -> Unit,
    aoExcluirDespesaExtra: (Int, (String?) -> Unit) -> Unit,
    aoCarregarChecklist: (Int, String, Int?, (List<TarefaChecklist>?, String?) -> Unit) -> Unit,
    aoMarcarChecklist: (String, Int, String, Boolean, (String?) -> Unit) -> Unit,
    aoCarregarPainel: (String, (KpisDoPainel?, String?) -> Unit) -> Unit,
    aoCarregarPasseiosGuia: (String, (PasseiosDoGuia?, String?) -> Unit) -> Unit,
    aoCarregarAgenda: (String, String, (AgendaDoGuia?, String?) -> Unit) -> Unit,
    aoCarregarFicha: ((FichaGuia?, String?) -> Unit) -> Unit,
    aoCarregarFaturas: (Int, (PaginaFaturas?, String?) -> Unit) -> Unit,
    aoEnviarComprovanteFatura: (String, Double, Int, Uri, (String?) -> Unit) -> Unit,
    aoBaixarComprovanteFatura: (Int, Boolean, String, (Uri?, String?) -> Unit) -> Unit,
    aoCarregarLei: ((ProgressoDaLei?, String?) -> Unit) -> Unit,
    aoSalvarLei: (ProgressoDaLei, (Boolean) -> Unit) -> Unit,
    aoCarregarBloqueios: (String?, (List<BloqueioGuia>?, String?) -> Unit) -> Unit,
    aoCarregarDiasSemana: ((DiasSemanaGuia?, String?) -> Unit) -> Unit,
    aoCarregarDiasOcupados: (String?, (List<String>?, String?) -> Unit) -> Unit,
    aoSalvarBloqueios: (List<String>, String?, (String?) -> Unit) -> Unit,
    aoRemoverBloqueios: (List<String>, (String?) -> Unit) -> Unit,
    aoCarregarSolicitacoes: (String?, (List<SolicitacaoTrabalho>?, String?) -> Unit) -> Unit,
    aoCriarSolicitacoes: (List<String>, String?, (String?) -> Unit) -> Unit,
    aoSalvarPagamentoFornecedor: (Int, List<ItemPagamentoFornecedor>, (String?) -> Unit) -> Unit,
    aoSalvarQuantidadesFornecedor: (Int, PedidoQuantidadesFornecedor, (String?) -> Unit) -> Unit,
    aoSalvarQuantidadeReserva: (Int, PedidoQuantidadeReserva, (String?) -> Unit) -> Unit,
    aoCarregarProdutos: (Int, (List<ReservaVitrine>?, String?) -> Unit) -> Unit,
    aoSalvarProdutos: (Int, Int, List<ItemProdutoReserva>, (String?) -> Unit) -> Unit,
    aoCarregarNomeGuia: ((String?) -> Unit) -> Unit,
    aoPedirPermissoes: () -> Unit,
    aoLigar: (mapaId: Int?) -> Unit,
    aoDesligar: () -> Unit,
    aoAbrirBateria: () -> Unit,
) {
    val contexto = LocalContext.current

    var login by remember { mutableStateOf(Sessao.login ?: "") }
    var senha by remember { mutableStateOf("") }
    var autenticado by remember { mutableStateOf(Sessao.autenticado) }
    var entrando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    var aba by remember { mutableStateOf(Aba.PAINEL) }
    // Onde o guia está agora, e por onde já passou. Os dois vão para a tela de
    // embarque: a posição vira a distância até o próximo ponto, o trajeto vira
    // a linha azul no mapa (filtrada por mapa na TelaEmbarque).
    var minhaPosicao by remember { mutableStateOf<android.location.Location?>(null) }
    var trajeto by remember { mutableStateOf<List<Posicao>>(emptyList()) }
    var confirmandoSaida by remember { mutableStateOf(false) }
    var saindo by remember { mutableStateOf(false) }

    // O recado da trava (outro aparelho detém o embarque e este parou de
    // rastrear): quem descobre é a sincronização, quem mostra é esta tela.
    var avisoConflitoEmbarque by remember { mutableStateOf<String?>(null) }

    // Lido do EstadoRastreio, e não guardado só aqui: o rastreio pode ter sido
    // ligado pelo check-in, ou continuar de uma sessão anterior do app.
    var rastreando by remember { mutableStateOf(EstadoRastreio.ativo(contexto)) }
    var pendentes by remember { mutableStateOf(0) }
    var podeEmSegundoPlano by remember { mutableStateOf(MainActivity.temPermissaoDeFundo(contexto)) }

    // 401 da API: limpa o disco e volta ao login (não fica preso no Painel).
    // O interceptor roda fora da main — posta de volta antes de mexer no Compose.
    DisposableEffect(Unit) {
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        Sessao.aoSessaoExpirar = {
            main.post {
                Sessao.limpar(contexto)
                autenticado = false
                rastreando = false
                erro = contexto.getString(R.string.erro_sessao)
                aba = Aba.PAINEL
            }
        }
        onDispose { Sessao.aoSessaoExpirar = null }
    }

    // Enquanto a tela estiver aberta, mostra a fila andando. É o único jeito de
    // o guia saber que o rastreio está de fato gravando.
    LaunchedEffect(rastreando) {
        while (true) {
            val dao = BancoLocal.obter(contexto).posicoes()
            pendentes = dao.quantasPendentes()
            podeEmSegundoPlano = MainActivity.temPermissaoDeFundo(contexto)
            rastreando = EstadoRastreio.ativo(contexto)

            // O conflito descoberto pela sincronização, uma vez só.
            EstadoRastreio.consumirConflito(contexto)?.let { avisoConflitoEmbarque = it }

            /*
             * O trajeto sai da fila local, e não da API: o ponto está aqui
             * assim que o GPS o entrega, enquanto no servidor só aparece
             * depois que o envio consegue subir — e é no trecho sem sinal que
             * o guia mais quer ver por onde andou.
             */
            trajeto = dao.desde(inicioDoDia())

            // Posição do pino/distância: ao vivo mesmo com embarque parado.
            // Só o RastreioService grava no banco — aqui é só leitura.
            minhaPosicao = posicaoParaExibicao(contexto, rastreando)
            delay(if (rastreando) 3_000 else 5_000)
        }
    }

    /*
     * O fundo em degradê é o mesmo do Login.tsx: parte do creme do app e cai
     * para o azul do acento nos 40% finais, no sentido da diagonal.
     */
    val degrade = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(degrade),
    ) {
        if (!autenticado) {
            CartaoDeEntrada(
                login = login,
                senha = senha,
                entrando = entrando,
                erro = erro,
                aoMudarLogin = { login = it; erro = null },
                aoMudarSenha = { senha = it; erro = null },
                aoConfirmar = {
                    entrando = true
                    erro = null
                    aoEntrar(login, senha) { falha ->
                        entrando = false
                        erro = falha
                        autenticado = falha == null
                    }
                },
            )
        } else {
            // Header no topo (como o web celular) + conteúdo + menu inferior.
            // Conta: avatar à direita abre menu com Sair (igual ao web).
            var nomeCabecalho by remember {
                mutableStateOf(Sessao.nomeExibicao ?: "")
            }
            LaunchedEffect(Unit) {
                aoCarregarNomeGuia { nome ->
                    nomeCabecalho = nome?.takeIf { it.isNotBlank() }
                        ?: Sessao.nomeExibicao
                        ?: ""
                }
            }

            val contexto = LocalContext.current
            // Admin: qual guia está sendo inspecionado. Trocar recarrega as telas.
            // A chave muda tanto por login (usu_id) quanto por parceiro sem login.
            var guiaInspKey by remember { mutableStateOf(Sessao.chaveInspecao()) }
            val escopoTela = androidx.compose.runtime.rememberCoroutineScope()
            // Geocheck-in do admin: "Todos" no seletor (todos os guias do dia no mapa).
            var geocheckinTodos by remember { mutableStateOf(false) }
            // Data do Geocheck-in: o seletor de guia do admin, nessa aba, lista só
            // quem tem escala nela (igual ao web). Fica aqui para sobreviver à troca de guia.
            var dataGeocheckin by remember {
                mutableStateOf(java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()))
            }

            Column(modifier = Modifier.fillMaxSize()) {
                CabecalhoTopo(
                    // Todas as telas mostram a marca no header (Titan X Guide);
                    // o nome de cada aba já aparece no menu inferior.
                    titulo = stringResource(R.string.app_name),
                    nomeGuia = nomeCabecalho,
                    aoPedirSaida = { confirmandoSaida = true },
                )
                if (Sessao.ehAdmin) {
                    SeletorGuiaAdmin(
                        aba = aba,
                        usuAtualId = Sessao.guiaInspecionadoId,
                        parAtualId = Sessao.guiaInspecionadoParId,
                        dataDoDia = if (aba == Aba.CHECK_IN) dataGeocheckin else null,
                        todosSelecionado = aba == Aba.CHECK_IN && geocheckinTodos,
                        aoSelecionarTodos = { geocheckinTodos = true },
                        aoSelecionar = { usuId, parId, nome ->
                            geocheckinTodos = false
                            Sessao.guardarGuiaInspecionado(contexto, usuId, parId, nome)
                            guiaInspKey = Sessao.chaveInspecao()
                        },
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    if (Sessao.ehAdmin && guiaInspKey == null) {
                        // Admin recém-entrou: aguarda a auto-seleção do primeiro guia,
                        // sem mostrar mensagem de "selecione um guia".
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else key(guiaInspKey) {
                    // key(guiaInspKey): ao trocar o guia inspecionado, as telas são
                    // recriadas e recarregam os dados do guia novo.
                    when (aba) {
                        Aba.PAINEL -> TelaPainel(
                            aoCarregarPainel = aoCarregarPainel,
                            aoCarregarPasseios = aoCarregarPasseiosGuia,
                            aoCarregarAgenda = aoCarregarAgenda,
                            aoCarregarFicha = aoCarregarFicha,
                            aoCarregarLei = aoCarregarLei,
                            aoSalvarLei = aoSalvarLei,
                            aoCarregarBloqueios = aoCarregarBloqueios,
                            aoCarregarDiasSemana = aoCarregarDiasSemana,
                            aoCarregarDiasOcupados = aoCarregarDiasOcupados,
                            aoSalvarBloqueios = aoSalvarBloqueios,
                            aoRemoverBloqueios = aoRemoverBloqueios,
                            aoCarregarSolicitacoes = aoCarregarSolicitacoes,
                            aoCriarSolicitacoes = aoCriarSolicitacoes,
                            aoAbrirEmbarque = { aba = Aba.EMBARQUE },
                        )

                        Aba.EMBARQUE -> TelaMapaEmbarque(
                            aoCarregar = aoCarregarMapas,
                            aoOrdenarReservas = aoOrdenarReservas,
                            aoTrocarStatus = aoCheckIn,
                            aoCarregarMotivos = aoCarregarMotivos,
                            aoCarregarFormas = aoCarregarFormas,
                            aoCarregarParcelas = aoCarregarParcelas,
                            aoCarregarIdiomas = aoCarregarIdiomas,
                            aoSalvarPagamentos = aoSalvarPagamentos,
                            aoSalvarTaxas = aoSalvarTaxas,
                            aoSalvarIdioma = aoSalvarIdioma,
                            aoCarregarOcorrencias = aoCarregarOcorrencias,
                            aoCriarOcorrencia = aoCriarOcorrencia,
                            aoEditarOcorrencia = aoEditarOcorrencia,
                            aoExcluirOcorrencia = aoExcluirOcorrencia,
                            aoCarregarAtividadesDespesa = aoCarregarAtividadesDespesa,
                            aoCarregarDespesasSemPreco = aoCarregarDespesasSemPreco,
                            aoAdicionarDespesaExtra = aoAdicionarDespesaExtra,
                            aoExcluirDespesaExtra = aoExcluirDespesaExtra,
                            aoSalvarPagamentoFornecedor = aoSalvarPagamentoFornecedor,
                            aoSalvarQuantidadesFornecedor = aoSalvarQuantidadesFornecedor,
                            aoSalvarQuantidadeReserva = aoSalvarQuantidadeReserva,
                            aoCarregarNomeGuia = aoCarregarNomeGuia,
                            aoCarregarProdutos = aoCarregarProdutos,
                            aoSalvarProdutos = aoSalvarProdutos,
                            embarqueAtivo = rastreando,
                            aoAlternarEmbarque = { mapaId ->
                                if (rastreando) {
                                    aoDesligar()
                                    rastreando = false
                                } else {
                                    aoLigar(mapaId)
                                }
                            },
                            aoCarregarStatusEmbarque = { aoTerminar ->
                                escopoTela.launch {
                                    aoTerminar(
                                        runCatching {
                                            Rede.api.statusEmbarque(Aparelho.id(contexto))
                                        }.getOrNull(),
                                    )
                                }
                            },
                        )

                        Aba.CHECK_LIST -> TelaCheckList(
                            aoCarregarMapas = aoCarregarMapas,
                            aoCarregarChecklist = aoCarregarChecklist,
                            aoMarcarChecklist = aoMarcarChecklist,
                        )

                        Aba.CHECK_IN -> key(geocheckinTodos) { TelaEmbarque(
                            // "Todos": os mapas de todos os guias do dia (escala/mapa-embarque-dia).
                            aoCarregar = if (Sessao.ehAdmin && geocheckinTodos) { data, aoTerminar ->
                                escopoTela.launch {
                                    runCatching { Rede.api.mapasDoDiaAdmin(data).mapas }
                                        .onSuccess { aoTerminar(it, null) }
                                        .onFailure { aoTerminar(null, it.message ?: "Erro ao carregar os mapas do dia") }
                                }
                                Unit
                            } else aoCarregarMapas,
                            aoTrocarStatus = aoCheckIn,
                            aoCarregarMotivos = aoCarregarMotivos,
                            aoCarregarFormas = aoCarregarFormas,
                            aoCarregarParcelas = aoCarregarParcelas,
                            aoCarregarIdiomas = aoCarregarIdiomas,
                            aoSalvarPagamentos = aoSalvarPagamentos,
                            aoSalvarIdioma = aoSalvarIdioma,
                            minhaPosicao = minhaPosicao,
                            trajetoLocal = trajeto,
                            aoPedirLocalizacao = aoPedirPermissoes,
                            embarqueAtivo = rastreando,
                            aoAlternarEmbarque = { mapaId ->
                                if (rastreando) {
                                    aoDesligar()
                                    rastreando = false
                                } else {
                                    // aoLigar pede a trava ao servidor e cuida
                                    // da permissão: só sobe o serviço quando
                                    // estiver liberado. O `rastreando` se
                                    // atualiza sozinho pelo EstadoRastreio no
                                    // polling da tela — presumir `true` aqui
                                    // mostraria "Encerrar" mesmo bloqueado.
                                    aoLigar(mapaId)
                                }
                            },
                            aoCarregarTrajeto = aoCarregarTrajeto,
                            // A trava de um aparelho por vez, para o botão do
                            // Geocheck-in espelhar a sessão do servidor.
                            aoCarregarStatusEmbarque = { aoTerminar ->
                                escopoTela.launch {
                                    aoTerminar(
                                        runCatching {
                                            Rede.api.statusEmbarque(Aparelho.id(contexto))
                                        }.getOrNull(),
                                    )
                                }
                            },
                            dataInicial = dataGeocheckin,
                            aoTrocarData = { dataGeocheckin = it },
                            // Admin: o mapa mostra o GUIA inspecionado (posição + nome), como no web.
                            todosGuias = Sessao.ehAdmin && geocheckinTodos,
                            // Arrastar na lista salva na mesma rota do Mapa de embarque (só o guia).
                            aoOrdenarReservas = if (Sessao.ehAdmin) null else aoOrdenarReservas,
                            aoCarregarTodosAdmin = if (Sessao.ehAdmin) { data, aoTerminar ->
                                escopoTela.launch {
                                    aoTerminar(runCatching { Rede.api.posicoesTodosAdmin(data) }.getOrNull())
                                }
                            } else null,
                            usuIdTempoReal = if (Sessao.ehAdmin) {
                                if (geocheckinTodos) null else Sessao.guiaInspecionadoId
                            } else {
                                Sessao.usuId
                            },
                            aoCarregarGuiaAdmin = if (Sessao.ehAdmin && !geocheckinTodos) { data, aoTerminar ->
                                val usuId = Sessao.guiaInspecionadoId
                                if (usuId == null) {
                                    aoTerminar(null)
                                } else {
                                    escopoTela.launch {
                                        aoTerminar(runCatching { Rede.api.posicoesAdmin(usuId, data) }.getOrNull())
                                    }
                                }
                            } else null,
                        ) }

                        Aba.RADAR -> TelaRadar()

                        Aba.FINANCEIRO -> TelaFinanceiro(
                            // Admin inspecionando vê as faturas, mas só o guia registra pagamento.
                            somenteLeitura = Sessao.ehAdmin,
                            aoCarregar = aoCarregarFaturas,
                            aoEnviarComprovante = aoEnviarComprovanteFatura,
                            aoBaixarComprovante = aoBaixarComprovanteFatura,
                        )

                        else -> { /* abas desabilitadas / Conta no menu do avatar */ }
                    }
                    }
                }

                NavInferior(
                    atual = aba,
                    aoTrocar = { aba = it },
                )
            }
        }
    }

    if (confirmandoSaida) {
        AlertDialog(
            onDismissRequest = { confirmandoSaida = false },
            title = { Text(stringResource(R.string.sair_titulo)) },
            text = { Text(stringResource(R.string.sair_texto)) },
            shape = FormaCartao,
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmandoSaida = false
                        saindo = true
                        aoSair {
                            saindo = false
                            // Volta ao estado de quem nunca entrou: o próximo
                            // guia a abrir o aparelho não pode herdar nada.
                            autenticado = false
                            rastreando = false
                            login = ""
                            senha = ""
                            erro = null
                            aba = Aba.PAINEL
                        }
                    },
                ) {
                    Text(
                        text = stringResource(R.string.sair),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmandoSaida = false }) {
                    Text(stringResource(R.string.cancelar))
                }
            },
        )
    }

    // A trava parou o rastreio deste aparelho (outro detém o embarque):
    // um aviso só, com o porquê — sem isto o guia só veria o botão voltar
    // para "Iniciar embarque" sem explicação.
    if (avisoConflitoEmbarque != null) {
        AlertDialog(
            onDismissRequest = { avisoConflitoEmbarque = null },
            title = { Text(stringResource(R.string.embarque_conflito_titulo)) },
            text = { Text(avisoConflitoEmbarque!!) },
            shape = FormaCartao,
            confirmButton = {
                TextButton(onClick = { avisoConflitoEmbarque = null }) {
                    Text(stringResource(R.string.entendi))
                }
            },
        )
    }
}

/**
 * Abas iguais ao BottomNav do web (Painel…Radar).
 * Conta fica no avatar do header (menu com Sair), não neste menu.
 *
 * Embarque = Mapa de embarque do web; Check-in = Geocheck-in.
 * Radar = tempo, vento/mar e trânsito, igual ao Radar do web.
 */
/** Status do guia nas abas do seletor (espelha parceiros_status_tipos). */
private enum class StatusGuia(val rotulo: String) {
    ATIVO("Ativos"), INATIVO("Inativos"), BLOQUEADO("Bloqueados")
}

/** Um guia na lista do seletor de inspeção. */
private data class GuiaInspecao(
    val parId: Int,
    val usuId: Int?,
    val nome: String,
    val status: StatusGuia,
)

// parceiros.par_idstatus — ver GuiaSelectController / CandidatoController.
private const val INSP_PAR_STATUS_ATIVO = 3
private const val INSP_PAR_STATUS_SUSPENSO = 5
private const val INSP_PAR_STATUS_BLOQUEADO = 6

/** Sem acento e em minúsculo, para a busca casar "José" com "jose". */
private fun semAcento(texto: String): String =
    java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()

/**
 * Lista do seletor = guias/select-options (parceiros guia ATIVOS, com e sem
 * login) + candidatos (preenche inativos/bloqueados e reforça o usu_id). Mesma
 * regra do useGuiasDoPainel.ts do web — por isso o app agora mostra os mesmos
 * guias, inclusive os sem login (que só o mapa de embarque inspeciona).
 */
private fun mesclarGuias(
    selectOptions: List<GuiaSelectItem>,
    candidatos: List<CandidatoItem>,
): List<GuiaInspecao> {
    val porPar = LinkedHashMap<Int, GuiaInspecao>()

    for (g in selectOptions) {
        val nome = g.nome?.trim().orEmpty()
        if (nome.isEmpty()) continue
        porPar[g.id] = GuiaInspecao(parId = g.id, usuId = g.usu_id, nome = nome, status = StatusGuia.ATIVO)
    }

    for (c in candidatos) {
        val s = c.status?.uppercase().orEmpty()
        if (s == "CANCELADO" || s == "REPROVADO") continue
        val parId = c.par_id ?: continue
        val nome = c.nome?.trim().orEmpty()
        if (nome.isEmpty()) continue
        val status = when (c.par_idstatus) {
            INSP_PAR_STATUS_ATIVO -> StatusGuia.ATIVO
            INSP_PAR_STATUS_SUSPENSO, INSP_PAR_STATUS_BLOQUEADO -> StatusGuia.BLOQUEADO
            else -> StatusGuia.INATIVO
        }
        val existente = porPar[parId]
        if (existente != null) {
            // Já veio do select-options; só completa o usu_id se faltava.
            if (existente.usuId == null && c.usu_id != null) {
                porPar[parId] = existente.copy(usuId = c.usu_id)
            }
            continue
        }
        porPar[parId] = GuiaInspecao(parId = parId, usuId = c.usu_id, nome = nome, status = status)
    }

    val ordem = mapOf(StatusGuia.ATIVO to 0, StatusGuia.INATIVO to 1, StatusGuia.BLOQUEADO to 2)
    return porPar.values.sortedWith(compareBy({ ordem[it.status] }, { semAcento(it.nome) }))
}

/**
 * Guias com escala no dia — titulares e apoios, sem cancelados. Mesma regra do
 * useGuiasEscaladosDoDia do web: cruza a escala com a lista completa (para ter
 * o usu_id) e, se o parceiro não estiver nela, entra pelo nome da escala.
 */
private fun guiasEscalados(
    escalas: List<br.com.rio40graus.guiascale.rede.EscalaDoDia>,
    todos: List<GuiaInspecao>,
): List<GuiaInspecao> {
    val porPar = todos.associateBy { it.parId }
    val doDia = LinkedHashMap<Int, GuiaInspecao>()
    for (e in escalas) {
        if (e.status.equals("cancelado", ignoreCase = true)) continue
        listOf(e.par_id to e.guide_name, (e.support_par_id ?: 0) to e.support_guide_name)
            .forEach { (parId, nomeEscala) ->
                if (parId <= 0 || doDia.containsKey(parId)) return@forEach
                val conhecido = porPar[parId]
                val nome = conhecido?.nome ?: nomeEscala?.trim().orEmpty()
                if (nome.isEmpty()) return@forEach
                doDia[parId] = GuiaInspecao(
                    parId = parId,
                    usuId = conhecido?.usuId,
                    nome = nome,
                    status = StatusGuia.ATIVO,
                )
            }
    }
    return doDia.values.sortedBy { semAcento(it.nome) }
}

/**
 * Tarja de função do administrador — espelho do TarjaDeFuncao.tsx + do
 * SeletorGuiaAdmin.tsx do web.
 *
 * Mostra "Função atual: Administrador" com um texto que muda por tela e, ao
 * lado, "Guia inspecionado:" com o seletor. O botão abre um diálogo com busca
 * por nome e abas Ativos/Inativos/Bloqueados, idêntico ao web.
 */
@Composable
private fun SeletorGuiaAdmin(
    aba: Aba,
    usuAtualId: Int?,
    parAtualId: Int?,
    /**
     * Geocheck-in: a data da tela. Com ela, a lista mostra só os guias com escala
     * nesse dia (titular ou apoio, sem cancelados) — a regra do web
     * (useGuiasEscaladosDoDia). null = lista completa, como nas outras abas.
     */
    dataDoDia: String? = null,
    /** Geocheck-in: "Todos" está escolhido (todos os guias do dia no mapa). */
    todosSelecionado: Boolean = false,
    /** Geocheck-in: escolheu "Todos". null = a opção não aparece. */
    aoSelecionarTodos: (() -> Unit)? = null,
    aoSelecionar: (usuId: Int?, parId: Int?, nome: String?) -> Unit,
) {
    var todosOsGuias by remember { mutableStateOf<List<GuiaInspecao>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var dialogAberto by remember { mutableStateOf(false) }

    // Escalados do dia (só quando há data). null = ainda carregando.
    var escaladosDoDia by remember(dataDoDia) { mutableStateOf<List<GuiaInspecao>?>(null) }
    LaunchedEffect(dataDoDia, carregando) {
        val data = dataDoDia ?: return@LaunchedEffect
        if (carregando) return@LaunchedEffect
        val escalas = runCatching { Rede.api.escalaDoDia(data).escalas }
            .onFailure { android.util.Log.e("SeletorGuia", "escala falhou", it) }
            .getOrNull()
            ?: return@LaunchedEffect
        escaladosDoDia = guiasEscalados(escalas, todosOsGuias)
    }

    val guias = if (dataDoDia != null) escaladosDoDia.orEmpty() else todosOsGuias

    // Geocheck-in: se o guia escolhido não trabalha no dia, assume o primeiro
    // escalado — igual ao web, para a tela não abrir vazia sem dizer por quê.
    LaunchedEffect(escaladosDoDia) {
        val doDia = escaladosDoDia ?: return@LaunchedEffect
        if (dataDoDia == null || doDia.isEmpty() || todosSelecionado) return@LaunchedEffect
        val estaNoDia = doDia.any {
            (usuAtualId != null && it.usuId == usuAtualId) ||
                (usuAtualId == null && parAtualId != null && it.parId == parAtualId)
        }
        if (!estaNoDia) doDia.first().let { aoSelecionar(it.usuId, it.parId, it.nome) }
    }

    LaunchedEffect(Unit) {
        val selectOptions = runCatching { Rede.api.guiasSelect().guias }.getOrDefault(emptyList())
        val candidatos = runCatching { Rede.api.candidatos().candidatos }.getOrDefault(emptyList())
        todosOsGuias = mesclarGuias(selectOptions, candidatos)
        carregando = false
        // Já entra com o primeiro ativo selecionado, se nada foi escolhido —
        // assim o admin cai direto no painel de alguém, sem tela vazia.
        if (usuAtualId == null && parAtualId == null && dataDoDia == null) {
            (todosOsGuias.firstOrNull { it.status == StatusGuia.ATIVO } ?: todosOsGuias.firstOrNull())
                ?.let { aoSelecionar(it.usuId, it.parId, it.nome) }
        }
    }

    val atual = (guias + todosOsGuias).firstOrNull {
        (usuAtualId != null && it.usuId == usuAtualId) ||
            (usuAtualId == null && parAtualId != null && it.parId == parAtualId)
    }

    // Texto por tela, igual ao POR_ROTA/PADRAO do web.
    val texto = when (aba) {
        Aba.EMBARQUE -> "Você inspeciona o mapa de qualquer guia. Esta tela é somente leitura."
        Aba.CHECK_LIST -> "O check list do dia é marcado pelo guia, no embarque."
        else -> "Você visualiza o painel de qualquer guia e inspeciona os dados dele."
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Função atual: Administrador",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                texto,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Guia inspecionado:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { dialogAberto = true },
                        shape = FormaBotaoPequeno,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (todosSelecionado) "Todos"
                            else atual?.nome ?: if (carregando) "Carregando…" else "Selecione um guia",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(Icons.Filled.UnfoldMore, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    if (dialogAberto) {
        DialogSeletorGuia(
            guias = guias,
            // Geocheck-in: "Todos" no topo da lista, como no web.
            opcaoTodos = if (dataDoDia != null && aoSelecionarTodos != null) {
                {
                    aoSelecionarTodos()
                    dialogAberto = false
                }
            } else {
                null
            },
            todosSelecionado = todosSelecionado,
            textoVazio = if (dataDoDia != null) {
                if (escaladosDoDia == null) "Carregando…" else "Nenhum guia escalado neste dia"
            } else {
                "Nenhum guia encontrado"
            },
            usuAtualId = usuAtualId,
            parAtualId = parAtualId,
            aoFechar = { dialogAberto = false },
            aoEscolher = { g ->
                aoSelecionar(g.usuId, g.parId, g.nome)
                dialogAberto = false
            },
        )
    }
}

/** Diálogo de escolha do guia: busca por nome + abas por status, igual ao web. */
@Composable
private fun DialogSeletorGuia(
    guias: List<GuiaInspecao>,
    /** Item "Todos" no topo (Geocheck-in). null = não aparece. */
    opcaoTodos: (() -> Unit)? = null,
    todosSelecionado: Boolean = false,
    textoVazio: String = "Nenhum guia encontrado",
    usuAtualId: Int?,
    parAtualId: Int?,
    aoFechar: () -> Unit,
    aoEscolher: (GuiaInspecao) -> Unit,
) {
    var busca by remember { mutableStateOf("") }
    var abaStatus by remember { mutableStateOf(StatusGuia.ATIVO) }

    val contagem = remember(guias) {
        StatusGuia.values().associateWith { st -> guias.count { it.status == st } }
    }
    val filtrados = remember(guias, busca, abaStatus) {
        val q = semAcento(busca.trim())
        guias.asSequence()
            .filter { it.status == abaStatus }
            .filter { q.isEmpty() || semAcento(it.nome).contains(q) }
            .toList()
    }

    Dialog(onDismissRequest = aoFechar) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Guia inspecionado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = busca,
                    onValueChange = { busca = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    placeholder = { Text("Pesquisar por parte do nome…") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatusGuia.values().forEach { st ->
                        // Igual ao web: só a aba selecionada vira pílula preenchida;
                        // as outras são texto simples. Separador "·".
                        val selecionada = abaStatus == st
                        Text(
                            "${st.rotulo} · ${contagem[st] ?: 0}",
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = if (selecionada) FontWeight.Medium else FontWeight.Normal,
                            color = if (selecionada) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selecionada) MaterialTheme.colorScheme.primary
                                    else Color.Transparent,
                                )
                                .clickable { abaStatus = st }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider()
                opcaoTodos?.let { escolherTodos ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { escolherTodos() }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = null,
                            tint = if (todosSelecionado) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Todos",
                            fontWeight = if (todosSelecionado) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (filtrados.isEmpty()) {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            textoVazio,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                        items(filtrados, key = { it.parId }) { g ->
                            val selecionado = !todosSelecionado && (
                                (usuAtualId != null && g.usuId == usuAtualId) ||
                                    (usuAtualId == null && parAtualId != null && g.parId == parAtualId)
                                )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { aoEscolher(g) }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (selecionado) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    g.nome,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (selecionado) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (g.status == StatusGuia.ATIVO) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                when (g.status) {
                                    StatusGuia.INATIVO ->
                                        EtiquetaStatus("Inativo", MaterialTheme.colorScheme.onSurfaceVariant)
                                    StatusGuia.BLOQUEADO ->
                                        EtiquetaStatus("Bloqueado", MaterialTheme.colorScheme.error)
                                    StatusGuia.ATIVO -> Unit
                                }
                            }
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = aoFechar) { Text("Fechar") }
                }
            }
        }
    }
}

/** Etiqueta pequena de status (Inativo/Bloqueado) ao lado do nome. */
@Composable
private fun EtiquetaStatus(texto: String, cor: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, cor.copy(alpha = 0.5f)),
        modifier = Modifier.padding(start = 6.dp),
    ) {
        Text(
            texto,
            color = cor,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

private enum class Aba(
    val rotulo: Int,
    val icone: ImageVector,
    val habilitada: Boolean,
    val noMenuInferior: Boolean = true,
) {
    PAINEL(R.string.aba_painel, Icons.Filled.Speed, true),
    EMBARQUE(R.string.aba_embarque, Icons.Filled.PersonPin, true),
    CHECK_LIST(R.string.aba_check_list, Icons.Filled.Assignment, true),
    CHECK_IN(R.string.aba_check_in_nav, Icons.Filled.MyLocation, true),
    RADAR(R.string.aba_radar, Icons.Filled.WbSunny, true),
    FINANCEIRO(R.string.aba_financeiro, Icons.Filled.Paid, true),
    CONTA(R.string.aba_conta, Icons.Filled.Person, true, noMenuInferior = false),
}

/**
 * Menu inferior igual ao web no celular:
 * fundo azul médio, item ativo azul mais escuro em pílula compacta.
 */
@Composable
private fun NavInferior(
    atual: Aba,
    aoTrocar: (Aba) -> Unit,
    modifier: Modifier = Modifier,
) {
    val contexto = LocalContext.current
    // Tom médio como o glass-dark do web sobre fundo claro.
    val fundoMenu = Color(0xFF355EA3)
    // Ativo mais escuro (--sidebar-accent).
    val fundoAtivo = Color(0xFF163E79)
    val corAtiva = Color.White
    val corInativa = Color.White.copy(alpha = 0.70f)
    val corDesabilitada = Color.White.copy(alpha = 0.40f)

    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
            .padding(top = 4.dp, bottom = 12.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = fundoMenu,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            Aba.entries.filter { it.noMenuInferior }.forEach { item ->
                val ativo = item == atual && item.habilitada
                val cor = when {
                    !item.habilitada -> corDesabilitada
                    ativo -> corAtiva
                    else -> corInativa
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .wrapContentWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (ativo) fundoAtivo else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                if (item.habilitada) {
                                    aoTrocar(item)
                                } else {
                                    Toast.makeText(
                                        contexto,
                                        contexto.getString(R.string.aba_em_breve),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            }
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icone,
                            contentDescription = null,
                            tint = cor,
                            modifier = Modifier.size(if (ativo) 22.dp else 20.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(item.rotulo),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = cor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Visible,
                            fontSize = 9.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Cabeçalho igual ao Header do web no celular.
 * Sem hamburger. Avatar à direita abre o menu (nome, em breve, Sair).
 */
@Composable
private fun CabecalhoTopo(
    titulo: String,
    nomeGuia: String,
    aoPedirSaida: () -> Unit,
) {
    val dataHoje = remember {
        SimpleDateFormat("EEEE, d 'de' MMMM", Locale("pt", "BR")).format(Date())
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("pt", "BR")) else it.toString() }
    }
    val nome = nomeGuia.ifBlank { Sessao.nomeExibicao ?: stringResource(R.string.conta_sem_nome) }
    val iniciais = remember(nome) { iniciaisDoNome(nome.ifBlank { Sessao.login }) }
    var menuAberto by remember { mutableStateOf(false) }

    // "Subir foto": troca a foto do guia (reflete no cabeçalho/perfil do web e no
    // avatar do mapa). Abre a galeria; o envio roda fora da thread da UI.
    val contexto = LocalContext.current
    val escopo = rememberCoroutineScope()
    var enviandoFoto by remember { mutableStateOf(false) }
    // A foto do avatar: começa com a do Sessao e re-sincroniza quando o /guia/me
    // termina (o nome muda) ou quando o guia troca a foto aqui.
    var fotoUrl by remember { mutableStateOf(Sessao.foto) }
    LaunchedEffect(nomeGuia) { Sessao.foto?.let { fotoUrl = it } }
    val seletorFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        enviandoFoto = true
        escopo.launch {
            val nova = enviarFotoDoGuia(contexto, uri)
            enviandoFoto = false
            if (nova != null) {
                Sessao.guardarFoto(contexto, nova)
                fotoUrl = nova
            }
            Toast.makeText(
                contexto,
                if (nova != null) "Foto atualizada!" else "Não foi possível enviar a foto.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    Surface(
        color = Color.White,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = dataHoje,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { menuAberto = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        val foto = fotoUrl
                        if (!foto.isNullOrBlank()) {
                            AsyncImage(
                                model = foto,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Text(
                                text = iniciais,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = menuAberto,
                        onDismissRequest = { menuAberto = false },
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .widthIn(min = 200.dp),
                        ) {
                            Text(
                                text = nome,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Sessao.login?.takeIf { it.isNotBlank() }?.let { email ->
                                Text(
                                    text = email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        HorizontalDivider()
                        // Só o guia troca a própria foto (rota guia/foto, token do guia) —
                        // igual ao web (isGuia). O admin levava 401.
                        if (!Sessao.ehAdmin) DropdownMenuItem(
                            text = {
                                Text(if (enviandoFoto) "Enviando foto..." else "Subir foto")
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.PhotoCamera, contentDescription = null)
                            },
                            enabled = !enviandoFoto,
                            onClick = {
                                menuAberto = false
                                seletorFoto.launch("image/*")
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(R.string.conta_sair_sistema),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.ExitToApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = {
                                menuAberto = false
                                aoPedirSaida()
                            },
                        )
                    }
                }
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
            )
        }
    }
}

/**
 * Envia a foto escolhida na galeria para a guias-api (guia/foto). Lê os bytes
 * do Uri, monta o multipart e sobe fora da thread da UI. A mesma foto passa a
 * valer no cabeçalho/perfil do web e no avatar do mapa.
 */
private suspend fun enviarFotoDoGuia(contexto: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        try {
            val tipo = contexto.contentResolver.getType(uri) ?: "image/jpeg"
            val ext = when {
                tipo.contains("png") -> "png"
                tipo.contains("webp") -> "webp"
                else -> "jpg"
            }
            val bytes = contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext null
            // Mesmo teto do servidor: 5 MB.
            if (bytes.isEmpty() || bytes.size > 5 * 1024 * 1024) return@withContext null

            val corpo = bytes.toRequestBody(tipo.toMediaTypeOrNull())
            val parte = MultipartBody.Part.createFormData("foto", "foto.$ext", corpo)
            val resp = Rede.api.enviarFoto(parte)
            if (resp.isSuccessful) resp.body()?.foto else null
        } catch (erro: Exception) {
            null
        }
    }

private fun iniciaisDoNome(nome: String?): String {
    if (nome.isNullOrBlank()) return "?"
    val partes = nome.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        partes.size >= 2 ->
            "${partes.first().first()}${partes.last().first()}".uppercase(Locale.getDefault())
        else -> partes.first().take(2).uppercase(Locale.getDefault())
    }
}

/**
 * A marca: logo Rio 40° turismo, embutido no app.
 *
 * Fica no APK (drawable-nodpi) para a tela de entrada desenhar offline,
 * sem depender de rede. O fundo branco do cartão + ContentScale.Fit
 * enquadram a arte no quadrado arredondado.
 */
@Composable
internal fun Marca(tamanho: Dp = 64.dp) {
    Box(
        modifier = Modifier
            .size(tamanho)
            .clip(FormaCartao)
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.logo_titanx),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(tamanho * 0.1f),
        )
    }
}

/**
 * Rótulo acima do campo, como no web.
 *
 * O Material prefere o rótulo flutuando dentro da borda; o app web usa <Label>
 * por fora, em 14px medium. Manter o de fora é o que faz as duas telas se
 * lerem do mesmo jeito.
 */
@Composable
private fun Campo(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    senha: Boolean = false,
    temErro: Boolean = false,
    acaoFinal: (() -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = rotulo, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = valor,
            onValueChange = aoMudar,
            singleLine = true,
            isError = temErro,
            shape = FormaCampo,
            /*
             * Declarar o tipo de teclado não é enfeite: sem isto o Android
             * trata os dois campos como texto comum, com autocorreção ligada, e
             * o IME pode trocar o que foi digitado antes de o app enxergar —
             * numa senha isso vira um "login ou senha incorretos" que o guia
             * não tem como entender, porque na tela estava certo.
             *
             * O tipo Email ainda dá ao teclado a tecla "@" na primeira camada,
             * que é o que os guias digitam.
             */
            keyboardOptions = KeyboardOptions(
                keyboardType = if (senha) KeyboardType.Password else KeyboardType.Email,
                autoCorrect = false,
                capitalization = KeyboardCapitalization.None,
                imeAction = if (acaoFinal != null) ImeAction.Done else ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(onDone = { acaoFinal?.invoke() }),
            visualTransformation = if (senha) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CartaoDeEntrada(
    login: String,
    senha: String,
    entrando: Boolean,
    erro: String?,
    aoMudarLogin: (String) -> Unit,
    aoMudarSenha: (String) -> Unit,
    aoConfirmar: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Cartao(modifier = Modifier.widthIn(max = 448.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Marca()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.entrar_titulo),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }

                Campo(
                    rotulo = stringResource(R.string.campo_login),
                    valor = login,
                    aoMudar = aoMudarLogin,
                    temErro = erro != null,
                )

                Campo(
                    rotulo = stringResource(R.string.campo_senha),
                    valor = senha,
                    aoMudar = aoMudarSenha,
                    senha = true,
                    temErro = erro != null,
                    // Enter no teclado entra, sem obrigar a fechar o teclado
                    // para alcançar o botão.
                    acaoFinal = {
                        if (!entrando && login.isNotBlank() && senha.isNotBlank()) aoConfirmar()
                    },
                )

                erro?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                BotaoPrincipal(
                    texto = stringResource(if (entrando) R.string.entrando else R.string.entrar),
                    carregando = entrando,
                    habilitado = !entrando && login.isNotBlank() && senha.isNotBlank(),
                    aoClicar = aoConfirmar,
                )
            }
        }
    }
}

@Composable
private fun Painel(
    rastreando: Boolean,
    pendentes: Int,
    podeEmSegundoPlano: Boolean,
    aoPedirPermissoes: () -> Unit,
    aoAbrirBateria: () -> Unit,
    aoAlternarRastreio: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .padding(bottom = ESPACO_DA_BARRA),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Cabeçalho com a marca à esquerda, como o header do app web.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Marca(tamanho = 40.dp)
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        Cartao {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // O ponto colorido é o mesmo sinal de estado do app web:
                    // verde de `--success` quando grava, cinza quando não.
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (rastreando) CoresExtras.Sucesso
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                    )
                    Text(
                        text = stringResource(
                            if (rastreando) R.string.rastreio_ativo else R.string.rastreio_parado
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = stringResource(R.string.fila_pendente, pendentes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (!podeEmSegundoPlano) {
            Cartao {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(R.string.aviso_segundo_plano),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    BotaoSecundario(
                        texto = stringResource(R.string.liberar_permissao),
                        aoClicar = aoPedirPermissoes,
                    )
                }
            }
        }

        BotaoPrincipal(
            texto = stringResource(
                if (rastreando) R.string.parar_rastreio else R.string.iniciar_rastreio
            ),
            aoClicar = aoAlternarRastreio,
        )

        BotaoSecundario(
            texto = stringResource(R.string.liberar_bateria),
            aoClicar = aoAbrirBateria,
        )
    }
}

/**
 * O cartão do web: branco, canto de 16, borda fina e sombra discreta.
 *
 * A borda existe porque o `--shadow-card` do web é fraco de propósito; sem a
 * linha, o cartão branco sobre o fundo creme quase não se separa do fundo.
 */
@Composable
internal fun Cartao(
    modifier: Modifier = Modifier,
    conteudo: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = FormaCartao,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
        ),
    ) {
        conteudo()
    }
}

@Composable
internal fun BotaoPrincipal(
    texto: String,
    aoClicar: () -> Unit,
    carregando: Boolean = false,
    habilitado: Boolean = true,
) {
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        shape = FormaBotao,
        // O web não acinzenta o botão inativo: mantém o azul com 50% de
        // opacidade (`disabled:opacity-50`). O Material troca por cinza, o que
        // muda o peso da tela inteira — por isso as cores desligadas também
        // vêm declaradas aqui.
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        if (carregando) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
internal fun BotaoSecundario(
    texto: String,
    aoClicar: () -> Unit,
    habilitado: Boolean = true,
) {
    OutlinedButton(
        onClick = aoClicar,
        enabled = habilitado,
        shape = FormaBotao,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Meia-noite de hoje, em epoch — o recorte do trajeto do dia. */
private fun inicioDoDia(): Long = java.util.Calendar.getInstance().apply {
    set(java.util.Calendar.HOUR_OF_DAY, 0)
    set(java.util.Calendar.MINUTE, 0)
    set(java.util.Calendar.SECOND, 0)
    set(java.util.Calendar.MILLISECOND, 0)
}.timeInMillis

/**
 * Posição do guia só para a tela (pino e distância até o próximo ponto).
 *
 * Com o embarque ligado o RastreioService já alimenta o Fused — `lastLocation`
 * basta e não gasta GPS de novo. Com o embarque parado, força
 * `getCurrentLocation` para acompanhar a simulação do emulador / o GPS real
 * sem gravar nada no banco.
 */
private suspend fun posicaoParaExibicao(
    contexto: Context,
    rastreando: Boolean,
): android.location.Location? {
    if (!temPermissaoDeLocalizacao(contexto)) return null
    return if (rastreando) {
        ultimaPosicao(contexto) ?: posicaoAtual(contexto)
    } else {
        posicaoAtual(contexto) ?: ultimaPosicao(contexto)
    }
}

private fun temPermissaoDeLocalizacao(contexto: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        contexto,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(
        contexto,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
}

/** Cache do Fused — barato; pode ficar velho se ninguém pediu update. */
private suspend fun ultimaPosicao(contexto: Context): android.location.Location? =
    try {
        suspendCancellableCoroutine { continuacao ->
            com.google.android.gms.location.LocationServices
                .getFusedLocationProviderClient(contexto)
                .lastLocation
                .addOnSuccessListener { continuacao.resume(it) }
                .addOnFailureListener { continuacao.resume(null) }
        }
    } catch (_: SecurityException) {
        null
    }

/** Pedido ativo: atualiza mesmo com o rastreio desligado. */
private suspend fun posicaoAtual(contexto: Context): android.location.Location? =
    try {
        suspendCancellableCoroutine { continuacao ->
            val cancelamento = com.google.android.gms.tasks.CancellationTokenSource()
            continuacao.invokeOnCancellation { cancelamento.cancel() }
            com.google.android.gms.location.LocationServices
                .getFusedLocationProviderClient(contexto)
                .getCurrentLocation(
                    com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                    cancelamento.token,
                )
                .addOnSuccessListener { continuacao.resume(it) }
                .addOnFailureListener { continuacao.resume(null) }
        }
    } catch (_: SecurityException) {
        null
    }
