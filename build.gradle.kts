import org.jreleaser.model.Active
import java.time.Year

plugins {
    id("java-library")
    kotlin("jvm") version "2.1.0"
    id("org.jreleaser") version "1.24.0"
    id("org.jetbrains.dokka") version "2.2.0"
    id("org.jetbrains.dokka-javadoc") version "2.2.0"
    id("signing")
    id("maven-publish")
}

group = "cn.srclink"
version = "0.0.1"

repositories {
    maven(url = "https://mirrors.cloud.tencent.com/nexus/repository/maven-public/")
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation("org.slf4j:slf4j-api:2.0.17")
    runtimeOnly("org.jetbrains:annotations:24.0.0")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation(kotlin("stdlib-jdk8"))
}

java {
    withJavadocJar()
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = project.name
            from(components["java"])
            pom {
                name = "Config API"
                description =
                    "srclink Config API, a universal config management API tools."
                url = "https://gitee.com/srclink/config-api"
                licenses {
                    license {
                        name = "GNU Lesser General Public License v3.0"
                        url = "https://www.gnu.org/licenses/lgpl-3.0.txt"
                    }
                }
                developers {
                    developer {
                        id = "srclink"
                        name = "srclink"
                        email = "admin@srclink.cn"
                    }
                }
                scm {
                    connection = "scm:git:https://gitee.com/srclink/config-api.git"
                    developerConnection = "scm:git:git://git@gitee.com:srclink/config-api.git"
                    url = "https://gitee.com/srclink/config-api"
                }
            }
        }
    }
    repositories {
        maven {
            url = uri(layout.buildDirectory.dir("staging-deploy"))
        }
    }
}

signing {
    val signingKeyId = System.getenv("SIGNING_KEY_ID")
    val signingKey = System.getenv("SIGNING_KEY")
    val signingPassword = System.getenv("SIGNING_KEY_PASSWORD")
    if (!signingKey.isNullOrBlank()) {
        if (!signingKeyId.isNullOrBlank()) {
            useInMemoryPgpKeys(signingKeyId, signingKey, signingPassword.orEmpty())
        } else {
            useInMemoryPgpKeys(signingKey, signingPassword.orEmpty())
        }
    } else {
        useGpgCmd()
    }
    sign(publishing.publications["mavenJava"])
}

jreleaser {
    signing {
        active = Active.ALWAYS
        armored = true
    }
    deploy {
        maven {
            mavenCentral {
                create("sonatype") {
                    active = Active.ALWAYS
                    url = "https://central.sonatype.com/api/v1/publisher"
                    stagingRepository(
                        layout.buildDirectory.dir("staging-deploy")
                            .get()
                            .asFile
                            .absolutePath
                    )
                }
            }
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(17)
}

dokka {
    dokkaPublications {
        html {
            outputDirectory = layout.buildDirectory.dir("docs/html")
        }
        javadoc {
            outputDirectory = layout.buildDirectory.dir("docs/javadoc")
        }
    }
    dokkaSourceSets {
        named("main") {
            val md = fileTree(rootProject.projectDir.resolve("docs")).matching {
                include("*.md")
            }
            includes.from(md)
        }
    }
    pluginsConfiguration.html {
        footerMessage = "© ${Year.now().value} srclink Copyright"
    }
}
