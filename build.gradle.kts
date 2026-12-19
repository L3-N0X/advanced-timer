import net.fabricmc.loom.api.LoomGradleExtensionAPI
import org.gradle.kotlin.dsl.getByType

plugins {
    id("idea")
    id("fabric-loom") version "1.19-SNAPSHOT" apply false
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
    id("maven-publish")
    id("me.modmuss50.mod-publish-plugin") version "1.1.0"
    id("org.jetbrains.kotlin.jvm") version "2.4.20"
    id("com.google.devtools.ksp") version "2.3.6"
    id("dev.kikugie.fletching-table.fabric") version "0.1.0-alpha.23" apply false
    id("dev.kikugie.fletching-table.neoforge") version "0.1.0-alpha.23" apply false
}

val modVersion: String = providers.gradleProperty("mod_version").get()
val mavenGroup: String = providers.gradleProperty("maven_group").get()

version = modVersion
group = mavenGroup

// val isFabric = stonecutter.current.project.endsWith("-fabric")
// val isNeoForge = stonecutter.current.project.endsWith("-neoforge")
// val mcVersion = stonecutter.current.version
val isFabric = project.name.endsWith("-fabric")
val isNeoForge = project.name.endsWith("-neoforge")
val mcVersion = stonecutter.current.version  // This one is fine, version is global state

val loader = when {
    isFabric -> "fabric"
    isNeoForge -> "neoforge"
    else -> error("Unknown loader for project ${project.name}")
}

println("[${project.rootDir}] ${project.version} - Minecraft Version is $mcVersion ($loader)")

stonecutter {
    constants.match(loader, "fabric", "neoforge")
}

base {
    archivesName.set("${rootProject.name}-$mcVersion-$loader")
}

sourceSets {
    main {
        if (isFabric) {
        	kotlin.srcDir(rootProject.file("src/fabric/kotlin"))
        	resources.srcDir(rootProject.file("src/fabric/resources"))
        } else
        if (isNeoForge) {
            kotlin.srcDir(rootProject.file("src/neoforge/kotlin"))
            resources.srcDir(rootProject.file("src/neoforge/resources"))
        }
    }
}

if (isFabric) {
    apply(
        plugin = if (mcVersion == "1.21.11") {
            "fabric-loom"
        } else {
            "net.fabricmc.fabric-loom"
        }
    )
    apply(plugin = "dev.kikugie.fletching-table.fabric")
} else if (isNeoForge) {
    apply(plugin = "net.neoforged.moddev")
}

data class FabricVersionSet(
    val loader: String,
    val fabricApi: String,
    val fabricKotlin: String,
    val yacl: String,
    val modmenu: String
)

val fabricVersions = when (mcVersion) {
    "1.21.11" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.141.3+1.21.11",
        fabricKotlin = "1.14.1+kotlin.2.4.20",
        yacl = "3.8.1+1.21.11",
        modmenu = "17.0.0"
    )

    "26.1.2" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.146.1+26.1.2",
        fabricKotlin = "1.14.1+kotlin.2.4.20",
        yacl = "3.9.3+26.1",
        modmenu = "18.0.0-alpha.8"
    )

    "26.2" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.152.1+26.2",
        fabricKotlin = "1.14.1+kotlin.2.4.20",
        yacl = "3.9.4+26.2",
        modmenu = "20.0.0-beta.2"
    )

    "26.3" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.169.0+26.3",
        fabricKotlin = "1.14.1+kotlin.2.4.20",
        yacl = "3.9.12+26.3",
        modmenu = "21.0.3"
    )

    // Fabric API for 26.4 requires Fabric Loader >=0.20.0.
    "26.4" -> FabricVersionSet(
        loader = "0.20.1",
        fabricApi = "0.169.3+26.4",
        fabricKotlin = "1.14.1+kotlin.2.4.20",
        yacl = "3.9.12+26.4",
        modmenu = "22.0.0-rc.1"
    )

    // YACL has no 26.4.1 build; its 26.4 build declares minecraft ~26.4 and works here.
    "26.4.1" -> FabricVersionSet(
        loader = "0.20.1",
        fabricApi = "0.170.0+26.4.1",
        fabricKotlin = "1.14.1+kotlin.2.4.20",
        yacl = "3.9.12+26.4",
        modmenu = "22.0.0-rc.3"
    )

    else -> error("No Fabric versions configured for $mcVersion")
}

