plugins {
    java
    id("com.gradleup.shadow")
    id("com.modrinth.minotaur")
}

group = "io.github.lumine1909"
version = "2.5.1"

repositories {
    mavenCentral()
    gradlePluginPortal()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.william278.net/velocity") // Thank you william278!
}

dependencies {
    implementation(project(":common"))
    implementation(project(":paper"))
    implementation(project(":paper_26_4"))
    implementation(project(":velocity"))
    implementation(project(":velocity_4"))
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks {
    shadowJar {
        archiveBaseName.set("OfflineEncryptor")
        archiveVersion.set(version.toString())
        archiveClassifier.set("")
        mergeServiceFiles()

        duplicatesStrategy = DuplicatesStrategy.EXCLUDE

        subprojects.forEach { sub ->
            dependsOn(sub.tasks.jar)
            from(sub.tasks.jar.flatMap { it.archiveFile }.map { zipTree(it) })
        }
    }
    assemble {
        dependsOn(shadowJar)
    }
}

modrinth {
    token.set(project.findProperty("modrinthKey") as? String ?: "")
    projectId.set("offlineencryptor")
    versionNumber.set(version as String)
    versionName.set("OfflineEncryptor $version")
    versionType.set("release")
    uploadFile.set(tasks.shadowJar)
    loaders.addAll("bukkit", "paper", "purpur", "folia", "velocity")

    gameVersions.addAll(generateVersions("1.20", 5, 6))
    gameVersions.addAll(generateVersions("1.21", 0, 11))
    gameVersions.addAll(generateVersions("26.1", 0, 2))
    gameVersions.addAll(generateVersions("26.2", 0, 0))
    gameVersions.addAll(generateVersions("26.3", 0, 0))
    gameVersions.addAll(generateVersions("26.4", 0, 1))
}

fun generateVersions(mm: String, start: Int, end: Int): List<String> = (start..end).map { if (it == 0) mm else "$mm.$it" }

subprojects {
    apply(plugin = "java")

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.viaversion.com/everything")
        maven("https://maven.leafmc.one/snapshots")
        maven("https://repo.william278.net/velocity") // Thank you william278!
    }
    dependencies {
        implementation("io.github.lumine1909:reflexion:0.7.1")
        compileOnly("io.netty:netty-all:4.1.118.Final")
    }
    java {
        toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    }
}
