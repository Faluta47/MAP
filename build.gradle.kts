plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "ro.ubb.map"
version = "1.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

javafx {
    version = "21.0.5"
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    implementation("org.postgresql:postgresql:42.7.7")
    testImplementation(platform("org.junit:junit-bom:5.10.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("ro.ubb.map.retea.StartApplication")
    mainModule.set("ro.ubb.map.retea")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
}

// the console interface of the previous labs: ./gradlew runConsole
tasks.register<JavaExec>("runConsole") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("ro.ubb.map.retea.Main")
    standardInput = System.`in`
}
