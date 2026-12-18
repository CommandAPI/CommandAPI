plugins {
	id("buildlogic.java-conventions")
}

description = "Bukkit support for 26.4"

dependencies {
	compileOnly(spigot.version.v264)

	compileOnly(project(":commandapi-bukkit-core"))
	compileOnly(project(":commandapi-bukkit-mojang-common"))
	compileOnly(project(":commandapi-preprocessor"))
	annotationProcessor(project(":commandapi-preprocessor"))
}