import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {
    namespace = "br.com.rio40graus.guiascale"
    compileSdk = 36

    defaultConfig {
        applicationId = "br.com.rio40graus.guiascale"

        /*
         * minSdk 26 (Android 8).
         *
         * É a versão em que os serviços em primeiro plano e os canais de
         * notificação passaram a funcionar como o app precisa. Abaixo disso o
         * rastreio com a tela apagada não é confiável, e não vale manter código
         * para um aparelho que não entrega a função principal.
         */
        minSdk = 26
        targetSdk = 36

        versionCode = 3
        versionName = "0.1.0"


        /*
         * Chave do Google Maps para Android.
         *
         * Vai embutida no APK porque o SDK do Maps a lê do manifesto — não há
         * como escondê-la, e o Google não espera que se esconda: o que protege
         * a chave é a restrição no console, que a amarra ao nome do pacote
         * (br.com.rio40graus.guiascale) e à impressão SHA-1 do certificado de
         * assinatura. Sem esses dois conferindo, a chave não funciona em app
         * nenhum, mesmo extraída.
         *
         * Duas consequências práticas: a chave precisa listar o SHA-1 do
         * keystore de DEBUG para o mapa aparecer aqui, e o do keystore de
         * RELEASE para aparecer em produção. Se o mapa nascer cinza com o
         * resto funcionando, é quase sempre isso.
         *
         * Para testar outra chave sem editar o arquivo:
         *     ./gradlew -Pguiascale.mapsKey=SUA_CHAVE installDebug
         */
        manifestPlaceholders["mapsApiKey"] =
            (project.findProperty("guiascale.mapsKey") as String?)
                ?: "AIzaSyAJD4920A7GiI8GQIER0TgqQjWgDAgNN5g"
    }

    /*
     * Endereço da API, por tipo de build — trocar aqui, não no código.
     *
     * O debug fala com a guias-api que roda na máquina de quem desenvolve.
     * 10.0.2.2 é o endereço fixo com que o emulador enxerga o host: dentro
     * dele, `localhost` é o próprio Android, e uma chamada para a 8092 de lá
     * não sai do aparelho virtual.
     *
     * Em celular real esse endereço não existe. Passe o IP da máquina na rede:
     *
     *     ./gradlew -Pguiascale.apiUrl=http://192.168.0.10:8092/api/ installDebug
     *
     * Para testar contra homologação, o mesmo caminho serve — é só passar a
     * URL dela.
     */
    val apiDeDebug = (project.findProperty("guiascale.apiUrl") as String?)
        ?: "http://10.0.2.2:8092/api/"

    /*
     * PAINEL_URL: raiz do backend do painel (rio40graus). As imagens dos
     * produtos ficam no storage dele, e a guias-api devolve só o caminho
     * relativo — igual ao VITE_RIO40GRAUS_API_URL do app web.
     *
     *     ./gradlew -Pguiascale.painelUrl=http://192.168.0.10:8000/ installDebug
     */
    val painelDeDebug = (project.findProperty("guiascale.painelUrl") as String?)
        ?: "http://10.0.2.2:8000/"

    /*
     * Reverb (tempo real do Geocheck-in): o MESMO servidor do web. A chave do app
     * é pública (vai no bundle do web também). Local: o Reverb da comunicação na 8081.
     */
    val reverbDeDebug = (project.findProperty("guiascale.reverbHost") as String?) ?: "10.0.2.2"
    val reverbPortaDeDebug = (project.findProperty("guiascale.reverbPort") as String?) ?: "8081"
    // Mesma chave do Reverb local (comunicacao + painel + scale-guide-pro).
    val reverbChaveDeDebug = (project.findProperty("guiascale.reverbKey") as String?) ?: "1cd107674c576f3b7270"
    val reverbChaveServidor = "788fa5fcae01ab3ab5c25c31cb1d0151"

    /*
     * Assinatura de release (chave de upload da Play Store).
     *
     * Os dados ficam em keystore.properties, na raiz do projeto, fora do git.
     * Sem esse arquivo o release cai na chave de debug: instala no celular,
     * mas a Play Store recusa.
     */
    val arquivoKeystore = rootProject.file("keystore.properties")
    val dadosKeystore = Properties().apply {
        if (arquivoKeystore.exists()) arquivoKeystore.inputStream().use { load(it) }
    }
    signingConfigs {
        if (arquivoKeystore.exists()) {
            create("release") {
                storeFile = file(dadosKeystore.getProperty("storeFile"))
                storePassword = dadosKeystore.getProperty("storePassword")
                keyAlias = dadosKeystore.getProperty("keyAlias")
                keyPassword = dadosKeystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            buildConfigField("String", "API_URL", "\"$apiDeDebug\"")
            buildConfigField("String", "PAINEL_URL", "\"$painelDeDebug\"")
            buildConfigField("String", "REVERB_HOST", "\"$reverbDeDebug\"")
            buildConfigField("int", "REVERB_PORT", reverbPortaDeDebug)
            buildConfigField("boolean", "REVERB_TLS", "false")
            buildConfigField("String", "REVERB_KEY", "\"$reverbChaveDeDebug\"")
        }
        /*
         * homolog: APK para o pessoal testar contra o ambiente de homologação.
         *
         * Fica fixo na API de homologação do guia — que, no servidor, já
         * conversa com o painel de homologação (RIO40GRAUS_API_URL).
         * Assinado com a chave de debug e com sufixo no pacote: instala ao lado
         * do app de produção, sem substituir um pelo outro no celular.
         *
         *     ./gradlew assembleHomolog
         */
        create("homolog") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".homolog"
            versionNameSuffix = "-homolog"
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            buildConfigField("String", "API_URL", "\"https://api-homol-guide.titanx.ia.br/api/\"")
            buildConfigField("String", "PAINEL_URL", "\"https://api-homol-painel.titanx.ia.br/\"")
            buildConfigField("String", "REVERB_HOST", "\"reverb.titanx.ia.br\"")
            buildConfigField("int", "REVERB_PORT", "443")
            buildConfigField("boolean", "REVERB_TLS", "true")
            buildConfigField("String", "REVERB_KEY", "\"$reverbChaveServidor\"")
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "API_URL", "\"https://api-guide.titanx.ia.br/api/\"")
            buildConfigField("String", "PAINEL_URL", "\"https://api-painel.titanx.ia.br/\"")
            buildConfigField("String", "REVERB_HOST", "\"reverb.titanx.ia.br\"")
            buildConfigField("int", "REVERB_PORT", "443")
            buildConfigField("boolean", "REVERB_TLS", "true")
            buildConfigField("String", "REVERB_KEY", "\"$reverbChaveServidor\"")
            // Chave de upload quando houver keystore.properties; senão, debug
            // (só para o APK ser instalável — a Play Store não aceita).
            signingConfig = signingConfigs.findByName("release")
                ?: signingConfigs.getByName("debug")
        }
    }

    /*
     * Nome do arquivo do APK de homologação: app-titan-x-guide.apk
     * (em vez do padrão app-homolog.apk), para entregar ao pessoal com um nome
     * que diz o que é. Os demais buildTypes seguem o nome padrão.
     */
    applicationVariants.all {
        val variante = this
        outputs.all {
            val saida = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            when (variante.buildType.name) {
                "homolog" -> saida.outputFileName = "app-titan-x-guide.apk"
                "release" -> saida.outputFileName = "titan-x-guide.apk"
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        // Falso positivo: registerForActivityResult é chamado na MainActivity
        // (ComponentActivity), não num Fragment — a versão do fragment não importa.
        // Só esse check bloqueava o build de release (lintVitalRelease).
        disable += "InvalidFragmentVersionForActivityResult"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    // Splash de abertura (Android 12+ nativo; backport nos anteriores).
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-service:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    // Compose: a BOM fixa as versões do conjunto, para não brigarem entre si.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.ui:ui-tooling-preview")

    // Posição do aparelho: o Fused junta GPS, rede e sensores, e é o que
    // consegue precisão razoável sem manter o GPS ligado o tempo todo.
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Fila local das posições — o que segura o rastro enquanto não há sinal.
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Reenvio: o WorkManager sobrevive a fechar o app e a reiniciar o aparelho.
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Foto do guia no avatar (carrega a imagem da rede no Compose).
    implementation("io.coil-kt:coil-compose:2.7.0")

    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Push: só o Messaging (FCM). A BoM fixa a versão, como a do Compose.
    implementation(platform("com.google.firebase:firebase-bom:34.19.0"))
    implementation("com.google.firebase:firebase-messaging")

    /*
     * Mapa: Google Maps.
     *
     * maps-compose é o invólucro oficial para Compose — ele cuida do ciclo de
     * vida do MapView, que fora do Compose exigiria repassar onCreate, onResume,
     * onPause e onDestroy na mão.
     *
     * Exige Play Services no aparelho. Não é problema no público do app (celular
     * de guia, com Play Store), mas quebra em emulador de imagem "AOSP" — use
     * uma imagem "Google APIs" ou "Play Store".
     */
    implementation("com.google.maps.android:maps-compose:6.4.1")
    implementation("com.google.android.gms:play-services-maps:19.0.0")

    // Arrastar para reordenar (seções e reservas do mapa), como o @dnd-kit do web.
    implementation("sh.calvin.reorderable:reorderable:2.4.3")
}

/*
 * O homolog (pacote .homolog) não está registrado no Firebase — o
 * google-services.json só tem o br.com.rio40graus.guiascale, e o plugin
 * derrubaria o assembleHomolog. Desligado aqui, o APK de homologação compila e
 * só fica sem push.
 */
tasks.configureEach {
    if (name == "processHomologGoogleServices") enabled = false
}
