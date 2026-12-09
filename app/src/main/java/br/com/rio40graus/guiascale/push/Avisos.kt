package br.com.rio40graus.guiascale.push

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import br.com.rio40graus.guiascale.MainActivity
import br.com.rio40graus.guiascale.R
import com.google.firebase.FirebaseApp

/**
 * Os avisos que chegam por push (mapa alterado, bloqueio aprovado...).
 *
 * Canal separado do de rastreio: aquele é permanente e mudo; este é o que
 * precisa chamar a atenção do guia, com som e na tela.
 */
object Avisos {

    /** Mesmo id do meta-data default_notification_channel_id do manifesto. */
    const val CANAL = "avisos"

    fun criarCanal(contexto: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val canal = NotificationChannel(
            CANAL,
            contexto.getString(R.string.canal_avisos),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = contexto.getString(R.string.canal_avisos_descricao)
        }

        contexto.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(canal)
    }

    /**
     * O homolog não está registrado no Firebase (ver app/build.gradle.kts): lá o
     * FirebaseApp não sobe, e pedir o token derrubaria o app. Todo acesso ao
     * Messaging passa por aqui antes.
     */
    fun firebaseAtivo(contexto: Context): Boolean =
        FirebaseApp.getApps(contexto).isNotEmpty()

    /** Android 13+ pede a permissão; abaixo disso ela vem com a instalação. */
    fun podeNotificar(contexto: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    /**
     * @param idFixo se informado, atualiza a mesma notificação (evita duplicar
     * quando o aviso chega por FCM e também pelo Reverb).
     */
    fun mostrar(
        contexto: Context,
        titulo: String,
        texto: String,
        dados: Map<String, String>,
        idFixo: Int? = null,
    ) {
        if (!podeNotificar(contexto)) return

        // Por ora o toque só abre o app. SINGLE_TOP: se ele já está aberto, volta
        // para a frente como estava, sem recriar a tela. Os dados do push seguem
        // como extras para, no futuro, cada aviso abrir a sua tela.
        val id = idFixo ?: System.currentTimeMillis().toInt()
        val abrir = Intent(contexto, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            dados.forEach { (chave, valor) -> putExtra(chave, valor) }
        }
        val pendente = PendingIntent.getActivity(
            contexto,
            id,
            abrir,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val iconeApp = bitmapDoApp(contexto)
        val conteudo = RemoteViews(contexto.packageName, R.layout.notificacao_aviso).apply {
            setTextViewText(R.id.notificacao_titulo, titulo)
            setTextViewText(R.id.notificacao_texto, texto)
            if (iconeApp != null) {
                setImageViewBitmap(R.id.notificacao_icone, iconeApp)
            } else {
                setImageViewResource(R.id.notificacao_icone, R.mipmap.ic_launcher)
            }
        }

        // Foto do app só no RemoteViews (esquerda). Não usar
        // DecoratedCustomViewStyle: no One UI ele desenha o ícone do app
        // ao lado do layout e a imagem fica duplicada. Tampouco setLargeIcon:
        // no Android 12+ ele aparece à direita e no One UI soma outro círculo.
        val notificacao = NotificationCompat.Builder(contexto, CANAL)
            // Ainda obrigatório (barra de status): silhueta branca.
            .setSmallIcon(R.drawable.ic_notificacao)
            .setColor(ContextCompat.getColor(contexto, R.color.marca))
            .setContentTitle(titulo)
            .setContentText(texto)
            .setCustomContentView(conteudo)
            .setCustomBigContentView(conteudo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendente)
            .build()

        contexto.getSystemService(NotificationManager::class.java)
            .notify(id, notificacao)
    }

    /**
     * Foto colorida do ícone do app.
     *
     * O mipmap adaptive não vira bitmap no BitmapFactory — desenhamos o ícone
     * do pacote; se falhar, usamos o PNG em drawable-nodpi.
     */
    private fun bitmapDoApp(contexto: Context): Bitmap? {
        runCatching {
            val drawable = contexto.packageManager.getApplicationIcon(contexto.packageName)
            val lado = 192
            val bitmap = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, lado, lado)
            drawable.draw(canvas)
            return bitmap
        }

        return BitmapFactory.decodeResource(contexto.resources, R.drawable.ic_app_notificacao)
    }
}
