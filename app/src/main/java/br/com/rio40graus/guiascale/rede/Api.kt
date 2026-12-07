package br.com.rio40graus.guiascale.rede

import android.content.Context
import br.com.rio40graus.guiascale.BuildConfig
import br.com.rio40graus.guiascale.R
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import java.util.concurrent.TimeUnit

/**
 * Credenciais do guia — as mesmas do app web.
 *
 * Os nomes seguem o que a guias-api valida: `login` e `senha`, não `email`
 * e `password`. Ver GuiaAuthController.
 */
data class PedidoLogin(val login: String, val senha: String)

/**
 * Login e `GET guia/me` devolvem o mesmo envelope de perfil.
 * O nome do guia vem em `guia.nome` / `user.user_metadata.nome` — igual ao web.
 */
data class RespostaLogin(
    val access_token: String?,
    val token_type: String?,
    val expires_in: Int?,
    val user: UsuarioLogin? = null,
    val guia: GuiaPerfil? = null,
)

data class RespostaMe(
    val user: UsuarioLogin? = null,
    val guia: GuiaPerfil? = null,
)

data class UsuarioLogin(
    val id: String? = null,
    val email: String? = null,
    val user_metadata: UsuarioMeta? = null,
)

data class UsuarioMeta(
    val nome: String? = null,
    val foto: String? = null,
)

data class GuiaPerfil(
    val id: String? = null,
    val nome: String? = null,
    val status: String? = null,
    val parceiro_id: Int? = null,
)

/** Nome de exibição: o mesmo critério do web (pessoa.pes_nome). */
fun nomeDoGuia(user: UsuarioLogin?, guia: GuiaPerfil?): String? =
    guia?.nome?.takeIf { it.isNotBlank() }
        ?: user?.user_metadata?.nome?.takeIf { it.isNotBlank() }

/** `usuarios.usu_id` — login e /me devolvem como string em user.id / guia.id. */
fun usuIdDoGuia(user: UsuarioLogin?, guia: GuiaPerfil?): Int? =
    user?.id?.toIntOrNull()
        ?: guia?.id?.toIntOrNull()


/**
 * Uma leitura, no formato que a guias-api espera.
 *
 * `capturado_em` vai em ISO 8601 COM fuso. O servidor guarda no fuso da
 * aplicação, e sem o deslocamento um ponto capturado às 9h viraria 6h ou 12h
 * dependendo de onde o aparelho estiver.
 */
data class PosicaoEnviada(
    val latitude: Double,
    val longitude: Double,
    val precisao: Float?,
    val velocidade: Float?,
    val capturado_em: String,
    val mapa_id: Int?,
)

data class LotePosicoes(
    val posicoes: List<PosicaoEnviada>,
    /** Quem capturou — a trava de um aparelho por vez. Ver Aparelho. */
    val dispositivo_id: String? = null,
)

data class PedidoEncerramento(
    val latitude: Double,
    val longitude: Double,
    val mapa_id: Int?,
    val dispositivo_id: String? = null,
)

/** Pedido da trava ao apertar "Iniciar embarque". */
data class PedidoInicioEmbarque(
    val dispositivo_id: String,
    val aparelho: String?,
    val mapa_id: Int?,
)

/**
 * O estado da sessão de embarque do guia (iniciar/status). `meu` = a sessão
 * ativa é DESTE aparelho. No 409 o corpo traz os mesmos campos + `error`.
 */
data class RespostaInicioEmbarque(
    val ativo: Boolean? = null,
    val meu: Boolean? = null,
    val iniciado_em: String? = null,
    val aparelho: String? = null,
    val error: String? = null,
)

data class RespostaLote(
    val ok: Boolean,
    val gravadas: Int,
    /** A sessão viva é de outro aparelho: este deve parar de rastrear. */
    val conflito_embarque: Boolean? = null,
    val conflito_aparelho: String? = null,
)

/** Resposta do envio de foto: a URL pública da foto nova. */
data class FotoResposta(val foto: String? = null)

/** Trajeto já no servidor — um dia, opcionalmente de um mapa só. */
data class RespostaPosicoesDia(
    val data: String? = null,
    val total: Int? = 0,
    val posicoes: List<PosicaoRemota> = emptyList(),
    /** Só no escala/posicoes (admin): quem é o guia do trajeto. */
    val guia: GuiaDoTrajeto? = null,
)

data class GuiaDoTrajeto(
    val nome: String? = null,
    val foto: String? = null,
)

data class RespostaPosicoesTodos(
    val guias: List<TrajetoDeUmGuia> = emptyList(),
)

/** Um guia na visão "Todos": quem é + o trajeto do dia. */
data class TrajetoDeUmGuia(
    val usu_id: Int = 0,
    val nome: String? = null,
    val foto: String? = null,
    val posicoes: List<PosicaoRemota> = emptyList(),
)

data class PosicaoRemota(
    val latitude: Double,
    val longitude: Double,
    val precisao: Float? = null,
    val velocidade: Float? = null,
    val capturado_em: String? = null,
    val recebido_em: String? = null,
    val mapa_id: Int? = null,
)


/**
 * O mapa de embarque do dia, como a guias-api devolve em `guia/mapa-embarque`.
 *
 * Campos extras (ocupação, totais, fornecedores…) alimentam a aba Embarque —
 * o Geocheck-in continua usando só o que já usava.
 */
data class RespostaMapas(
    val data: String?,
    val mapas: List<MapaEmbarque> = emptyList(),
)

