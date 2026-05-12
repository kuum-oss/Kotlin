plugins {
    application
    id("io.ktor.plugin")
}

application {
    mainClass.set("com.example.taskplatform.notificationservice.ApplicationKt")
}

dependencies {
    implementation(project(":services:shared"))
    implementation("io.ktor:ktor-server-netty:3.0.3")
    implementation("io.ktor:ktor-server-call-logging:3.0.3")
    implementation("ch.qos.logback:logback-classic:1.5.15")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
}
