plugins {
	id("buildlogic.java-conventions")
	id("io.papermc.paperweight.userdev")
}

description = "Paper support for 26.1"

dependencies {
	paperweight.paperDevBundle(paper.versions.paper.api.v261)

	compileOnly(project(":commandapi-bukkit-26.1"))
	compileOnly(project(":commandapi-bukkit-26-common"))
	compileOnly(project(":commandapi-bukkit-mojang-common"))
	compileOnly(project(":commandapi-paper-core"))
}

configurations.create("include") {
	isCanBeConsumed = true
	isCanBeResolved = false
}

artifacts {
	add("include", tasks.jar)
}