data class MapaEmbarque(
    val id: Int,
    val tour: String?,
    val tour_id: Int? = null,
    /** Nome do guia dono do mapa — vem na visão "Todos" (escala/mapa-embarque-dia). */
    val guia: String? = null,
    val eh_apoio: Boolean = false,
    val bloqueado: Boolean = false,
    val veiculo: VeiculoMapa? = null,
    val motorista: MotoristaMapa? = null,
    val fornecedor: String? = null,
    val transporte_despesa: TransporteDespesa? = null,
    val fornecedores: List<FornecedorMapa> = emptyList(),
    val ocupacao: OcupacaoMapa? = null,
    val totais: TotaisMapa? = null,
    val caixa: CaixaMapa? = null,
    // Taxas de acesso que o guia decide (vale para todas as reservas do mapa).
    val taxa_guia: TaxaGuiaMapa? = null,
    val reservas: List<ReservaEmbarque> = emptyList(),
)

/** Taxa de acesso que o guia pode marcar (ex.: "Taxa Mirante Rocinha" R$10/pessoa). */
data class TaxaGuiaOpcao(
    val id: Int,
    val nome: String? = null,
    val valor: Double = 0.0,
)

/** Taxas de acesso do mapa: opções do tour, as marcadas e os ids marcados. */
data class TaxaGuiaMapa(
    val opcoes: List<TaxaGuiaOpcao> = emptyList(),
    val escolhidas: List<TaxaGuiaOpcao> = emptyList(),
    val escolhidas_ids: List<Int> = emptyList(),
)

/** Corpo do POST de taxas de acesso: ids marcados (vazio = limpar). */
data class TaxasAutonomiaBody(
    val tax_ids: List<Int>,
)

data class VeiculoMapa(
    val tipo: String? = null,
    val modelo: String? = null,
    val capacidade: Int? = null,
    val placa: String? = null,
)

data class MotoristaMapa(
    val nome: String? = null,
    val telefone: String? = null,
)

data class TransporteDespesa(
    val acerto_fornecedor_id: Int = 0,
    val valor: Double = 0.0,
    val descricao: String? = null,
    val permite_pagamento: Boolean = false,
    val pagamentos: List<PagamentoFornecedor> = emptyList(),
)

data class FornecedorMapa(
    val origem: String? = null,
    val permite_pagamento: Boolean = false,
    /** Despesa que este guia lançou ("Faltou alguma despesa?"), ainda sem pagamento. */
    val pode_excluir: Boolean = false,
    val acerto_fornecedor_id: Int? = null,
    val fornecedor_id: Int? = null,
    val nome: String? = null,
    val atividade: String? = null,
    val descricao: String? = null,
    val valor: Double = 0.0,
    val pax: Int? = null,
    // Breakdown por categoria (só na cobrança por pessoa; nulo por serviço).
    val adt: Int? = null,
    val chd: Int? = null,
    val inf: Int? = null,
    val jovem: Int? = null,
    val idoso: Int? = null,
    // Como o mapa foi gerado (base estável das reservas), para a modal de meia.
    val gerado: CategoriasPax? = null,
    val pagamentos: List<PagamentoFornecedor> = emptyList(),
)

/** Quantidades por categoria — usado no "reservado (gerado)" da meia. */
data class CategoriasPax(
    val adt: Int = 0,
    val chd: Int = 0,
    val inf: Int = 0,
    val jovem: Int = 0,
    val idoso: Int = 0,
)

data class PagamentoFornecedor(
    val id: Int = 0,
    val forma_id: Int? = null,
    val forma: String? = null,
    val parcela_id: Int? = null,
    val parcela: String? = null,
    val valor: Double = 0.0,
)

data class OcupacaoMapa(
    val pax: Int = 0,
    val capacidade: Int? = null,
    val percentual: Int? = null,
)

data class TotaisMapa(
    val reservas: Int = 0,
    val adt: Int = 0,
    val chd: Int = 0,
    val inf: Int = 0,
    val jovem: Int = 0,
    val idoso: Int = 0,
    val pax: Int = 0,
    val valor: Double = 0.0,
    val a_receber: Double = 0.0,
    val a_pagar: Double = 0.0,
)

data class CaixaMapa(
    val recebido: Double = 0.0,
    val adiantamentos: Double = 0.0,
    val pago: Double = 0.0,
    val saldo: Double = 0.0,
)

/** Um pax da reserva: nome e telefone (o web mostra um contato por pax). */
data class PassageiroReserva(val nome: String? = null, val telefone: String? = null)

data class ReservaEmbarque(
    val id: Int,
    val hora: String?,
    val embarque: String?,
    val endereco: String?,
    val bairro: String?,
    val apto: String?,
    val pax: String?,
    val voucher: String?,
    val passeio: String? = null,
    val idioma: String? = null,
    val idioma_id: Int? = null,
    val idioma_nome: String? = null,
    val adt: Int = 0,
    val chd: Int = 0,
    val inf: Int = 0,
    val jovem: Int = 0,
    val idoso: Int = 0,
    val total: Int? = null,
    val parcial: ParcialEmbarque? = null,
    val a_receber: Double = 0.0,
    val valor: Double = 0.0,
    val taxas: Double = 0.0,
    /**
     * Produtos lançados na reserva (quantidade × valor registrado). Ficam
     * fora de a_receber: o card soma por cima, igual ao web.
     */
    val produtos: Double = 0.0,
    val cortesia: Double? = null,
    val telefone: String? = null,
    val observacao: String? = null,
    val checked_in_at: String? = null,
    val pagamentos: List<PagamentoLancado> = emptyList(),
    val status: StatusReserva?,
    val latitude: Double?,
    val longitude: Double?,
    /** Todos os pax da reserva ("+ Pax" no painel); o primeiro é o de `telefone`. */
    val passageiros: List<PassageiroReserva> = emptyList(),
)