data class NeoForgeVersionSet(
    val yacl: String,
    val kotlinforforge: String,
    val neoforgeVersion: String,
    val neoforgeVersionRange: String,
    val minecraftVersionRange: String,
    val yaclVersionRange: String
)

val neoforgeVersions = when (mcVersion) {
    "1.21.11" -> NeoForgeVersionSet(
        yacl = "3.8.1+1.21.11",
        kotlinforforge = "6.2.0",
        neoforgeVersion = "21.11.42",
        neoforgeVersionRange = "[21.11,)",
        minecraftVersionRange = "[1.21.11,)",
        yaclVersionRange = "[3.8.1,)"
    )

    "26.1.2" -> NeoForgeVersionSet(
        yacl = "3.9.3+26.1",
        kotlinforforge = "6.2.0",
        neoforgeVersion = "26.1.2.29-beta",
        neoforgeVersionRange = "[26.1,)",
        minecraftVersionRange = "[26.1,)",
        yaclVersionRange = "[3.9.2,)"
    )

    "26.2" -> NeoForgeVersionSet(
        yacl = "3.9.4+26.2",
        kotlinforforge = "6.4.0",
        neoforgeVersion = "26.2.0.90",
        neoforgeVersionRange = "[26.2,)",
        minecraftVersionRange = "[26.2,)",
        yaclVersionRange = "[3.9.4,)"
    )

    "26.3" -> NeoForgeVersionSet(
        yacl = "3.9.12+26.3",
        kotlinforforge = "6.6.0",
        neoforgeVersion = "26.3.0.119",
        neoforgeVersionRange = "[26.3.0.119,)",
        minecraftVersionRange = "[26.3,)",
        yaclVersionRange = "[3.9.12,)"
    )

    // NeoForge 26.4 is beta-only so far.
    "26.4" -> NeoForgeVersionSet(
        yacl = "3.9.12+26.4",
        kotlinforforge = "6.6.0",
        neoforgeVersion = "26.4.0.9-beta",
        neoforgeVersionRange = "[26.4.0.9-beta,)",
        minecraftVersionRange = "[26.4,)",
        yaclVersionRange = "[3.9.12,)"
    )

    // YACL's 26.4 NeoForge build declares minecraft [26.4,26.5), so it covers 26.4.1.
    "26.4.1" -> NeoForgeVersionSet(
        yacl = "3.9.12+26.4",
        kotlinforforge = "6.6.0",
        neoforgeVersion = "26.4.1.3-beta",
        neoforgeVersionRange = "[26.4.1.3-beta,)",
        minecraftVersionRange = "[26.4.1,)",
        yaclVersionRange = "[3.9.12,)"
    )

    else -> error("No NeoForge versions configured for $mcVersion")
}

repositories {
    maven {
        name = "Xander Maven"
        url = uri("https://maven.isxander.dev/releases")
    }
    maven {
        name = "TerraformersMC Maven"
        url = uri("https://maven.terraformersmc.com/releases")
    }
    maven {
        name = "Kotlin for Forge"
        url = uri("https://thedarkcolour.github.io/KotlinForForge/")
    }
}

if (isFabric) {
    configure<net.fabricmc.loom.api.LoomGradleExtensionAPI> {
        mods {
            create("advanced-timer") {
                sourceSet(sourceSets.main.get())
            }
        }
    }
} else if (isNeoForge) {
    configure<net.neoforged.moddevgradle.dsl.NeoForgeExtension> {
        version = neoforgeVersions.neoforgeVersion
        runs {
            create("client") {
                client()
            }
        }
        mods {
            create("advanced_timer") {
                sourceSet(sourceSets.main.get())
            }
        }
    }
}

// Kotlin for Forge caps its supported Minecraft range; for versions newer than the
// latest KFF release we repackage kffmod with the upper bound removed. This only fixes the
// dev environment - players still run the real KFF, which refuses to load on these versions,
// so publishing is skipped for them (see `publishMods` below).
// KFF 6.6.0 covers [1.21.9,26.5), so no version needs this right now - add one here when
// a new Minecraft version outruns KFF.
val kffPatchedVersions = setOf<String>()
val kffNeedsPatch = isNeoForge && mcVersion in kffPatchedVersions

val patchedKff = configurations.create("patchedKff")

