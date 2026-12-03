plugins {
    id("java")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("org.seleniumhq.selenium:selenium-java:4.51.0")
    implementation("com.codeborne:selenide:7.19.1")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testImplementation("io.rest-assured:rest-assured:6.0.1")
    testImplementation("tools.jackson.core:jackson-databind:3.2.3")
    implementation("com.typesafe:config:1.4.2")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<Test>("testReplay") {
    group = "verification"
    description = "Run tests with tag 'replay'"
    useJUnitPlatform {
        includeTags("replay")
    }
}

tasks.register<Test>("testFirstApi") {
    group = "verification"
    description = "Run tests with tag 'apiFirst'"
    useJUnitPlatform {
        includeTags("apiFirst")
    }
}

tasks.register<Test>("testSecondApi") {
    group = "verification"
    description = "Run tests with tag 'apiSecond'"
    useJUnitPlatform {
        includeTags("apiSecond")
    }
}

tasks.register<Test>("printTestRunOver") {
    group = "verification"
    dependsOn("test")
    doLast {
        println ("Test run is over")
    }
}