data class ParcialEmbarque(
    val adulto: Int = 0,
    val chd: Int = 0,
    val infantil: Int = 0,
    val jovem: Int = 0,
    val idoso: Int = 0,
)

data class PagamentoLancado(
    val pag_id: Int = 0,
    val forma_id: Int = 0,
    val forma: String? = null,
    val tipo: String? = null,
    val parcela_id: Int? = null,
    val parcela: String? = null,
    val valor: Double = 0.0,
    val taxa: Double = 0.0,
)

/** Produto do passeio oferecido na reserva — espelho do `ProdutoVitrine` do web. */
data class ProdutoVitrine(
    val id: Int,
    val nome: String? = null,
    val imagem: String? = null,
    val valor: Double = 0.0,
    val quantidade: Int = 0,
    val obrigatorio: Boolean = false,
    val decisao_guia: Boolean = false,
    val valor_registrado: Boolean = false,
)

/** Reserva do mapa com os produtos que ela pode receber. */
data class ReservaVitrine(
    val id: Int,
    val nome: String? = null,
    val voucher: String? = null,
    val produtos: List<ProdutoVitrine> = emptyList(),
) {
    val quantidadeTotal: Int get() = produtos.sumOf { it.quantidade }
    val valorTotal: Double get() = produtos.sumOf { it.quantidade * it.valor }
}

data class RespostaVitrine(val reservas: List<ReservaVitrine>? = null)

data class ItemProdutoReserva(val produto_venda_id: Int, val quantidade: Int)

data class PedidoProdutosReserva(val produtos: List<ItemProdutoReserva>)

data class OcorrenciaMapa(
    val id: Int,
    val relato: String?,
    val status: String? = null,
    val usuario_id: Int? = null,
    val autor_nome: String? = null,
    val data_adicionado: String? = null,
    val data_alterado: String? = null,
)

data class RespostaOcorrencias(
    val ocorrencias: List<OcorrenciaMapa> = emptyList(),
)

data class PedidoOcorrencia(val relato: String)

/*
 * Despesa extra do passeio ("Faltou alguma despesa?"). O financeiro cadastra a
 * despesa no fornecedor marcada como SEM PREÇO; o guia escolhe atividade +
 * despesa e informa o valor. Entra no acerto do mapa e volta em `fornecedores`,
 * com "Informar pagamento".
 */
data class AtividadeDespesa(val id: Int, val nome: String?)

data class RespostaAtividadesDespesa(val atividades: List<AtividadeDespesa> = emptyList())

/** `nome` já vem pronto da API: "Fornecedor - Despesa". */
data class DespesaSemPreco(
    val id: Int,
    val fornecedor: String? = null,
    val despesa: String? = null,
    val nome: String? = null,
)

data class RespostaDespesasSemPreco(val despesas: List<DespesaSemPreco> = emptyList())

data class PedidoDespesaExtra(val parceiro_tarifario_id: Int, val valor: Double)

data class FormaPagamento(
    val id: Int,
    val nome: String?,
    val tipo: String?,
    val credito: Boolean = false,
)

data class ParcelaOpcao(
    val id: Int,
    val nome: String?,
    val taxa: Double = 0.0,
)

data class IdiomaOpcao(
    val id: Int,
    val nome: String?,
    val codigo: String?,
)

data class StatusReserva(
    val id: Int,
    val nome: String?,
    val cor: String?,
)

/**
 * Troca de status da reserva no embarque.
 *
 * O guia só pode marcar três: 2 CHECK-IN, 3 NO-SHOW e 8 PARCIAL.
 * NO-SHOW exige motivo_id; PARCIAL manda quantos NÃO embarcaram por categoria.
 * Ver GuiaReservaStatusController.
 */
data class PedidoStatus(
    val status_id: Int,
    val motivo_id: Int? = null,
    val adulto: Int? = null,
    val chd: Int? = null,
    val infantil: Int? = null,
    val jovem: Int? = null,
    val idoso: Int? = null,
)

/**
 * Nova quantidade RESERVADA por categoria — só para aumentar.
 * Redução continua pelo status PARCIAL (PedidoStatus).
 */
data class PedidoQuantidadeReserva(
    val adulto: Int,
    val chd: Int,
    val infantil: Int,
    val jovem: Int,
    val idoso: Int,
)

data class PedidoIdioma(val idioma_id: Int)

/** Celular que recebe push: o token do Firebase deste aparelho. */
data class PedidoDispositivo(
    val token: String,
    val plataforma: String = "android",
    val versao: String? = null,
)

data class PedidoPagamentos(val pagamentos: List<ItemPagamento>)

data class ItemPagamento(
    val forma_id: Int,
    val valor: Double,
    val parcela_id: Int? = null,
    val pag_id: Int? = null,
)

/** Lançamento de pagamento AO FORNECEDOR (acerto). */
data class PedidoPagamentosFornecedor(val pagamentos: List<ItemPagamentoFornecedor>)

data class ItemPagamentoFornecedor(
    val forma_id: Int,
    val valor: Double,
    val parcela_id: Int? = null,
    val id: Int? = null,
)

/** Meia: quantos pax pagaram em cada categoria (soma = reservado). */
data class PedidoQuantidadesFornecedor(
    val adt: Int,
    val chd: Int,
    val inf: Int,
    val jovem: Int,
    val idoso: Int,
)

data class CategoriaMotivo(val id: Int, val nome: String?)

data class MotivoStatus(
    val mot_id: Int,
    val mot_nome: String?,
    val categoria_id: Int?,
)

