package com.zipsync.app.data

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.zipsync.app.model.Project

data class Backup(val projects: List<Project>, val downloadOnMobile: Boolean)

/** The settings file. It never contains the GitHub token or the app lock setting. */
object BackupCodec {
    private const val APP = "ZipSync"
    private const val FORMAT = 1
    private val gson = GsonBuilder().setPrettyPrinting().create()

    fun encode(library: ProjectLibrary, downloadOnMobile: Boolean): String {
        val root = JsonObject().apply {
            addProperty("app", APP)
            addProperty("format", FORMAT)
            addProperty("downloadOnMobile", downloadOnMobile)
            add("projects", JsonArray().apply { library.projects.forEach { add(LibraryCodec.encodeProject(it)) } })
        }
        return gson.toJson(root)
    }

    /** Throws IllegalArgumentException when the text is not a ZipSync backup. */
    fun decode(text: String): Backup {
        try {
            val root = JsonParser.parseString(text).asJsonObject
            require(root.get("app")?.asString == APP)
            require(root.get("format")?.asInt == FORMAT)
            val projects = root.getAsJsonArray("projects").map { LibraryCodec.decodeProject(it.asJsonObject) }
            return Backup(projects, root.get("downloadOnMobile")?.asBoolean ?: false)
        } catch (e: Exception) {
            throw IllegalArgumentException("This is not a valid ZipSync backup.")
        }
    }
}
