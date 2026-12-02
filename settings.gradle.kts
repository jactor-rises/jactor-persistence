rootProject.name = "jactor-persistence"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        mavenLocal()

        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/jactor-rises/jactor-shared")

            credentials {
                password = providers.environmentVariable("GITHUB_TOKEN").orNull
                username = providers.environmentVariable("GITHUB_USERNAME")
                    .orElse(providers.environmentVariable("GITHUB_ACTOR"))
                    .orNull
            }
        }
    }
}