data class RespostaMotivos(
    val categorias: List<CategoriaMotivo> = emptyList(),
    val motivos: List<MotivoStatus> = emptyList(),
)

data class RespostaFormas(val formas: List<FormaPagamento> = emptyList())
data class RespostaParcelas(val parcelas: List<ParcelaOpcao> = emptyList())
data class RespostaIdiomas(val idiomas: List<IdiomaOpcao> = emptyList())

const val STATUS_CHECK_IN = 2
const val STATUS_NO_SHOW = 3
const val STATUS_PARCIAL = 8
const val STATUS_RESERVADO = 1

interface ApiGuias {

    @POST("guia/login")
    suspend fun login(@Body credenciais: PedidoLogin): RespostaLogin

    @GET("guia/me")
    suspend fun me(): RespostaMe

    @POST("guia/posicoes")
    suspend fun enviarPosicoes(@Body lote: LotePosicoes): RespostaLote

    /** Encerramento do embarque: marca no painel onde o guia parou. */
    @POST("guia/embarque/encerrar")
    suspend fun encerrarEmbarque(@Body corpo: PedidoEncerramento): Response<Unit>

    /**
     * A trava de um aparelho por vez: 200 = pode ligar o GPS; 409 = outro
     * aparelho já iniciou (a frase vem no corpo). Response para ler o código.
     */
    @POST("guia/embarque/iniciar")
    suspend fun iniciarEmbarque(@Body corpo: PedidoInicioEmbarque): Response<RespostaInicioEmbarque>

    /** O estado da trava, para sincronizar o botão ao abrir/atualizar a tela. */
    @GET("guia/embarque/status")
    suspend fun statusEmbarque(@Query("dispositivo_id") dispositivoId: String): RespostaInicioEmbarque

    /** O guia troca a própria foto (cabeçalho, perfil e avatar do mapa). */
    @Multipart
    @POST("guia/foto")
    suspend fun enviarFoto(@Part foto: MultipartBody.Part): Response<FotoResposta>

    /* ---- Financeiro: faturas do guia ---- */

    @GET("guia/faturas")
    suspend fun faturas(
        @Query("page") pagina: Int,
        @Query("per_page") porPagina: Int = 10,
    ): PaginaFaturas

    /** Admin inspecionando um guia: só leitura. */
    @GET("escala/faturas")
    suspend fun faturasAdmin(
        @Query("usu_id") usuId: Int? = null,
        @Query("par_id") parId: Int? = null,
        @Query("page") pagina: Int,
        @Query("per_page") porPagina: Int = 10,
    ): PaginaFaturas

    /**
     * O guia solicita o pagamento da fatura: valor + conta + comprovante.
     * Não lança pagamento real — o financeiro confere e aprova ou nega.
     * Um envio por linha de pagamento.
     */
    @Multipart
    @POST("guia/faturas/{id}/comprovante")
    suspend fun enviarComprovanteFatura(
        @Path("id") faturaId: String,
        @Part arquivo: MultipartBody.Part,
        @Part("valor") valor: RequestBody,
        @Part("forma_id") formaId: RequestBody,
    ): Response<ResponseBody>

    /** `solicitacao=true`: o id é de uma solicitação do guia, não de pagamento real. */
    @Streaming
    @GET("guia/faturas/comprovantes/{id}")
    suspend fun baixarComprovanteFatura(
        @Path("id") id: Int,
        @Query("solicitacao") solicitacao: Int? = null,
    ): Response<ResponseBody>

    @Streaming
    @GET("escala/faturas/comprovantes/{id}")
    suspend fun baixarComprovanteFaturaAdmin(
        @Path("id") id: Int,
        @Query("usu_id") usuId: Int? = null,
        @Query("par_id") parId: Int? = null,
        @Query("solicitacao") solicitacao: Int? = null,
    ): Response<ResponseBody>

    /** Trajeto gravado no servidor; com mapa_id vem só o daquele embarque. */
    @GET("guia/posicoes")
    suspend fun listarPosicoes(
        @Query("data") data: String? = null,
        @Query("mapa_id") mapaId: Int? = null,
    ): RespostaPosicoesDia

    /*
     * Invalida o token no servidor. Devolve Response, e não o corpo, porque
     * quem sai do app não pode depender da resposta: o guia desliga no fim do
     * passeio, muitas vezes sem sinal, e a saída local acontece de todo jeito.
     */
    @POST("guia/logout")
    suspend fun logout(): Response<Unit>

    /*
     * Push (FCM): liga/desliga este celular ao guia logado. Response pelo
     * mesmo motivo do logout — falhar aqui não pode travar login nem saída.
     * O DELETE leva corpo, e o @DELETE do Retrofit não aceita: daí o @HTTP.
     */
    @POST("guia/dispositivo")
    suspend fun registrarDispositivo(@Body pedido: PedidoDispositivo): Response<Unit>

    @HTTP(method = "DELETE", path = "guia/dispositivo", hasBody = true)
    suspend fun removerDispositivo(@Body pedido: PedidoDispositivo): Response<Unit>

    /** Mapas do dia, com as reservas e as coordenadas de cada ponto. */
    @GET("guia/mapa-embarque")
    suspend fun mapaEmbarque(@Query("data") data: String? = null): RespostaMapas

    @GET("guia/reserva/status-motivos")
    suspend fun statusMotivos(): RespostaMotivos

    @GET("guia/formas-pagamento")
    suspend fun formasPagamento(): RespostaFormas

    @GET("guia/parcelas")
    suspend fun parcelas(): RespostaParcelas

    @GET("guia/idiomas")
    suspend fun idiomas(): RespostaIdiomas

