plugins {
    application
}

group = "ru.yandex.practicum.wordle"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
application {
    mainClass.set("ru.yandex.practicum.wordle.Wordle")
}

tasks.run {
    standardInput = System.`in`
}
