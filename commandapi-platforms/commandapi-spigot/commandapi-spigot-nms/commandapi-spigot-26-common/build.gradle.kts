plugins {
	id("buildlogic.java-conventions")
}

description = "Spigot support for shared 26.x"

// Optionally compile against a specific Minecraft version (used by compileNMSCommon.sh), e.g. -Pspigot26Common=26.1
// The output of such a build is placed in build/<version> so builds for different versions don't overwrite each other
val spigot26Commons = mapOf(
	"26.1" to spigot.version.v261,
	"26.2" to spigot.version.v262,
	"26.3" to spigot.version.v263,
	"26.4" to spigot.version.v264,
)
val spigot26Common: String? = providers.gradleProperty("spigot26Common").orNull

if (spigot26Common != null) {
	require(spigot26Common in spigot26Commons) {
		"Unknown spigot26Common: $spigot26Common! Please choose one of ${spigot26Commons.keys}"
	}
	layout.buildDirectory = layout.projectDirectory.dir("build/$spigot26Common")

	// Newer paper-api versions declare the spigot-api capability, which conflicts with spigot's transitive spigot-api
	configurations.compileClasspath {
		resolutionStrategy.capabilitiesResolution.withCapability("org.spigotmc:spigot-api") {
			select(candidates.first { (it.id as? ModuleComponentIdentifier)?.module == "paper-api" })
		}
	}
}

dependencies {
	compileOnly(if (spigot26Common != null) spigot26Commons.getValue(spigot26Common) else spigot.version.v263)

	compileOnly(project(":commandapi-bukkit-26-common"))
	compileOnly(project(":commandapi-bukkit-mojang-common"))
	api(project(":commandapi-spigot-core"))
}