package com.example.stitchgrid.ui.export

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.stitchgrid.R
import com.example.stitchgrid.data.export.PdfPrintAdapter
import java.io.File

/**
 * Opens the system share sheet for [file]. Returns false when no app can take it.
 * The file is handed over through a FileProvider, so no storage permission is needed.
 */
fun shareFile(context: Context, file: File, mime: String): Boolean {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return try {
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_chooser_title)))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

/** Opens the system print dialog for the PDF in [file]. Returns false when printing is not available. */
fun printPdf(context: Context, file: File, jobName: String): Boolean {
    val manager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
    manager.print(jobName, PdfPrintAdapter(file, jobName), PrintAttributes.Builder().build())
    return true
}
