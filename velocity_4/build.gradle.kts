dependencies {
    compileOnly("it.unimi.dsi:fastutil:8.5.15")
    compileOnly("com.velocitypowered:velocity-api:4.3.2-SNAPSHOT")
    compileOnly("com.velocitypowered:velocity-proxy:4.3.2-SNAPSHOT")
    implementation(project(":common"))
    implementation(project(":velocity"))
    implementation(project(":compatibility"))
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}