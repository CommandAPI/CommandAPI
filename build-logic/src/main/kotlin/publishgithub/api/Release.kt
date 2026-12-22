package publishgithub.api

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.gradle.api.logging.Logger
import java.io.File

class Release(
	val apiKey: String,
	val commandAPIVersion: String,
	val prerelease: Boolean,
	val changelog: String,
	val logger: Logger,
	val version: Triple<String, Boolean, Long>? = null) {

	fun createOrUpdate(files: Set<File>) {
		if (version == null) {
			create(files)
		} else {
			//updateRelease() // TODO: Don't know if we want to have this active for now, I don't want to accidentally run this for now, however
			updateFiles(files)
		}
	}

	fun deleteVersion() {
		val toDelete = version!!
		val releaseUrl = "https://api.github.com/repos/CommandAPI/CommandAPI/releases/${toDelete.third}"
		var code = ApiHelper.delete(releaseUrl, apiKey)
		if (code != 204) {
			throw IllegalStateException("Something went wrong while trying to delete release ${toDelete.first} (response code ${code})")
		}
		val tagUrl = "https://api.github.com/repos/CommandAPI/CommandAPI/git/refs/tags/${toDelete.first}"
		code = ApiHelper.delete(tagUrl, apiKey)
		if (code != 204) {
			throw IllegalStateException("Something went wrong while trying to delete tag ${toDelete.first} (response code ${code})")
		}
	}

	private fun create(files: Set<File>) {
		val url = "https://api.github.com/repos/CommandAPI/CommandAPI/releases"
		val json = ApiHelper.create(url, apiKey, commandAPIVersion, prerelease, changelog, logger)

		val response = JsonParser.parseString(json).asJsonObject

		for (file in files) {
			val fileUrl = "https://uploads.github.com/repos/CommandAPI/CommandAPI/releases/${response.get("id").asLong}/assets?name=${file.name}"
			ApiHelper.uploadFile(fileUrl, apiKey, file, logger)
		}
	}

	private fun updateFiles(files: Set<File>) {
		val releaseId = version!!.third

		val url = "https://api.github.com/repos/CommandAPI/CommandAPI/releases/$releaseId/assets"
		val json = ApiHelper.get(url)

		val assetIds = mutableListOf<Long>()
		val elements = JsonParser.parseString(json).asJsonArray
		for (element in elements) {
			assetIds.add(element.asJsonObject.get("id").asLong)
		}

		for (assetId in assetIds) {
			val assetUrl = "https://api.github.com/repos/CommandAPI/CommandAPI/releases/assets/$assetId"
			ApiHelper.delete(assetUrl, apiKey)
		}

		for (file in files) {
			val fileUrl = "https://uploads.github.com/repos/CommandAPI/CommandAPI/releases/$releaseId/assets?name=${file.name}"
			ApiHelper.uploadFile(fileUrl, apiKey, file, logger)
		}
	}

	private fun updateRelease() {
		if (!prerelease) {
			logger.lifecycle("Not patching non-prerelease version!")
			return
		}
		val (tag, _, releaseId) = version!!
		val repoUrl = "https://api.github.com/repos/CommandAPI/CommandAPI"

		// target_commitish is ignored for existing tags, so the tag has to be moved explicitly
		val branch = JsonParser.parseString(ApiHelper.get("$repoUrl/git/ref/heads/dev/dev")).asJsonObject
		val tagUpdate = JsonObject()
		tagUpdate.addProperty("sha", branch.getAsJsonObject("object").get("sha").asString)
		ApiHelper.patch("$repoUrl/git/refs/tags/$tag", apiKey, tagUpdate, logger)

		val releaseUpdate = JsonObject()
		releaseUpdate.addProperty("body", changelog)
		ApiHelper.patch("$repoUrl/releases/$releaseId", apiKey, releaseUpdate, logger)
	}

}
