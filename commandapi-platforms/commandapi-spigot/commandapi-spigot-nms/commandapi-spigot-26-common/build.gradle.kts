plugins {
	id("buildlogic.java-conventions")
}

description = "Spigot support for shared 26.x"

dependencies {
	compileOnly(spigot.version.v263)

	compileOnly(project(":commandapi-bukkit-26-common"))
	compileOnly(project(":commandapi-bukkit-mojang-common"))
	api(project(":commandapi-spigot-core"))
}