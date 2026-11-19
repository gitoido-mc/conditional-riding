import groovy.util.Node

plugins {
    `maven-publish`
    alias(libs.plugins.architectury.dev)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifact(tasks.getByName("remapJar"))
            artifact(tasks.getByName("remapSourcesJar"))
            artifactId = project.property("build.sourceset") as String

            pom {
                withXml {
                    val root: Node = asNode()
                    (root.get("dependencies") as List<*>).forEach {
                        root.remove(it as Node)
                    }
                }
            }
        }
    }

    if (providers.environmentVariable("CCM_BUILD").orNull?.toBoolean() == true) {
        repositories {
            maven {
                val repo =
                    if (providers.environmentVariable("IS_SNAPSHOT").orNull?.toBoolean() == true) "snapshots" else "releases"

                // Set these variables in gh action secrets
                if (System.getenv("CCM_USER") == null || System.getenv("CCM_PASS") == null) {
                    throw RuntimeException("Did you forget your publication credentials?")
                }

                url = uri("https://maven.cobbled-creators.org/${repo}")
                credentials {
                    username = System.getenv("CCM_USER").toString()
                    password = System.getenv("CCM_PASS").toString()
                }
            }
        }
    }
}

//publishing {
//
//    publications {
//        create<MavenPublication>("mavenJava") {
//            artifactId = project.property("build.sourceset").toString()
//            from(components["java"])
//        }
//    }
//
//    repositories {
//        maven {
//            val repo = if (
//                System.getenv("IS_SNAPSHOT") == null || System.getenv("IS_SNAPSHOT").toInt() == 0
//            ) "releases" else "snapshots"
//
//            if (System.getenv("CCM_USER") == null || System.getenv("CCM_PASS") == null) {
//                throw RuntimeException("Did you forget your publication credentials?")
//            }
//
//            url = uri("https://maven.cobbled-creators.org/$repo")
//            credentials {
//                username = System.getenv("CCM_USER")
//                password = System.getenv("CCM_PASS")
//            }
//        }
//    }
//}
