plugins {
    id("io.papermc.paperweight.userdev")
}

dependencies {
    paperweight.paperDevBundle("26.4.build.+")
    implementation(project(":common"))
    implementation(project(":paper"))
    implementation(project(":compatibility"))
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}