    @POST("guia/reserva/{reservaId}/status")
    suspend fun trocarStatus(
        @Path("reservaId") reservaId: Int,
        @Body corpo: PedidoStatus,
    ): Response<Unit>

    @POST("guia/reserva/{reservaId}/quantidades")
    suspend fun salvarQuantidadeReserva(
        @Path("reservaId") reservaId: Int,
        @Body corpo: PedidoQuantidadeReserva,
    ): Response<Unit>

    @POST("guia/reserva/{reservaId}/pagamentos")
    suspend fun salvarPagamentos(
        @Path("reservaId") reservaId: Int,
        @Body corpo: PedidoPagamentos,
    ): Response<Unit>

    @POST("guia/reserva/{reservaId}/idioma")
    suspend fun salvarIdioma(
        @Path("reservaId") reservaId: Int,
        @Body corpo: PedidoIdioma,
    ): Response<Unit>

    // Taxas de acesso que o guia decide (por mapa). Vazio = limpar.
    @POST("guia/mapa/{mapaId}/taxas-autonomia")
    suspend fun salvarTaxasAutonomia(
        @Path("mapaId") mapaId: Int,
        @Body corpo: TaxasAutonomiaBody,
    ): Response<Unit>

    // Produtos do passeio (ex.: Drone) que o guia lança no embarque do dia.
    @GET("guia/mapa/{mapaId}/produtos")
    suspend fun produtosMapa(@Path("mapaId") mapaId: Int): RespostaVitrine

    @POST("guia/mapa/{mapaId}/reservas/{reservaId}/produtos")
    suspend fun salvarProdutosReserva(
        @Path("mapaId") mapaId: Int,
        @Path("reservaId") reservaId: Int,
        @Body corpo: PedidoProdutosReserva,
    ): Response<RespostaVitrine>

    @POST("guia/fornecedor/{acertoFornecedorId}/pagamentos")
    suspend fun salvarPagamentosFornecedor(
        @Path("acertoFornecedorId") acertoFornecedorId: Int,
        @Body corpo: PedidoPagamentosFornecedor,
    ): Response<Unit>

    @POST("guia/fornecedor/{acertoFornecedorId}/quantidades")
    suspend fun salvarQuantidadesFornecedor(
        @Path("acertoFornecedorId") acertoFornecedorId: Int,
        @Body corpo: PedidoQuantidadesFornecedor,
    ): Response<Unit>

    @GET("guia/despesas-extras/atividades")
    suspend fun atividadesDespesa(): RespostaAtividadesDespesa

    @GET("guia/despesas-extras/despesas")
    suspend fun despesasSemPreco(@Query("atividade_id") atividadeId: Int): RespostaDespesasSemPreco

    @POST("guia/mapa/{mapaId}/despesas-extras")
    suspend fun adicionarDespesaExtra(
        @Path("mapaId") mapaId: Int,
        @Body corpo: PedidoDespesaExtra,
    ): Response<Unit>

    /** `id` = acerto_fornecedor_id da despesa que o próprio guia lançou. */
    @DELETE("guia/despesa-extra/{id}")
    suspend fun excluirDespesaExtra(@Path("id") id: Int): Response<Unit>

    @GET("guia/mapa/{mapaId}/ocorrencias")
    suspend fun listarOcorrencias(@Path("mapaId") mapaId: Int): RespostaOcorrencias

    @POST("guia/mapa/{mapaId}/ocorrencias")
    suspend fun criarOcorrencia(
        @Path("mapaId") mapaId: Int,
        @Body corpo: PedidoOcorrencia,
    ): Response<Unit>

    @PUT("guia/ocorrencia/{id}")
    suspend fun editarOcorrencia(
        @Path("id") id: Int,
        @Body corpo: PedidoOcorrencia,
    ): Response<Unit>

    @DELETE("guia/ocorrencia/{id}")
    suspend fun excluirOcorrencia(@Path("id") id: Int): Response<Unit>

    @GET("guia/checklist")
    suspend fun checklist(
        @Query("tour_id") tourId: Int,
        @Query("data") data: String,
        @Query("mapa_id") mapaId: Int? = null,
    ): RespostaChecklist

    @POST("guia/checklist/{tarefaId}/feito")
    suspend fun marcarChecklist(
        @Path("tarefaId") tarefaId: String,
        @Body corpo: PedidoChecklistFeito,
    ): Response<Unit>

    @GET("guia/painel")
    suspend fun painel(@Query("periodo") periodo: String): KpisDoPainel

    @GET("guia/passeios-guia")
    suspend fun passeiosGuia(@Query("periodo") periodo: String): PasseiosDoGuia

    @GET("guia/agenda")
    suspend fun agenda(
        @Query("de") de: String,
        @Query("ate") ate: String,
    ): AgendaDoGuia

    @GET("guia/ficha")
    suspend fun ficha(): FichaGuia

    @GET("guia/lei-progresso")
    suspend fun leiProgresso(): ProgressoDaLei

    @POST("guia/lei-progresso")
    suspend fun salvarLeiProgresso(@Body corpo: ProgressoDaLei): Response<Unit>

    @GET("guia/disponibilidade")
    suspend fun listarBloqueios(@Query("from") from: String? = null): RespostaBloqueios

    @POST("guia/disponibilidade")
    suspend fun criarBloqueios(@Body corpo: PedidoBloqueios): RespostaBloqueios

    @POST("guia/disponibilidade/remover")
    suspend fun removerBloqueios(@Body corpo: PedidoRemoverBloqueios): Response<Unit>

    @GET("guia/disponibilidade/dias-semana")
    suspend fun diasSemana(): DiasSemanaGuia

