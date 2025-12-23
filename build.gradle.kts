import vg.skye.shinkansen.prod.ProduceMapping
import vg.skye.shinkansen.prod.RemapJar
import vg.skye.shinkansen.prod.RemapManyJars

plugins {
    id("java")
    id("vg.skye.shinkansen") version "0.6-SNAPSHOT"
    id("com.gradleup.shadow") version "9.3.0"
}

group = "link.e4mc"
version = "5.6.0"

repositories {
    mavenCentral()
    maven { url = uri("https://maven.fabricmc.net/") }
    maven { url = uri("https://maven.neoforged.net/releases") }
    maven { url = uri("https://maven.is-quite.gay/") }
    maven { url = uri("https://repo.sleeping.town/") }
    flatDir { dir("libs") }
}


val mc = shinkansen.getMinecraft(property("minecraft_version")!! as String?)

val mappings by configurations.creating
val fapi by configurations.creating

tasks.register<RemapManyJars>("remapFapiIntermediary") {
    libraries.from(mc.minecraft)
    mappings.from(
        mc.vanilla.clientMappings,
        mc.vanilla.serverMappings,
        configurations.named("mappings")
    )
    inputJars.from(configurations.named("fapi"))
    sourceMapping = "intermediary"
    destMapping = "mojmap"

    outputDir = layout.buildDirectory.dir("remapped-from-intermediary")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")

    fapi("net.fabricmc.fabric-api:fabric-api:0.91.6+1.20.2")
    compileOnly(tasks.named<RemapManyJars>("remapFapiIntermediary").get().outputJars)
    compileOnly("net.fabricmc:sponge-mixin:0.16.5+mixin.0.8.7")

    compileOnly("net.fabricmc:fabric-loader:0.18.3")
    compileOnly("net.neoforged:forge:1.20.1-47.1.106:universal")
    compileOnly("net.neoforged:fmlloader:1.20.1-47.1.7")
    compileOnly("net.neoforged:fmlcore:1.20.1-47.1.7")
    compileOnly("net.neoforged:javafmllanguage:1.20.1-47.1.7")
    compileOnly("net.neoforged:neoforge:20.2.88:universal")

    implementation("io.netty.incubator:netty-incubator-codec-classes-quic:${property("quic_version")}") {
        exclude(group = "io.netty")
    }
    implementation("folk.sisby:kaleido-config:0.3.3+1.3.2")

    annotationProcessor("net.fabricmc:sponge-mixin:0.16.5+mixin.0.8.7")
    annotationProcessor("net.fabricmc:mapping-io:0.8.0")
    annotationProcessor("vg.skye:shinkansen-mixin-compile-extensions:1.0-SNAPSHOT")

    mappings("de.oceanlabs.mcp:mcp_config:${property("minecraft_version")}")
    mappings("net.fabricmc:intermediary:${property("minecraft_version")}:v2")
    mappings("net.fabricmc:yarn:${property("yarn_version")}:v2")
    compileOnly(files(mc.minecraft))
    mc.dependencies.forEach {
        if (!it.contains("jtracy")) {
            compileOnly(it)
        }
    }
}

tasks.compileJava {
    sourceCompatibility = "17"
    targetCompatibility = "17"

    mustRunAfter("produceMappings")
    options.compilerArgs.add("-AtinyMappingFile=${layout.buildDirectory.file("mappings.tiny").get().asFile.absolutePath}")
    options.compilerArgs.add("-ArefmapFrom=mojmap")
    options.compilerArgs.add("-ArefmapAlphaTarget=intermediary")
    options.compilerArgs.add("-ArefmapBetaTarget=virtual-srg")
    options.compilerArgs.add("-AoutRefMapFile=${layout.buildDirectory.file("refmap.json").get().asFile.absolutePath}")
}

tasks.jar {
    manifest {
        attributes(
            "MixinConfigs" to "e4mc_minecraft.forge.mixins.json"
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)

    filesMatching("META-INF/mods.toml") {
        expand("version" to project.version)
    }
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to project.version)
    }
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<RemapJar>("remapJarIntermediary") {
    libraries.from(mc.minecraft)
    mappings.from(
        mc.vanilla.clientMappings,
        mc.vanilla.serverMappings,
        configurations.named("mappings")
    )
    input.set(tasks.shadowJar.get().archiveFile)
    sourceMapping = "mojmap"
    destMapping = "intermediary"

    archiveClassifier = "intermediary"
}

tasks.register<RemapJar>("remapJarSrg") {
    libraries.from(mc.minecraft)
    mappings.from(
        mc.vanilla.clientMappings,
        mc.vanilla.serverMappings,
        configurations.named("mappings")
    )
    input.set(tasks.shadowJar.get().archiveFile)
    sourceMapping = "mojmap"
    destMapping = "virtual-srg"

    archiveClassifier = "srg"
}

tasks.register<ProduceMapping>("produceMappings") {
    mappings.from(
        mc.vanilla.clientMappings,
        mc.vanilla.serverMappings,
        configurations.named("mappings")
    )

    output = layout.buildDirectory.file("mappings.tiny")
}