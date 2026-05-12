plugins {
    application
    id("io.ktor.plugin")
}

application {
    mainClass.set("com.example.taskplatform.workerservice.ApplicationKt")
}

dependencies {
    implementation(project(":services:shared"))
    implementation("io.ktor:ktor-server-netty:3.0.3")
    implementation("io.ktor:ktor-server-call-logging:3.0.3")
    implementation("io.ktor:ktor-server-content-negotiation:3.0.3")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.0.3")
    implementation("org.apache.kafka:kafka-clients:3.9.0")
    implementation("io.lettuce:lettuce-core:6.5.2.RELEASE")
    implementation("ch.qos.logback:logback-classic:1.5.15")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
}
