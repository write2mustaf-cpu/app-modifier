import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.webtoapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.webtoapp.appmodifier"
        minSdk = 26
        targetSdk = 36
        versionCode = 12
        versionName = "1.8.2"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/*.kotlin_module",
                "META-INF/versions/9/module-info.class"
            )
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    androidResources {
        localeFilters += listOf("zh", "en", "ar")
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        abortOnError = false
    }
}

val cloneHostAar = rootProject.layout.projectDirectory.file("clone-host/build/outputs/aar/clone-host-release.aar")
val cloneHostDexDir = layout.projectDirectory.dir("src/main/assets/clone_host")
val sdkDirectory = android.sdkDirectory

tasks.register("syncCloneHostDex") {
    description = "Builds the clone-host runtime DEX that AppCloner injects into cloned APKs."
    group = "build"
    dependsOn(":clone-host:assembleRelease")

    val aarFile = cloneHostAar.asFile
    val dexDir = cloneHostDexDir.asFile
    val sdkDir = sdkDirectory

    doLast {
        val intermediate = layout.buildDirectory.dir("intermediates/clone-host-extract").get().asFile
        intermediate.mkdirs()
        dexDir.mkdirs()

        val extractedJar = File(intermediate, "classes.jar")
        ZipFile(aarFile).use { zip ->
            val entry = zip.getEntry("classes.jar")
                ?: throw GradleException("classes.jar missing from ${aarFile.absolutePath}")
            zip.getInputStream(entry).use { input ->
                extractedJar.outputStream().use { output -> input.copyTo(output) }
            }
        }

        val androidJar = sdkDir.resolve("platforms/android-36/android.jar")
        if (!androidJar.exists()) throw GradleException("android.jar missing at ${androidJar.absolutePath}")

        val d8 = sdkDir.resolve("build-tools")
            .listFiles()?.maxByOrNull { it.name }
            ?.resolve("d8")
            ?: throw GradleException("d8 not found in ${sdkDir.absolutePath}/build-tools")

        File(dexDir, "clone_host.dex").delete()

        val process = ProcessBuilder(
            d8.absolutePath,
            "--release",
            "--min-api", "21",
            "--lib", androidJar.absolutePath,
            "--output", dexDir.absolutePath,
            extractedJar.absolutePath
        ).redirectErrorStream(true).start()

        val output = process.inputStream.bufferedReader().readText()
        if (process.waitFor() != 0) throw GradleException("d8 failed for clone-host: $output")

        val produced = File(dexDir, "classes.dex")
        if (!produced.exists()) throw GradleException("d8 produced no classes.dex: $output")
        val target = File(dexDir, "clone_host.dex")
        produced.renameTo(target)
        val marker = "Lcom/webtoapp/clone/CloneLauncherActivity;".toByteArray()
        val dex = target.readBytes()
        if (!dex.containsSlice(marker)) {
            throw GradleException("clone_host.dex lacks CloneLauncherActivity; generated clones would crash at launch")
        }
    }
}

fun ByteArray.containsSlice(needle: ByteArray): Boolean {
    if (needle.isEmpty() || needle.size > size) return false
    for (start in 0..(size - needle.size)) {
        var matched = true
        for (offset in needle.indices) {
            if (this[start + offset] != needle[offset]) {
                matched = false
                break
            }
        }
        if (matched) return true
    }
    return false
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn("syncCloneHostDex")
}

val apktoolRaw: Configuration by configurations.creating { isTransitive = false }

val rawApktoolJar: Provider<File> = apktoolRaw.elements.map { it.single().asFile }

val patchedApktoolJar: Provider<RegularFile> =
    layout.buildDirectory.file("patched-libs/apktool-lib-2.9.3-patched.jar")

val patchApktoolLib = tasks.register("patchApktoolLib") {
    val source = rawApktoolJar
    val target = patchedApktoolJar
    inputs.file(source)
    outputs.file(target)
    doLast {
        val dst = target.get().asFile
        dst.parentFile.mkdirs()
        ZipFile(source.get()).use { zip ->
            ZipOutputStream(dst.outputStream()).use { out ->
                zip.entries().asSequence()
                    .filterNot { entry -> entry.name.startsWith("brut/androlib/res/decoder/Res9patchStreamDecoder") }
                    .forEach { entry ->
                        out.putNextEntry(ZipEntry(entry.name))
                        zip.getInputStream(entry).use { it.copyTo(out) }
                        out.closeEntry()
                    }
            }
        }
    }
}

dependencies {
    implementation(project(":clone-host"))
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.activity:activity-compose:1.8.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")
    implementation("androidx.navigation:navigation-compose:2.7.5")
    implementation("androidx.datastore:datastore-preferences:1.2.1")

    implementation(platform("androidx.compose:compose-bom:2026.06.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3:1.5.0-alpha17")
    implementation("androidx.compose.material:material-icons-extended:1.7.8")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("io.coil-kt:coil-compose:2.5.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.android.tools.build:apksig:8.3.0")
    implementation("org.bouncycastle:bcpkix-jdk15to18:1.78.1")
    implementation("org.bouncycastle:bcprov-jdk15to18:1.78.1")
    apktoolRaw("org.apktool:apktool-lib:2.9.3")
    implementation(files(patchApktoolLib))
    implementation("org.apktool:brut.j.common:2.9.3")
    implementation("org.apktool:brut.j.dir:2.9.3")
    implementation("org.apktool:brut.j.util:2.9.3")
    implementation("com.android.tools.smali:smali:3.0.3")
    implementation("com.android.tools.smali:smali-baksmali:3.0.3")
    implementation("com.android.tools.smali:smali-dexlib2:3.0.3")
    implementation("com.android.tools.smali:smali-util:3.0.3")
    implementation("com.google.guava:guava:32.0.1-jre")
    implementation("commons-io:commons-io:2.15.1")
    implementation("org.apache.commons:commons-lang3:3.14.0")
    implementation("org.apache.commons:commons-text:1.11.0")
    implementation("xpp3:xpp3:1.1.4c")
    implementation("io.github.skylot:jadx-core:1.4.7")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