    @GET("guia/disponibilidade/dias-ocupados")
    suspend fun diasOcupados(@Query("from") from: String? = null): RespostaDiasOcupados

    @GET("guia/solicitacoes-trabalho")
    suspend fun listarSolicitacoes(@Query("from") from: String? = null): RespostaSolicitacoes

    @POST("guia/solicitacoes-trabalho")
    suspend fun criarSolicitacoes(@Body corpo: PedidoSolicitacoes): RespostaSolicitacoes

    /**
     * Trânsito ao vivo pelo Google Routes — a chave fica no servidor, nunca no
     * app. Mesmo endpoint que o Radar do web usa (guia/trafego/google).
     */
    @POST("guia/trafego/google")
    suspend fun trafegoGoogle(@Body corpo: PedidoTrafegoGoogle): RespostaTrafegoGoogle

    // -------------------------------------------------------------- acesso único

    /**
     * Login ÚNICO (guia + admin). O servidor decide a tabela e devolve o tipo.
     * Substitui o guia/login: com admin, o token vale nas rotas de inspeção.
     */
    @POST("app/acesso")
    suspend fun acesso(@Body credenciais: PedidoLogin): RespostaAcesso

    /** Salva a ordem das reservas do mapa (ordem_mapa_embarque). Igual ao web. */
    @POST("guia/mapa/{mapaId}/ordem")
    suspend fun ordenarReservas(
        @Path("mapaId") mapaId: Int,
        @Body corpo: PedidoOrdemReservas,
    ): Response<Unit>

    // --------------------------------------------------- inspeção admin (escala)
    // Mesmos JSONs das rotas de guia; só muda o caminho e o usu_id do guia.

    /** Admin, visão "Todos" do Geocheck-in: os mapas de TODOS os guias no dia. */
    @GET("escala/mapa-embarque-dia")
    suspend fun mapasDoDiaAdmin(@Query("data") data: String): RespostaMapas

    /** Admin, visão "Todos": o trajeto de cada guia que se moveu no dia. */
    @GET("escala/posicoes-todos")
    suspend fun posicoesTodosAdmin(@Query("data") data: String): RespostaPosicoesTodos

    /** Admin: o trajeto (GPS) do guia inspecionado no dia — o Geocheck-in mostra o guia no mapa. */
    @GET("escala/posicoes")
    suspend fun posicoesAdmin(
        @Query("usu_id") usuId: Int,
        @Query("data") data: String,
    ): RespostaPosicoesDia

    /** Escala do dia (titular e apoio) — o seletor do Geocheck-in só lista quem trabalha na data. */
    @GET("escala")
    suspend fun escalaDoDia(@Query("data") data: String): RespostaEscalaDoDia

    @GET("guias/select-options")
    suspend fun guiasSelect(@Query("data") data: String? = null): RespostaGuiasSelect

    /** Candidatos/guias cadastrados — completa as abas Inativos/Bloqueados do seletor. */
    @GET("candidatos")
    suspend fun candidatos(): RespostaCandidatos

    @GET("escala/mapa-embarque")
    suspend fun mapaEmbarqueAdmin(
        @Query("usu_id") usuId: Int? = null,
        @Query("par_id") parId: Int? = null,
        @Query("data") data: String? = null,
    ): RespostaMapas

    @GET("escala/painel")
    suspend fun painelAdmin(
        @Query("usu_id") usuId: Int,
        @Query("periodo") periodo: String,
    ): KpisDoPainel

    @GET("escala/passeios-guia")
    suspend fun passeiosGuiaAdmin(
        @Query("usu_id") usuId: Int,
        @Query("periodo") periodo: String,
    ): PasseiosDoGuia

    @GET("escala/agenda")
    suspend fun agendaAdmin(
        @Query("usu_id") usuId: Int,
        @Query("de") de: String,
        @Query("ate") ate: String,
    ): AgendaDoGuia

    @GET("escala/ficha")
    suspend fun fichaAdmin(@Query("usu_id") usuId: Int): FichaGuia

    @GET("escala/solicitacoes-trabalho")
    suspend fun solicitacoesAdmin(
        @Query("usu_id") usuId: Int,
        @Query("from") from: String? = null,
    ): RespostaSolicitacoes

    @GET("disponibilidade")
    suspend fun bloqueiosAdmin(
        @Query("usu_id") usuId: Int,
        @Query("from") from: String? = null,
    ): RespostaBloqueios

    @GET("escala/mapa/{mapaId}/ocorrencias")
    suspend fun ocorrenciasAdmin(@Path("mapaId") mapaId: Int): RespostaOcorrencias

    @POST("trafego/google")
    suspend fun trafegoGoogleAdmin(@Body corpo: PedidoTrafegoGoogle): RespostaTrafegoGoogle
}

/** Resposta do login único: `tipo` diz se é guia ou admin. */
data class RespostaAcesso(
    val tipo: String? = null,
    val access_token: String? = null,
    val token_type: String? = null,
    val expires_in: Int? = null,
    val user: UsuarioLogin? = null,
    val guia: GuiaPerfil? = null,
    val is_admin: Boolean = false,
    val funcionario: FuncionarioAdmin? = null,
)

data class FuncionarioAdmin(
    val id: String? = null,
    val nome: String? = null,
    val cargo: String? = null,
)

data class RespostaEscalaDoDia(
    val escalas: List<EscalaDoDia> = emptyList(),
)

/** Uma linha de GET escala?data= (só o que o seletor de guia usa). */
data class EscalaDoDia(
    val par_id: Int = 0,
    val guide_name: String? = null,
    val support_par_id: Int? = null,
    val support_guide_name: String? = null,
    val status: String? = null,
)

