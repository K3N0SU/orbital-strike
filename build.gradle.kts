plugins {
    java
}

group = "dev.k3n0su"
version = "1.0.0"
description = "Orbital strike cannon with 30 payloads"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")

    testImplementation("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
    options.compilerArgs.addAll(listOf("-Xlint:deprecation,unchecked"))
}

tasks.processResources {
    filteringCharset = "UTF-8"
    val values = mapOf("version" to project.version.toString())
    inputs.properties(values)
    filesMatching("plugin.yml") {
        expand(values)
    }
}

tasks.jar {
    archiveBaseName.set("CustomOrbital")
    archiveClassifier.set("")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<Copy>("dist") {
    dependsOn(tasks.jar)
    from(tasks.jar.flatMap { it.archiveFile })
    into(layout.projectDirectory.dir("dist"))
    rename { "CustomOrbital-${project.version}.jar" }
}
