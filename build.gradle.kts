plugins {
  `java-library`
  `maven-publish`
  signing
}

group = "ac.intave"
version = providers.gradleProperty("releaseVersion").getOrElse("1.0-SNAPSHOT")

repositories {
  providers.gradleProperty("mavenCentralMirror").orNull?.let { maven(it) }
  mavenCentral()
}

dependencies {
  api("com.google.code.gson:gson:2.8.9")
  api("com.google.guava:guava:30.1.1-jre")
  api("io.netty:netty-all:4.1.86.Final")
  api("com.github.luben:zstd-jni:1.5.7-12")
  api("net.md-5:bungeecord-chat:1.21-R0.4")
  api("net.md-5:bungeecord-serializer:1.21-R0.4")

  testImplementation(platform("org.junit:junit-bom:5.10.0"))
  testImplementation("org.junit.jupiter:junit-jupiter")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
  sourceCompatibility = JavaVersion.VERSION_1_8
  targetCompatibility = JavaVersion.VERSION_1_8
  withSourcesJar()
  withJavadocJar()
}

publishing {
  publications {
    create<MavenPublication>("mavenJava") {
      from(components["java"])

      artifactId = "cloud-protocol"

      pom {
        name.set("Intave Cloud Protocol")
        description.set("The shared wire protocol for Intave cloud clients and servers.")
        url.set("https://github.com/intave/cloud-protocol")

        licenses {
          license {
            name.set("PolyForm Perimeter License 1.0.0")
            url.set("https://polyformproject.org/licenses/perimeter/1.0.0/")
            distribution.set("repo")
          }
        }

        developers {
          developer {
            id.set("Jpx3")
            name.set("Richard Strunk")
            organization.set("Intave")
            organizationUrl.set("https://intave.ac")
          }
        }

        scm {
          connection.set("scm:git:git://github.com/intave/cloud-protocol.git")
          developerConnection.set("scm:git:ssh://github.com/intave/cloud-protocol.git")
          url.set("https://github.com/intave/cloud-protocol")
        }
      }
    }
  }

  repositories {
    maven {
      name = "central"
      url = uri("https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/")
      credentials {
        username = providers.gradleProperty("centralUsername").orNull
        password = providers.gradleProperty("centralPassword").orNull
      }
    }
  }
}

signing {
  isRequired = !version.toString().endsWith("-SNAPSHOT")
  useInMemoryPgpKeys(
    providers.gradleProperty("signingKey").orNull,
    providers.gradleProperty("signingPassword").orNull
  )
  sign(publishing.publications["mavenJava"])
}

tasks.test {
  useJUnitPlatform()
}
