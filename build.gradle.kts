plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.os.detector)
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.versions)
}

ktlint {
    version.set("1.8.0")
}

// overriding compiling for ktlint. this will not affect other building tasks
configurations.named("ktlint") {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin" && requested.name == "kotlin-compiler-embeddable") {
            useVersion("2.3.21")
        }
    }
}

version = "0.0.0-SNAPSHOT"

dependencies {
    // spring-boot
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.aspectj)
    implementation(libs.spring.boot.starter.r2dbc)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.webflux)
    implementation(libs.spring.boot.starter.oauth2.resource.server)

    // jetbrains-exposed
    implementation(libs.exposed.core)
    implementation(libs.exposed.java.time)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.exposed.r2dbc)

    // misc third party dependencies
    implementation(libs.kotlin.logging)
    implementation(libs.kotlin.stdlib.jdk8)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.core.jvm)
    implementation(libs.kotlinx.coroutines.reactive)
    implementation(libs.kotlinx.coroutines.reactor)
    implementation(libs.springdoc.openapi.starter.webflux.ui)

    // internal project dependencies
    implementation(libs.jactor.rises.shared)

    // runtime dependencies
    runtimeOnly(libs.flywayPostgres)
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.r2dbc.postgresql)
    runtimeOnly(libs.spring.boot.flyway)

    if (osdetector.os == "osx") {
        runtimeOnly("io.netty:netty-resolver-dns-native-macos::${osdetector.classifier}")
    }

    // test implementations
    testImplementation(libs.assertk)
    testImplementation(libs.junit.platform.launcher)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.kotlinx.coroutines.test.jvm)
    testImplementation(libs.springmockk)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.webflux.test)
    testImplementation(libs.zonky)
    testImplementation(libs.zonky.postgres)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.jvm.get().toInt())
    }

    withSourcesJar()
}

tasks {
    register("printVersion") {
        description = "Prints the version of jactor-persistence"
        doLast { println(project.version) }
    }

    val ktlintFormatAndCheck = register("ktlintFormatAndCheck") {
        description = "Run ktlintFormat and ktlintCheck before testing (and commit)"
        dependsOn("ktlintFormat")
        doLast {
            ProcessBuilder("${project.rootDir}/gradlew", "ktlintCheck")
                .directory(project.rootDir).inheritIO()
                .start().waitFor() // venter på at prosessen skal fullføre før vi går videre til testene
        }
    }

    matching { it.name.startsWith("runKtlintCheck") }.configureEach {
        mustRunAfter(project.tasks.matching { it.name.startsWith("runKtlintFormat") })
    }

    test {
        useJUnitPlatform()

        systemProperty("junit.platform.launcher.interceptors.enabled", "true")
        jvmArgs("--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED")
        exclude("**/RunCucumberTest*")
        dependsOn(ktlintFormatAndCheck)

        testLogging {
            events("passed", "skipped", "failed")
            showStandardStreams = true
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}
