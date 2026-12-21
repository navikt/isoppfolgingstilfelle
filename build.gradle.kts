import com.adarshr.gradle.testlogger.theme.ThemeType
import org.jlleitschuh.gradle.ktlint.tasks.KtLintCheckTask

group = "no.nav.syfo"
version = "1.0.0"

val confluent = "8.4.0"
val flyway = "13.15.0"
val hikari = "7.1.0"
val jackson = "2.23.1"
val jacksonDatabindVersion = "3.3.1"
val jedis = "8.1.0"
val kafka = "4.4.0"
val ktor = "3.6.3"
val logback = "1.6.10"
val logstashEncoder = "9.0"
val mockk = "1.14.13"
val nimbusJoseJwt = "10.11.1"
val micrometerRegistry = "1.18.1"
val postgres = "42.7.15"
val postgresEmbedded = "2.2.3"
val postgresRuntimeVersion = "19.0.0"

plugins {
    kotlin("jvm") version "2.4.21"
    id("com.gradleup.shadow") version "8.3.8"
    id("org.jlleitschuh.gradle.ktlint") version "14.0.1"
    id("com.github.davidmc24.gradle.plugin.avro") version "1.9.1"
    id("com.adarshr.test-logger") version "4.0.0"
}

val githubUser: String by project
val githubPassword: String by project
repositories {
    mavenCentral()
    maven(url = "https://packages.confluent.io/maven/")
    maven(url = "https://jitpack.io")
}

configurations.all {
    exclude(group = "log4j")
    exclude(group = "org.apache.logging.log4j")
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation(kotlin("reflect"))

    implementation("io.ktor:ktor-server-auth-jwt:$ktor")
    implementation("io.ktor:ktor-server-content-negotiation:$ktor")
    implementation("io.ktor:ktor-server-call-id:$ktor")
    implementation("io.ktor:ktor-server-status-pages:$ktor")
    implementation("io.ktor:ktor-server-netty:$ktor")
    implementation("io.ktor:ktor-client-apache5:$ktor")
    implementation("io.ktor:ktor-client-cio:$ktor")
    implementation("io.ktor:ktor-client-content-negotiation:$ktor")
    implementation("io.ktor:ktor-serialization-jackson:$ktor")

    // Logging
    implementation("ch.qos.logback:logback-classic:$logback")
    implementation("net.logstash.logback:logstash-logback-encoder:$logstashEncoder")

    // Metrics and Prometheus
    implementation("io.ktor:ktor-server-metrics-micrometer:$ktor")
    implementation("io.micrometer:micrometer-registry-prometheus:$micrometerRegistry")

    // Cache
    implementation("redis.clients:jedis:$jedis")

    // (De-)serialization
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:$jackson")
    implementation("tools.jackson.core:jackson-databind:$jacksonDatabindVersion")

    // Database
    implementation("org.flywaydb:flyway-database-postgresql:$flyway")
    implementation("com.zaxxer:HikariCP:$hikari")
    implementation("org.postgresql:postgresql:$postgres")
    testImplementation("io.zonky.test:embedded-postgres:$postgresEmbedded")
    testImplementation(platform("io.zonky.test.postgres:embedded-postgres-binaries-bom:$postgresRuntimeVersion"))

    // JWT
    implementation("com.nimbusds:nimbus-jose-jwt:$nimbusJoseJwt")

    // Kafka
    implementation("io.confluent:kafka-avro-serializer:$confluent")
    constraints {
        implementation("com.google.guava:guava") {
            version {
                require("33.8.0-jre")
            }
        }
    }
    implementation("org.apache.kafka:kafka_2.13:$kafka")
    constraints {
        implementation("at.yawk.lz4:lz4-java") {
            version {
                require("1.11.4")
            }
        }
    }

    testImplementation("com.nimbusds:nimbus-jose-jwt:$nimbusJoseJwt")
    testImplementation("io.ktor:ktor-server-test-host:$ktor")
    testImplementation("io.ktor:ktor-client-mock:$ktor")
    testImplementation("io.mockk:mockk:$mockk")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(21)
}

tasks {
    jar {
        manifest.attributes["Main-Class"] = "no.nav.syfo.AppKt"
    }

    create("printVersion") {
        doLast {
            println(project.version)
        }
    }

    shadowJar {
        mergeServiceFiles()
        archiveBaseName.set("app")
        archiveClassifier.set("")
        archiveVersion.set("")
    }

    test {
        useJUnitPlatform()
        testlogger {
            theme = ThemeType.STANDARD_PARALLEL
            showFullStackTraces = true
            showPassed = false
        }
    }

    compileKotlin {
        dependsOn(":generateAvroJava")
    }

    withType<KtLintCheckTask> {
        dependsOn(":generateTestAvroJava")
    }
}
