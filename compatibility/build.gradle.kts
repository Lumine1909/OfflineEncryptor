dependencies {
    implementation(project(":common"))
    compileOnly("com.viaversion:viaversion-api:5.12.2")
    compileOnly("cn.dreeam.leaf:leaf-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly(files("libs/FastLoginBukkit.jar"))
    compileOnly(files("libs/AuthMe-6.0.0-Paper.jar"))
    val velocityApi = "com.velocitypowered:velocity-api:3.6.0-SNAPSHOT"
    compileOnly(velocityApi)
    compileOnly("com.velocitypowered:velocity-proxy:3.6.0-SNAPSHOT")

    testImplementation(velocityApi)
    testImplementation("io.netty:netty-transport:4.1.118.Final")
}

testing.suites.named<JvmTestSuite>("test") {
    useJUnitJupiter("6.0.3")
}
