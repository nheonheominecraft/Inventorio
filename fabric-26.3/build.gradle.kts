import org.gradle.api.tasks.compile.JavaCompile

plugins {
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
    kotlin("jvm") version "2.5.0"
}

repositories {
    maven("https://maven.shedaniel.me/")
    maven("https://maven.terraformersmc.com/releases/")
    maven("https://api.modrinth.com/maven")
    maven("https://maven.fallenbreath.me/releases")
    maven("https://jitpack.io")
}

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get())
}

group = providers.gradleProperty("maven_group").get()
version = providers.gradleProperty("mod_version").get()

loom {
    mods {
        create("inventorio") {
            sourceSet(sourceSets.main.get())
        }
    }
}

sourceSets {
    main {
        java.setSrcDirs(
            listOf(
                "../src/main/java",
                "../versions/1.21.1-fabric/src/main/java",
            ),
        )
        resources.setSrcDirs(
            listOf(
                "../src/main/resources",
                "src/main/resources",
            ),
        )
    }
}

kotlin {
    jvmToolchain(25)
    sourceSets.named("main") {
        kotlin.srcDirs(
            "../src/main/kotlin",
            "../versions/1.21.1-fabric/src/main/kotlin",
        )
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")

    implementation("me.shedaniel.cloth:cloth-config-fabric:${property("cloth_version")}")
    compileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}")
    compileOnly("maven.modrinth:clumps:${property("clumps_version")}")
    compileOnly("maven.modrinth:XaT8sLP6:${property("trinkets_version")}")

    include(
        implementation(
            "com.github.Fallen-Breath.conditional-mixin:conditional-mixin-fabric:v0.6.5",
        )!!,
    )
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(25)
    options.encoding = "UTF-8"
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    withSourcesJar()
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }

    // 26.3 uses the 97.1 resource-pack format and requires min_format/max_format.
    // The legacy shared pack.mcmeta is kept for 1.20.x–1.21.x builds, so replace
    // its old placeholder-based metadata only in this isolated 26.3 build.
    doLast {
        destinationDir.resolve("pack.mcmeta").writeText(
            """
            {
              "pack": {
                "description": "Resources for Inventorio",
                "min_format": [97, 1],
                "max_format": [97, 1]
              }
            }
            """.trimIndent() + "\n",
        )
    }
}
