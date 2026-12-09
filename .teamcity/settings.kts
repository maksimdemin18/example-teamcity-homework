import jetbrains.buildServer.configs.kotlin.*
import jetbrains.buildServer.configs.kotlin.buildSteps.maven
import jetbrains.buildServer.configs.kotlin.triggers.vcs

/*
The settings script is an entry point for defining a TeamCity
project hierarchy. The script should contain a single call to the
project() function with a Project instance or an init function as
an argument.

VcsRoots, BuildTypes, Templates, and subprojects can be
registered inside the project using the vcsRoot(), buildType(),
template(), and subProject() methods respectively.

To debug settings scripts in command-line, run the

    mvnDebug org.jetbrains.teamcity:teamcity-configs-maven-plugin:generate

command and attach your debugger to the port 8000.

To debug in IntelliJ Idea, open the 'Maven Projects' tool window (View
-> Tool Windows -> Maven Projects), find the generate task node
(Plugins -> teamcity-configs -> teamcity-configs:generate), the
'Debug' option is available in the context menu for the task.
*/

version = "2026.3"

project {

    buildType(BuildAndDeploy)
}

object BuildAndDeploy : BuildType({
    name = "Build and deploy"

    artifactRules = """
        +:target/*.jar => jars
        -:target/original-*.jar => jars
    """.trimIndent()
    publishArtifacts = PublishMode.SUCCESSFUL

    vcs {
        root(DslContext.settingsRoot)
    }

    steps {
        maven {
            name = "Tests for other branches"
            id = "Maven2"

            conditions {
                equals("teamcity.build.branch.is_default", "false")
            }
            goals = "clean test"
            runnerArgs = "-B -Dmaven.test.failure.ignore=false"
            userSettingsSelection = "nexus-settings.xml"
            dockerRunParameters = "-B -Dmaven.test.failure.ignore=false"
        }
        maven {
            name = "Deploy master to Nexus"
            id = "Maven2_1"

            conditions {
                equals("teamcity.build.branch.is_default", "true")
            }
            goals = "clean deploy"
            runnerArgs = "-B -Dmaven.test.failure.ignore=false"
            userSettingsSelection = "nexus-settings.xml"
        }
    }

    triggers {
        vcs {
        }
    }
})
