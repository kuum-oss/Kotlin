plugins {
    `java-library`
    kotlin("jvm")
    kotlin("plugin.serialization")
}

dependencies {
    api("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
    api("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
    api("io.ktor:ktor-server-core:3.0.3")
    api("io.ktor:ktor-server-content-negotiation:3.0.3")
    api("io.ktor:ktor-serialization-kotlinx-json:3.0.3")
    api("io.opentelemetry:opentelemetry-api:1.46.0")
    api("io.micrometer:micrometer-registry-prometheus:1.14.2")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("io.kotest:kotest-runner-junit5:5.9.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}
