plugins {
    id("dev.prism")
}

group = "com.leclowndu93150"
version = "1.0.1"

prism {
    maven("xander", "https://maven.isxander.dev/releases")
    modrinthMaven()

    metadata {
        modId = "camcord"
        name = "Camcord Reforged"
        description = "A Minecraft mod."
        license = "MIT"
    }

    publishing {
        changelog = "added proper configuration using YACL"
        curseforge {
            accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
            projectId = "1471763"
        }
        dependencies {
            requires("yacl")
        }
    }

    version("26.1.2") {
        common {
            compileOnly("dev.isxander:yet-another-config-lib:3.9.5+26.1-neoforge")
        }
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.148.0+26.1.2")
            dependencies {
                modImplementation("maven.modrinth:modmenu:18.0.0-alpha.8")
                modImplementation("dev.isxander:yet-another-config-lib:3.9.5+26.1-fabric")
            }
        }
        neoforge {
            loaderVersion = "26.1.2.36-beta"
            loaderVersionRange = "[4,)"
            dependencies {
                modImplementation("dev.isxander:yet-another-config-lib:3.9.5+26.1-neoforge")
            }
        }
    }

    version("1.21.11") {
        common {
            compileOnly("dev.isxander:yet-another-config-lib:3.8.1+1.21.11-neoforge")
        }
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.141.3+1.21.11")
            dependencies {
                modImplementation("maven.modrinth:modmenu:17.0.0")
                modImplementation("dev.isxander:yet-another-config-lib:3.8.1+1.21.11-fabric")
            }
        }
        neoforge {
            loaderVersion = "21.11.42"
            loaderVersionRange = "[4,)"
            dependencies {
                modImplementation("dev.isxander:yet-another-config-lib:3.8.1+1.21.11-neoforge")
            }
        }
    }

    version("1.21.1") {
        common {
            compileOnly("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-neoforge")
        }
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.116.11+1.21.1")
            dependencies {
                modImplementation("maven.modrinth:modmenu:11.0.3")
                modImplementation("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-fabric")
            }
        }
        neoforge {
            loaderVersion = "21.1.228"
            loaderVersionRange = "[4,)"
            dependencies {
                modImplementation("dev.isxander:yet-another-config-lib:3.8.1+1.21.1-neoforge")
            }
        }
    }

    version("1.20.1") {
        common {
            compileOnly("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-forge")
        }
        fabric {
            loaderVersion = "0.19.2"
            fabricApi("0.92.8+1.20.1")
            dependencies {
                modImplementation("maven.modrinth:modmenu:7.2.2")
                modImplementation("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-fabric")
            }
        }
        forge {
            loaderVersion = "47.4.5"
            loaderVersionRange = "[47,)"
            dependencies {
                modImplementation("dev.isxander:yet-another-config-lib:3.6.6+1.20.1-forge")
            }
        }
    }

}
