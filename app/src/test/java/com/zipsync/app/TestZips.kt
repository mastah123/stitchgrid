package com.zipsync.app

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

fun makeZip(target: File, vararg files: Pair<String, String>): File {
    ZipOutputStream(target.outputStream()).use { out ->
        files.forEach { (name, text) ->
            out.putNextEntry(ZipEntry(name))
            out.write(text.toByteArray())
            out.closeEntry()
        }
    }
    return target
}
