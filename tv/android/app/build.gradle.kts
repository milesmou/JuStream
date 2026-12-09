import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.nio.file.StandardOpenOption.CREATE
import java.nio.file.StandardOpenOption.WRITE
import java.util.Properties
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// The release key stays outside the repository. keystore.properties (ignored)
// names storeFile, storePassword, keyAlias and keyPassword.
val keystore = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

// -Papi22=true (scripts/build-android-tv.sh --api22) builds the Android 5.1 package
// (#144): its own application id, build directory and Go core, and the last
// AndroidX/Media3/Coil releases that still support API 22. The default build is unchanged.
val api22 = providers.gradleProperty("api22").map(String::toBoolean).getOrElse(false)
if (api22) {
    layout.buildDirectory.set(layout.projectDirectory.dir("build/api22"))
}

val firstVersionCode = 1
val explicitVersionCode = providers.gradleProperty("versionCode")
    .orNull
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
    ?.let { raw ->
        raw.toIntOrNull()?.takeIf { it in 1..2_100_000_000 }
            ?: throw GradleException("Invalid Android versionCode property: $raw")
    }

abstract class ApkVersionCounter : BuildService<ApkVersionCounter.Parameters>, AutoCloseable {
    interface Parameters : BuildServiceParameters {
        val counterFile: RegularFileProperty
    }

    private val counterFile get() = parameters.counterFile.get().asFile.toPath()
    private var lockChannel: FileChannel? = null
    private var last = 0

    fun reserve(count: Int, firstCode: Int): IntRange {
        // Hold the lock until this Gradle invocation ends so two packagers
        // cannot reserve the same codes from one checkout.
        val channel = FileChannel.open(counterFile.resolveSibling(".apk-version-code.lock"), CREATE, WRITE)
        lockChannel = channel
        channel.lock()
        last = if (Files.exists(counterFile)) Files.readString(counterFile).trim().toInt() else firstCode - 1
        require(last in 0..(2_100_000_000 - count)) { "Invalid Android version code counter: $last" }
        return (last + 1)..(last + count)
    }

    fun completed(code: Int) {
        if (code <= last) return
        val temp = Files.createTempFile(counterFile.parent, ".apk-version-code.", ".tmp")
        try {
            Files.writeString(temp, "$code\n")
            Files.move(temp, counterFile, ATOMIC_MOVE, REPLACE_EXISTING)
            last = code
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    override fun close() {
        lockChannel?.close()
    }
}

val apkCounter = gradle.sharedServices.registerIfAbsent("apkVersionCounter", ApkVersionCounter::class.java) {
    parameters.counterFile.set(rootProject.layout.projectDirectory.file(".apk-version-code"))
    maxParallelUsages.set(1)
}

val apkTasks = mutableSetOf<String>()
val versionCodes = mutableMapOf<String, Int>()
androidComponents.onVariants { variant ->
    val taskPath = project.path + ":package" + variant.name.replaceFirstChar { it.uppercaseChar() }
    if (explicitVersionCode != null) {
        variant.outputs.forEach { output ->
            output.versionCode.set(explicitVersionCode)
        }
        return@onVariants
    }
    apkTasks += taskPath
    variant.outputs.forEach { output ->
        output.versionCode.set(providers.provider { versionCodes[taskPath] ?: firstVersionCode })
    }
    tasks.matching { it.path == taskPath }.configureEach {
        usesService(apkCounter)
        outputs.upToDateWhen { false }
        outputs.doNotCacheIf("Packaging advances the local Android version code") { true }
        doLast { apkCounter.get().completed(versionCodes.getValue(taskPath)) }
    }
}

// Reserve once for each APK in the actual task graph, after dry runs and
// compilation-only invocations have been ruled out.
gradle.taskGraph.whenReady {
    if (explicitVersionCode != null) {
        logger.lifecycle("Using explicit Android versionCode $explicitVersionCode")
        return@whenReady
    }
    val packaging = allTasks.map { it.path }.filter { it in apkTasks }
    if (!gradle.startParameter.isDryRun && packaging.isNotEmpty()) {
        packaging.zip(apkCounter.get().reserve(packaging.size, firstVersionCode)).forEach { (path, code) ->
            versionCodes[path] = code
            logger.lifecycle("$path will use Android versionCode $code")
        }
    }
}

android {
    namespace = "dev.margbug.mydouyin.tv"
    // AndroidX dependencies require a newer compile SDK than targetSdk 35.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.tv.justream"
        minSdk = if (api22) 22 else 23
        if (api22) applicationIdSuffix = ".legacy"
        targetSdk = 35
        versionCode = explicitVersionCode ?: firstVersionCode
        versionName = "0.1.5" + if (api22) "-api22" else ""
        // Package arm64-v8a only.
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    signingConfigs {
        if (keystore.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystore.getProperty("storeFile"))
                storePassword = keystore.getProperty("storePassword")
                keyAlias = keystore.getProperty("keyAlias")
                keyPassword = keystore.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    if (api22) {
        sourceSets.named("main") {
            jniLibs.setSrcDirs(listOf("build/api22-jni"))
        }
    }

    packaging {
        // Compress native libraries in the APK to keep the sideloadable APK compact.
        jniLibs.useLegacyPackaging = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    val composeBom = if (api22) "2025.11.00" else "2026.09.00"
    val tvMaterial = if (api22) "1.0.1" else "1.1.0"
    val activity = if (api22) "1.11.0" else "1.13.0"
    val lifecycle = if (api22) "2.9.4" else "2.10.0"
    val media3 = if (api22) "1.8.0" else "1.11.1"
    val coil = if (api22) "3.4.0" else "3.6.3"

    implementation(platform("androidx.compose:compose-bom:$composeBom"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.tv:tv-material:$tvMaterial")
    implementation("androidx.activity:activity-compose:$activity")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycle")

    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-exoplayer-hls:$media3")
    implementation("androidx.media3:media3-exoplayer-dash:$media3")
    implementation("androidx.media3:media3-ui:$media3")
    implementation("androidx.media3:media3-datasource-okhttp:$media3")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("io.coil-kt.coil3:coil-compose:$coil")
    implementation("io.coil-kt.coil3:coil-network-okhttp:$coil")
    implementation("com.google.zxing:core:3.5.4")

    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
}
