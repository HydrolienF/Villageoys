// settings can be edited in gradle.properties.

plugins {
    id("java")
    id("io.github.goooler.shadow") version "8.1.8"
    // id("io.papermc.paperweight.userdev") version "1.5.11"
    `maven-publish` // Add ./gradlew publishToMavenLocal
    id("xyz.jpenilla.run-paper") version "2.3.1"
}

// cf gradle.properties
val mainMinecraftVersion: String by project
val supportedMinecraftVersions: String by project

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
    maven("https://repo.aikar.co/content/groups/aikar/")
}

dependencies {
    // compileOnly("io.papermc.paper:paper-api:$mainMinecraftVersion-R0.1-SNAPSHOT")
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    implementation("org.bstats:bstats-bukkit:3.1.0")
    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
    // paperweight.foliaDevBundle("${project.ext.mainMinecraftVersion}-R0.1-SNAPSHOT")
    // compileOnly("com.github.TownyAdvanced:Towny:0.99.6.0")
    // compileOnly("io.github.townyadvanced.commentedconfiguration:CommentedConfiguration:1.0.0")
    // compileOnly("com.github.MilkBowl:VaultAPI:1.7")
    // compileOnly("com.github.HydrolienF:FlagsH:3.0.3") //TODO later
}

// java {
  // Configure the java toolchain. This allows gradle to auto-provision JDK 17 on systems that only have JDK 8 installed for example.
//   toolchain.languageVersion.set(JavaLanguageVersion.of(17))
// }

tasks {
    assemble {
        // dependsOn(reobfJar)
        dependsOn(shadowJar)
    }
    shadowJar {
        relocate("org.bstats","${project.group}.bstats")
        relocate("co.aikar.commands","${project.group}.acf")
        // archiveFileName.set("${project.name}-${project.version}.jar")
    }
    compileJava {
        options.release.set(21) // See https://openjdk.java.net/jeps/247 for more information.
    }
    processResources {
        val props = mapOf(
            "name" to project.name,
            "version" to project.version,
            "description" to project.description,
            "apiVersion" to project.extra["mcApiVersion"],
            "group" to project.group
        )
        inputs.properties(props)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    runServer {
        // downloadPlugins {
        //     github("TownyAdvanced", "Towny", "$townyVersion", "towny-$townyVersion.jar") // we can't use the latest release because it's inside a zip.
        // }
        // Configure the Minecraft version for our task.
        // This is the only required configuration besides applying the plugin.
        // Your plugin's jar (or shadowJar if present) will be used automatically.
        minecraftVersion(mainMinecraftVersion)
    }
}

publishing {
    publications.create<MavenPublication>("maven") {
        from(components["java"])
    }
}