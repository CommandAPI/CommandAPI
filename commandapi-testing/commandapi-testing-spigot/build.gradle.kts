plugins {
	id("buildlogic.java-conventions")
	id("com.gradleup.shadow")
}

description = "Testing plugin for Spigot"

val commandApiShade = project(":commandapi-spigot-shade")

evaluationDependsOn(":commandapi-spigot-shade")

dependencies {
	compileOnly(libs.com.mojang.brigadier)
	compileOnly(spigot.version.api)

	implementation(files(commandApiShade.tasks.named("shadowJar")))
}

tasks.shadowJar {
	minimize()
}
