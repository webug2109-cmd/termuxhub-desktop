import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

group = "app.slab"
version = "1.0.0"

kotlin {
    jvmToolchain(21)
}

val slabVersion = version.toString()
val upstreamCommit = "ea14f7fd1549af6428696d018b47c0ceccee32d4"

sourceSets {
    main {
        resources.srcDir(layout.buildDirectory.dir("generated/slab-resources"))
    }
}

val generateSlabResources by tasks.registering(Copy::class) {
    from(rootProject.file("metadata")) {
        into("metadata")
    }
    from(rootProject.file("LICENSE"))
    into(layout.buildDirectory.dir("generated/slab-resources"))
}

tasks.named("processResources") {
    dependsOn(generateSlabResources)
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-opt-in=kotlin.RequiresOptIn")
    }
}

dependencies {
    implementation("org.jetbrains.compose.runtime:runtime:1.13.0")
    implementation("org.jetbrains.compose.ui:ui:1.13.0")
    implementation("org.jetbrains.compose.foundation:foundation:1.13.0")
    implementation("org.jetbrains.compose.material3:material3:1.13.0")
    implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")
    implementation("org.jetbrains.compose.components:components-resources:1.13.0")
    implementation("org.jetbrains.compose.desktop:desktop:1.13.0")

    implementation("org.jetbrains.androidx.navigation:navigation-compose:2.10.0")
    implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-moshi:3.0.0")
    implementation("com.squareup.retrofit2:converter-scalars:3.0.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.moshi:moshi:1.15.2")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.2")

    implementation("io.coil-kt.coil3:coil-compose:3.4.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")
    implementation("com.mikepenz:multiplatform-markdown-renderer:0.39.2")
    implementation("com.mikepenz:multiplatform-markdown-renderer-m3:0.39.2")
    implementation("com.mikepenz:multiplatform-markdown-renderer-coil3:0.39.2")

    implementation("org.jetbrains.pty4j:pty4j:0.14.0")
    implementation("org.xerial:sqlite-jdbc:3.49.1.0")
    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("ch.qos.logback:logback-classic:1.5.18")

    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
}

compose.desktop {
    application {
        mainClass = "app.slab.MainKt"
        jvmArgs += listOf("-Dfile.encoding=UTF-8")

        nativeDistributions {
            targetFormats(TargetFormat.Deb, TargetFormat.Msi, TargetFormat.Exe)
            packageName = "Slab"
            packageVersion = slabVersion
            description = "SLAB — unofficial desktop fork of Termux Hub by maazm7d. Cyph3r Kab4l edition."
            vendor = "Cyph3r Kab4l"
            copyright = "Copyright (C) maazm7d and SLAB contributors. GPL-3.0."
            licenseFile.set(rootProject.file("LICENSE"))
            modules("java.sql", "java.naming", "java.net.http", "jdk.crypto.ec", "jdk.unsupported")

            linux {
                packageName = "slab"
                debMaintainer = "Cyph3r Kab4l"
                appCategory = "Utility"
                menuGroup = "Utility"
                iconFile.set(project.file("packaging/icons/slab-512.png"))
                shortcut = true
            }
            windows {
                packageName = "Slab"
                iconFile.set(project.file("packaging/icons/slab.ico"))
                menuGroup = "Slab"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "8f3c2a91-6b47-4d1e-9c80-2a7e5b14d6f0"
            }
        }
    }
}

tasks.register("printSlabVersion") {
    doLast { println(slabVersion) }
}

tasks.named<Jar>("jar") {
    manifest {
        attributes(
            "Implementation-Title" to "SLAB",
            "Implementation-Version" to slabVersion,
            "Implementation-Vendor" to "Cyph3r Kab4l",
            "Upstream-Commit" to upstreamCommit,
        )
    }
}
