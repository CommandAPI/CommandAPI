plugins {
	id("buildlogic.java-conventions")
	id("io.papermc.paperweight.userdev")
}

description = "Paper support for 26.4"

dependencies {
	paperweight.paperDevBundle(paper.versions.paper.api.v264)

	compileOnly(project(":commandapi-bukkit-26.4"))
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