data class RespostaGuiasSelect(
    val guias: List<GuiaSelectItem> = emptyList(),
)

data class GuiaSelectItem(
    val id: Int,
    val nome: String? = null,
    val usu_id: Int? = null,
    val atende_no_dia: Boolean = true,
    val solicitacao_trabalho: String? = null,
)

data class RespostaCandidatos(
    val candidatos: List<CandidatoItem> = emptyList(),
)

/** Só os campos que o seletor usa; o endpoint devolve bem mais. */
data class CandidatoItem(
    val usu_id: Int? = null,
    val par_id: Int? = null,
    val nome: String? = null,
    /** Status do candidato (ex.: CANCELADO/REPROVADO são ignorados). */
    val status: String? = null,
    /** parceiros.par_idstatus — 3 ativo, 5 suspenso, 6 bloqueado. */
    val par_idstatus: Int? = null,
)

data class PedidoOrdemReservas(val reservas: List<Int>)

data class PontoTrafego(val lat: Double, val lon: Double)

data class PedidoTrafegoGoogle(
    val origin: PontoTrafego,
    val destination: PontoTrafego,
)

data class RespostaTrafegoGoogle(
    val durationMin: Double = 0.0,
    val staticDurationMin: Double = 0.0,
    val distanceKm: Double = 0.0,
    val description: String? = null,
    val tolls: Boolean = false,
    val error: String? = null,
)

data class RespostaChecklist(
    val tarefas: List<TarefaChecklist> = emptyList(),
)

data class TarefaChecklist(
    val id: String,
    val title: String?,
    val order_index: Int = 0,
    val tours: List<Int> = emptyList(),
    val done: Boolean = false,
    val legado: Boolean = false,
)

data class PedidoChecklistFeito(
    val mapa_id: Int,
    val data: String,
    val done: Boolean,
)

data class KpisDoPainel(
    val periodo: PeriodoPainel? = null,
    val diasTrabalhados: Int = 0,
    val passeiosRealizados: Int = 0,
    val passeiosLista: List<PasseioListaItem> = emptyList(),
    val totalServicos: Int = 0,
    val passeiosDistintos: Int = 0,
    val agendamentos: Int = 0,
    val ultimos7dias: List<ItemAgenda> = emptyList(),
    val proximos: List<ItemAgenda> = emptyList(),
    val receita: Double = 0.0,
    val evolucao: List<EvolucaoMes> = emptyList(),
    val transportes: List<TransporteRanking> = emptyList(),
    val passeiosRanking: List<PasseioRanking> = emptyList(),
    val aniversario: String? = null,
)

data class PeriodoPainel(val de: String? = null, val ate: String? = null)

data class PasseioListaItem(
    val id: String? = null,
    val date: String? = null,
    val tour_name: String? = null,
    val start_time: String? = null,
    val transport: String? = null,
    val company: String? = null,
    val status: String? = null,
)

data class ItemAgenda(
    val id: String? = null,
    val date: String? = null,
    val tour_name: String? = null,
    val start_time: String? = null,
    val transport: String? = null,
    val company: String? = null,
    val pax: Int = 0,
    val status: String? = null,
)

data class EvolucaoMes(
    val mes: String? = null,
    val diasTrabalhados: Int = 0,
    val passeios: Int = 0,
    val receita: Double = 0.0,
)

data class TransporteRanking(
    val nome: String? = null,
    val quantidade: Int = 0,
    val percentual: Double = 0.0,
)

data class PasseioRanking(
    val nome: String? = null,
    val qty: Int = 0,
)

data class PasseiosDoGuia(
    val periodo: PeriodoPainel? = null,
    val comparativo: List<ComparativoPasseio> = emptyList(),
    val detalhamento: List<DetalhePasseio> = emptyList(),
)

data class ComparativoPasseio(
    val nome: String? = null,
    val atual: Int = 0,
    val anterior: Int = 0,
)

data class DetalhePasseio(
    val nome: String? = null,
    val qty: Int = 0,
    val pax: Int = 0,
    val receita: Double = 0.0,
    val avaliacao: Double? = null,
)

data class AgendaDoGuia(
    val periodo: PeriodoPainel? = null,
    val itens: List<ItemAgenda> = emptyList(),
)

data class FichaGuia(
    val guide: GuiaFichaDados? = null,
    val estatisticas: GuiaFichaStats? = null,
    val especialidades: List<EspecialidadeGuia> = emptyList(),
)

data class GuiaFichaDados(
    val usu_id: Int? = null,
    val name: String? = null,
    val photo_url: String? = null,
    val cadastur: String? = null,
    val whatsapp: String? = null,
    val email: String? = null,
    val data_entrada: String? = null,
    val level: String? = null,
    val status: String? = null,
    val observacoes: String? = null,
)

data class GuiaFichaStats(
    val anosEmpresa: Int = 0,
    val tempoEmpresa: String? = null,
    val totalPasseios: Int = 0,
    val nivel: String? = null,
    val ocorrenciasAno: Int = 0,
    val avaliacaoMedia: Double? = null,
    val pontualidadePct: Double? = null,
)

data class EspecialidadeGuia(
    val destino: String? = null,
    val nivel: Int = 0,
)

data class ProgressoDaLei(
    val open_ids: List<String> = emptyList(),
    val last_section: String? = null,
)

data class RespostaBloqueios(
    val bloqueios: List<BloqueioGuia> = emptyList(),
)

data class BloqueioGuia(
    val id: String? = null,
    val guide_id: String? = null,
    val usu_id: Int = 0,
    val date: String,
    val status: String? = null,
    val reason: String? = null,
    val source: String? = null,
    val situacao: String? = null,
    val motivo_decisao: String? = null,
)

