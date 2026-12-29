plugins {
	id("buildlogic.java-conventions")
}

description = "Bukkit support for shared 26+"

// Optionally compile against a specific Minecraft version (used by compileNMSCommon.sh), e.g. -PbukkitMojangCommon=26.1
// The output of such a build is placed in build/<version> so builds for different versions don't overwrite each other
val bukkitMojangCommons = mapOf(
	"26.1" to spigot.version.v261,
	"26.2" to spigot.version.v262,
	"26.3" to spigot.version.v263,
	"26.4" to spigot.version.v264,
)
val bukkitMojangCommon: String? = providers.gradleProperty("bukkitMojangCommon").orNull

if (bukkitMojangCommon != null) {
	require(bukkitMojangCommon in bukkitMojangCommons) {
		"Unknown bukkitMojangCommon: $bukkitMojangCommon! Please choose one of ${bukkitMojangCommons.keys}"
	}
	layout.buildDirectory = layout.projectDirectory.dir("build/$bukkitMojangCommon")

	// Newer paper-api versions declare the spigot-api capability, which conflicts with spigot's transitive spigot-api
	configurations.compileClasspath {
		resolutionStrategy.capabilitiesResolution.withCapability("org.spigotmc:spigot-api") {
			select(candidates.first { (it.id as? ModuleComponentIdentifier)?.module == "paper-api" })
		}
	}
}

dependencies {
	compileOnly(if (bukkitMojangCommon != null) bukkitMojangCommons.getValue(bukkitMojangCommon) else spigot.version.v264)

	compileOnly(project(":commandapi-bukkit-core"))
	compileOnly(project(":commandapi-preprocessor"))
	annotationProcessor(project(":commandapi-preprocessor"))
}