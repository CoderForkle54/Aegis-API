plugins {
    kotlin("jvm") version "2.0.21"
    `maven-publish`
}

dependencies {
    implementation(kotlin("stdlib"))
    compileOnly("net.neoforged:neoforge:21.1.0")            // adapt per loader
    compileOnly("software.bernie.geckolib:geckolib-neoforge:4.5.6") // optional animated entities
}

kotlin { jvmToolchain(21) }