data class PedidoBloqueios(
    val dates: List<String>,
    val reason: String? = null,
    val source: String = "app-guia",
)

data class PedidoRemoverBloqueios(
    val dates: List<String>,
)

data class DiasSemanaGuia(
    val dias: List<Int> = emptyList(),
    val restrito: Boolean = false,
)

data class RespostaDiasOcupados(
    val dias: List<String> = emptyList(),
)

data class RespostaSolicitacoes(
    val solicitacoes: List<SolicitacaoTrabalho> = emptyList(),
)

data class SolicitacaoTrabalho(
    val id: String? = null,
    val usu_id: Int = 0,
    val date: String,
    val reason: String? = null,
    val source: String? = null,
    val situacao: String? = null,
    val motivo_decisao: String? = null,
)

data class PedidoSolicitacoes(
    val dates: List<String>,
    val reason: String? = null,
    val source: String = "app-guia",
)

/**
 * O cliente HTTP do app.
 *
 * O token entra por interceptor, e não em cada chamada: assim nenhuma
 * requisição nova esquece de mandá-lo. Quem guarda o token é a Sessao.
 *
 * Os tempos são curtos de propósito. O envio roda em segundo plano, e uma
 * requisição pendurada em rede ruim segura a fila inteira — melhor falhar
 * rápido e tentar de novo, que é o que o WorkManager faz.
 */
object Rede {

    private val autenticacao = okhttp3.Interceptor { cadeia ->
        val token = Sessao.token
        val pedido = if (token.isNullOrBlank()) {
            cadeia.request()
        } else {
            cadeia.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")
                .build()
        }
        val resposta = cadeia.proceed(pedido)
        // Token morto: tira da sessão e manda a tela de volta ao login.
        // Login/admin-login podem devolver 401 com senha errada — não contar.
        val caminho = resposta.request.url.encodedPath
        val ehLogin = caminho.endsWith("/login") || caminho.endsWith("/admin/login")
        if (resposta.code == 401 && !token.isNullOrBlank() && !ehLogin) {
            Sessao.notificarExpirada()
        }
        resposta
    }

    private val cliente = OkHttpClient.Builder()
        .addInterceptor(autenticacao)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }
        )
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: ApiGuias = Retrofit.Builder()
        .baseUrl(BuildConfig.API_URL)
        .client(cliente)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiGuias::class.java)
}

/**
 * A mensagem que o guia lê quando algo falha.
 *
 * Sem isto a tela mostrava "HTTP 401 Unauthorized": o Retrofit lança
 * HttpException, e o `message` dela é o texto técnico do protocolo, não o que
 * o servidor escreveu. A guias-api responde `{"error": "..."}` em português e
 * já distingue senha errada de acesso bloqueado — é essa frase que interessa,
 * e ela estava sendo descartada.
 *
 * Fallback: `erro_login` só na tela de entrar (token vazio). Aqui, 401/403 =
 * sessão; demais erros = carregar dados — antes tudo virava "Confira o login",
 * o que assustava no Painel depois de já autenticado.
 */
fun mensagemDeErro(contexto: Context, erro: Throwable): String = when (erro) {

    is HttpException -> {
        val doServidor = runCatching {
            val corpo = erro.response()?.errorBody()?.string().orEmpty()
            JSONObject(corpo).optString("error").takeIf { it.isNotBlank() }
        }.getOrNull()

        doServidor ?: when (erro.code()) {
            401, 403 -> contexto.getString(R.string.erro_sessao)
            429 -> contexto.getString(R.string.erro_muitas_tentativas)
            else -> contexto.getString(R.string.erro_carregar)
        }
    }

    // Sem rede, DNS fora, servidor local desligado: tudo chega como IOException.
    is java.io.IOException -> contexto.getString(R.string.erro_sem_conexao)

    else -> contexto.getString(R.string.erro_carregar)
}

/**
 * Só na tela Entrar: 401/403 sem frase do servidor = login/senha errados.
 * Depois de autenticado, use [mensagemDeErro] (fala em sessão / carregar dados).
 */
fun mensagemDeErroLogin(contexto: Context, erro: Throwable): String = when (erro) {
    is HttpException -> {
        val doServidor = runCatching {
            val corpo = erro.response()?.errorBody()?.string().orEmpty()
            JSONObject(corpo).optString("error").takeIf { it.isNotBlank() }
        }.getOrNull()

        doServidor ?: when (erro.code()) {
            401, 403 -> contexto.getString(R.string.erro_login)
            429 -> contexto.getString(R.string.erro_muitas_tentativas)
            else -> contexto.getString(R.string.erro_login)
        }
    }
    is java.io.IOException -> contexto.getString(R.string.erro_sem_conexao)
    else -> contexto.getString(R.string.erro_login)
}

/**
 * A mesma tradução, para quem devolve `Response` em vez de lançar.
 *
 * O Retrofit só lança HttpException quando o método declara o corpo direto.
 * Nas chamadas que declaram `Response<T>` — porque precisam distinguir o
 * código — o erro chega como uma resposta comum, e a frase do servidor está no
 * errorBody.
 */
fun mensagemDeErro(contexto: Context, resposta: Response<*>): String {
    val doServidor = runCatching {
        val corpo = resposta.errorBody()?.string().orEmpty()
        JSONObject(corpo).optString("error").takeIf { it.isNotBlank() }
    }.getOrNull()

    return doServidor ?: when (resposta.code()) {
        401, 403 -> contexto.getString(R.string.erro_sessao)
        429 -> contexto.getString(R.string.erro_muitas_tentativas)
        else -> contexto.getString(R.string.erro_carregar)
    }
}
