import org.gradle.api.publish.maven.MavenPublication

plugins {
    `java-library`
    `maven-publish`
    idea
    id("net.neoforged.moddev") version "2.0.152"
    id("com.gradleup.shadow") version "9.4.1"
}

version = property("mod_version")!!
group = property("mod_group_id")!!

repositories {
    mavenLocal()
}

dependencies {
    implementation(files("libs/LoginTo-4.2.2.jar"))
    implementation("org.yaml:snakeyaml:2.2")
    implementation("org.xerial:sqlite-jdbc:3.51.0.0")
    implementation("com.mysql:mysql-connector-j:8.2.0")
    implementation("net.kyori:adventure-platform-neoforge:7.3.0")
}

base {
    archivesName.set(property("mod_id").toString())
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks {
    jar { enabled = false }

    shadowJar {

        isZip64 = true
        archiveBaseName.set("NeoLoginTo")
        archiveVersion.set(project.property("mod_version").toString())
        archiveClassifier.set("")

        relocate("org.yaml", "com.github.yager400.neologinto.libs.yaml")
        relocate("com.mysql", "com.github.yager400.neologinto.libs.mysql")
        relocate("net.kyori", "com.github.yager400.neologinto.libs.kyori")

        include("com/github/yager400/**")
        include("org/sqlite/**")
        include("com/mysql/**")
        include("org/yaml/**")
        include("net/kyori/**")
        include("neoforge-config.yml")
        include("neoforge-messages.yml")
        include("webhooks.yml")
        include("META-INF/neoforge.mods.toml")
        include("neologinto.mixins.json")
    }
}

neoForge {
    version = property("neo_version").toString()

    parchment {
        mappingsVersion = property("parchment_mappings_version").toString()
        minecraftVersion = property("parchment_minecraft_version").toString()
    }

    runs {
        create("server") {
            type = "server"

            programArgument("--nogui")
        }
    }

    mods {
        create(property("mod_id").toString()) {
            sourceSet(sourceSets.main.get())
        }
    }
}

tasks.named<JavaExec>("runServer") {
    standardInput = System.`in`
}

sourceSets {
    main {
        resources {
            srcDir("src/generated/resources")
        }
    }
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {

    val replaceProperties = mapOf(
        "minecraft_version" to project.property("minecraft_version").toString(),
        "minecraft_version_range" to project.property("minecraft_version_range").toString(),
        "neo_version" to project.property("neo_version").toString(),
        "neo_version_range" to project.property("neo_version_range").toString(),
        "loader_version_range" to project.property("loader_version_range").toString(),
        "mod_id" to project.property("mod_id").toString(),
        "mod_name" to project.property("mod_name").toString(),
        "mod_license" to project.property("mod_license").toString(),
        "mod_version" to project.property("mod_version").toString(),
        "mod_authors" to project.property("mod_authors").toString(),
        "mod_description" to project.property("mod_description").toString()
    )

    inputs.properties(replaceProperties)

    filesMatching("**/*.toml") {
        expand(replaceProperties)
    }

    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}

sourceSets {
    main {
        resources {
            srcDir(generateModMetadata)
        }
    }
}

neoForge.ideSyncTask(generateModMetadata)

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }

    repositories {
        maven {
            url = uri("${project.projectDir}/repo")
        }
    }
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}