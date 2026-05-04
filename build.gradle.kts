plugins {
    id("dev.prism")
}

group = "com.leclowndu93150"
version = "1.0.0"

prism {
    maven("terraformers", "https://maven.terraformersmc.com/releases/")

    metadata {
        modId = "camcord"
        name = "Camcord Reforged"
        description = "A Minecraft mod."
        license = "MIT"
    }

    publishing {
        changelog = "reduced blur"
        curseforge {
            accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
            projectId = "1471763"
        }
    }

    version("26.1.2") {
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.148.0+26.1.2")
            dependencies {
                modImplementation("com.terraformersmc:modmenu:18.0.0-alpha.8")
            }
        }
        neoforge {
            loaderVersion = "26.1.2.36-beta"
            loaderVersionRange = "[4,)"
        }
    }

    version("1.21.11") {
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.141.3+1.21.11")
            dependencies {
                modImplementation("com.terraformersmc:modmenu:17.0.0")
            }
        }
        neoforge {
            loaderVersion = "21.11.42"
            loaderVersionRange = "[4,)"
        }
    }

    version("1.21.1") {
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.116.11+1.21.1")
        }
        neoforge {
            loaderVersion = "21.1.228"
            loaderVersionRange = "[4,)"
        }
    }

    version("1.20.1") {
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.92.8+1.20.1")
        }
        forge {
            loaderVersion = "47.4.5"
            loaderVersionRange = "[47,)"
        }
    }

}
