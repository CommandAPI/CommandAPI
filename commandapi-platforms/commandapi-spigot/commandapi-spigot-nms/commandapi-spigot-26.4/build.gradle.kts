plugins {
	id("buildlogic.java-conventions")
}

description = "Spigot support for 26.4"

dependencies {
	compileOnly(spigot.version.v264)

	compileOnly(project(":commandapi-bukkit-26.4"))
	compileOnly(project(":commandapi-bukkit-mojang-common"))
	compileOnly(project(":commandapi-spigot-26-common"))
	api(project(":commandapi-spigot-core"))
	compileOnly(project(":commandapi-preprocessor"))
	annotationProcessor(project(":commandapi-preprocessor"))
}