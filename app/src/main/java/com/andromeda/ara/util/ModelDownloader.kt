package com.andromeda.ara.util

import android.content.Context
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class ModelDownloader(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val progressBar: ProgressBar,
    private val listener: DownloadListener
) {

    companion object {
        private const val MODEL_URL = "https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/gemma3-1b-it-int4.task"
        private const val MODEL_FILE_NAME = "gemma3-1b-it-int4.task"

        fun isModelDownloaded(context: Context): Boolean {
            val modelFile = File(context.filesDir, MODEL_FILE_NAME)
            return modelFile.exists()
        }

        fun getModelPath(context: Context): String {
            return File(context.filesDir, MODEL_FILE_NAME).absolutePath
        }
    }

    fun execute() {
        lifecycleOwner.lifecycleScope.launch(Dispatchers.Main) {
            progressBar.visibility = View.VISIBLE
            val result = downloadModel()
            progressBar.visibility = View.GONE
            if (result != null) {
                Toast.makeText(context, "Download error: $result", Toast.LENGTH_LONG).show()
                listener.onDownloadFailed()
            } else {
                Toast.makeText(context, "Model downloaded", Toast.LENGTH_SHORT).show()
                listener.onDownloadCompleted()
            }
        }
    }

    private suspend fun downloadModel(): String? {
        return withContext(Dispatchers.IO) {
            var input: java.io.InputStream? = null
            var output: java.io.OutputStream? = null
            var connection: HttpURLConnection? = null
            try {
                val url = URL(MODEL_URL)
                connection = url.openConnection() as HttpURLConnection
                connection.connect()

                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext "Server returned HTTP ${connection.responseCode} ${connection.responseMessage}"
                }

                val fileLength = connection.contentLength
                input = connection.inputStream
                output = FileOutputStream(File(context.filesDir, MODEL_FILE_NAME))

                val data = ByteArray(4096)
                var total: Long = 0
                var count: Int
                while (input.read(data).also { count = it } != -1) {
                    total += count
                    if (fileLength > 0) {
                        val progress = (total * 100 / fileLength).toInt()
                        withContext(Dispatchers.Main) {
                            progressBar.progress = progress
                        }
                    }
                    output.write(data, 0, count)
                }
            } catch (e: Exception) {
                return@withContext e.toString()
            } finally {
                try {
                    output?.close()
                    input?.close()
                } catch (ignored: IOException) {
                }
                connection?.disconnect()
            }
            return@withContext null
        }
    }

    interface DownloadListener {
        fun onDownloadCompleted()
        fun onDownloadFailed()
    }
}