val unzipKff = tasks.register<Copy>("unzipKff") {
    val jarFile = provider { patchedKff.files.firstOrNull() }
    dependsOn(patchedKff)
    
    from(provider { jarFile.get()?.let { zipTree(it) } ?: files() })
    into(layout.buildDirectory.dir("tmp/unzipKff"))
    
    doLast {
        val tomlFile = layout.buildDirectory.file("tmp/unzipKff/META-INF/neoforge.mods.toml").get().asFile
        if (tomlFile.exists()) {
            var content = tomlFile.readText()
            content = content.replace(Regex("""versionRange="\[1\.21\.9,[^)\]]*\)""""), "versionRange=\"[1.21.9,)\"")
            tomlFile.writeText(content)
        }
    }
}

val patchKotlinForForge = tasks.register<Zip>("patchKotlinForForge") {
    dependsOn(unzipKff)
    from(layout.buildDirectory.dir("tmp/unzipKff"))
    archiveFileName.set("kffmod-neoforge-patched.jar")
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
}

dependencies {
    if (kffNeedsPatch) {
        "patchedKff"("thedarkcolour:kffmod-neoforge:${neoforgeVersions.kotlinforforge}")
    }
    if (isFabric) {
        add("minecraft", "com.mojang:minecraft:$mcVersion")

        if (mcVersion == "1.21.11") {
            add("mappings", project.extensions.getByType<LoomGradleExtensionAPI>().officialMojangMappings())

            add("modImplementation", "net.fabricmc:fabric-loader:${fabricVersions.loader}")
            add("modImplementation", "net.fabricmc.fabric-api:fabric-api:${fabricVersions.fabricApi}")
            add("modImplementation", "net.fabricmc:fabric-language-kotlin:${fabricVersions.fabricKotlin}")
            add("modImplementation", "dev.isxander:yet-another-config-lib:${fabricVersions.yacl}-fabric")
            add("modImplementation", "com.terraformersmc:modmenu:${fabricVersions.modmenu}")
        } else {
            add("implementation", "net.fabricmc:fabric-loader:${fabricVersions.loader}")
            add("implementation", "net.fabricmc.fabric-api:fabric-api:${fabricVersions.fabricApi}")
            add("implementation", "net.fabricmc:fabric-language-kotlin:${fabricVersions.fabricKotlin}")
            add("implementation", "dev.isxander:yet-another-config-lib:${fabricVersions.yacl}-fabric")
            add("implementation", "com.terraformersmc:modmenu:${fabricVersions.modmenu}")
        }
    } else if (isNeoForge) {
        "implementation"("dev.isxander:yet-another-config-lib:${neoforgeVersions.yacl}-neoforge")
        if (kffNeedsPatch) {
            val kff = dependencies.create("thedarkcolour:kotlinforforge-neoforge:${neoforgeVersions.kotlinforforge}") as ModuleDependency
            kff.exclude(mapOf("group" to "thedarkcolour", "module" to "kffmod-neoforge"))
            "implementation"(kff)
            "implementation"(files(patchKotlinForForge.map { it.archiveFile.get() }))
        } else {
            "implementation"("thedarkcolour:kotlinforforge-neoforge:${neoforgeVersions.kotlinforforge}")
        }
    }
}

val minecraftDependency = when {
    mcVersion == "1.21.11" -> ">=1.21.11 <1.22"
    mcVersion.startsWith("26.1") -> ">=26.1 <26.2"
    mcVersion.startsWith("26.2") -> ">=26.2 <26.3"
    mcVersion.startsWith("26.3") -> ">=26.3 <26.4"
    mcVersion == "26.4.1" -> ">=26.4.1 <26.5"
    mcVersion.startsWith("26.4") -> ">=26.4 <26.5"
    else -> error("No minecraft dependency range configured for $mcVersion")
}

tasks.withType<ProcessResources>().configureEach {
    inputs.property("version", project.version)
    inputs.property("minecraft_dependency", minecraftDependency)

    if (isFabric) {
        inputs.property("loader_version", fabricVersions.loader)
        filesMatching("fabric.mod.json") {
            expand(
                "version" to project.version,
                "minecraft_dependency" to minecraftDependency,
                "loader_version" to fabricVersions.loader
            )
        }
    } else if (isNeoForge) {
        inputs.property("neoforge_version_range", neoforgeVersions.neoforgeVersionRange)
        inputs.property("minecraft_version_range", neoforgeVersions.minecraftVersionRange)
        inputs.property("yacl_version_range", neoforgeVersions.yaclVersionRange)
        inputs.property("kotlinforforge_version", neoforgeVersions.kotlinforforge)
        filesMatching("META-INF/neoforge.mods.toml") {
            expand(
                "version" to project.version,
                "neoforge_version_range" to neoforgeVersions.neoforgeVersionRange,
                "minecraft_version_range" to neoforgeVersions.minecraftVersionRange,
                "yacl_version_range" to neoforgeVersions.yaclVersionRange,
                "kotlinforforge_version" to neoforgeVersions.kotlinforforge
            )
        }
    }
}

val javaVersion = when {
    mcVersion == "1.21.11" -> JavaVersion.VERSION_21
    mcVersion.startsWith("26.") -> JavaVersion.VERSION_25
    else -> error("No Java version configured for $mcVersion")
}

val kotlinJvmTarget = when {
    mcVersion == "1.21.11" -> org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
    mcVersion.startsWith("26.") -> org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25
    else -> error("No Kotlin JVM target configured for $mcVersion")
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(
        when {
            mcVersion == "1.21.11" -> 21
            mcVersion.startsWith("26.") -> 25
            else -> error("No Java release configured for $mcVersion")
        }
    )
}

kotlin {
    compilerOptions {
        jvmTarget.set(kotlinJvmTarget)
    }
}


java {
    withSourcesJar()
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion
}

tasks.named<Jar>("jar").configure {
    inputs.property("projectName", project.name)
    from("LICENSE") {
        rename { "${it}_${project.name}" }
    }
}

publishMods {
    // `DRY_RUN=1 ./gradlew publishMods` builds and validates everything without uploading
    dryRun.set(providers.environmentVariable("DRY_RUN").isPresent)

    // 1. Set the release file based on the active loader
    if (isFabric) {
        if (mcVersion == "1.21.11") {
            file.set(tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar").get().archiveFile)
        } else {
            file.set(tasks.named<Jar>("jar").get().archiveFile)
        }
        modLoaders.add("fabric")
    } else if (isNeoForge) {
        file.set(tasks.named<Jar>("jar").get().archiveFile)
        modLoaders.add("neoforge")
    }

    // 2. Read the changelog file from your root project folder
    val changelogFile = rootProject.file("CHANGELOG.md")
    if (changelogFile.exists()) {
        changelog.set(changelogFile.readText())
    } else {
        changelog.set("No changelog provided for this release.")
    }

    // Set release type (STABLE, BETA, or ALPHA)
    type.set(me.modmuss50.mpp.ReleaseType.STABLE)

    displayName.set("mc$mcVersion-$modVersion-$loader")

    // Optional comma-separated allow-list of Minecraft versions to publish, e.g.
    // `PUBLISH_MC_VERSIONS=26.2,26.3 ./gradlew publishMods`. Unset or blank publishes every version.
    val publishFilter = providers.environmentVariable("PUBLISH_MC_VERSIONS").orNull
        ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }.orEmpty()
    // While KFF needs patching, the jar can't load in a real NeoForge install - don't upload it.
    val shouldPublish = !kffNeedsPatch && (publishFilter.isEmpty() || mcVersion in publishFilter)

    // 3. Modrinth Configuration
    val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN")
    if (modrinthToken.isPresent && shouldPublish) {
        modrinth {
            accessToken.set(modrinthToken)
            projectId.set("Lgo2vvWd") // Replace with your actual project ID
            minecraftVersions.add(mcVersion)

            // Adapt dependencies based on the loader
            if (isFabric) {
                requires("fabric-api", "fabric-language-kotlin", "yacl")
                optional("modmenu")
            } else if (isNeoForge) {
                requires("kotlin-for-forge", "yacl")
            }
        }
    }

    // 4. CurseForge Configuration (Optional, if you also want to publish there)
    val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    if (curseforgeToken.isPresent && shouldPublish) {
        curseforge {
            accessToken.set(curseforgeToken)
            projectId.set("YOUR_CURSEFORGE_ID_HERE")
            minecraftVersions.add(mcVersion)

            if (isFabric) {
                requires("fabric-api")
                requires("yacl")
            } else if (isNeoForge) {
                requires("yacl")
            }
        }
    }
}
