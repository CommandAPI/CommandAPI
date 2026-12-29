plugins {
	id("buildlogic.java-conventions")
}

description = "Bukkit support for shared 26.x"

// Optionally compile against a specific Minecraft version (used by compileNMSCommon.sh), e.g. -Pbukkit26Common=26.1
// The output of such a build is placed in build/<version> so builds for different versions don't overwrite each other
val bukkit26Commons = mapOf(
	"26.1" to spigot.version.v261,
	"26.2" to spigot.version.v262,
	"26.3" to spigot.version.v263,
)
val bukkit26Common: String? = providers.gradleProperty("bukkit26Common").orNull

if (bukkit26Common != null) {
	require(bukkit26Common in bukkit26Commons) {
		"Unknown bukkit26Common: $bukkit26Common! Please choose one of ${bukkit26Commons.keys}"
	}
	layout.buildDirectory = layout.projectDirectory.dir("build/$bukkit26Common")

	// Newer paper-api versions declare the spigot-api capability, which conflicts with spigot's transitive spigot-api
	configurations.compileClasspath {
		resolutionStrategy.capabilitiesResolution.withCapability("org.spigotmc:spigot-api") {
			select(candidates.first { (it.id as? ModuleComponentIdentifier)?.module == "paper-api" })
		}
	}
}

dependencies {
	compileOnly(if (bukkit26Common != null) bukkit26Commons.getValue(bukkit26Common) else spigot.version.v263)

	compileOnly(project(":commandapi-bukkit-core"))
	compileOnly(project(":commandapi-bukkit-mojang-common"))
	compileOnly(project(":commandapi-preprocessor"))
	annotationProcessor(project(":commandapi-preprocessor"))
}