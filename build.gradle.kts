plugins {
    kotlin("jvm") version "2.2.20"
    id("io.ktor.plugin") version "3.3.1"
}

group = "com.storyteller_f"
version = "1.0-SNAPSHOT"

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.bundles.exposed)
//    implementation(libs.postgresql)
    implementation("io.r2dbc:r2dbc-h2:1.0.0.RELEASE")
    implementation("io.ktor:ktor-server-core:3.3.1")
    implementation("io.ktor:ktor-server-netty:3.3.1")
    implementation("org.slf4j:slf4j-simple:2.0.17")
}

application {
    mainClass.set("com.storyteller_f.MainKt")
}