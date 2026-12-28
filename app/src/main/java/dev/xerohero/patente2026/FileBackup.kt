package dev.xerohero.patente2026

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.Executors

/**
 * Keeps a copy of [Progress] in a file the user picks, outside the app's storage, so it survives
 * uninstalling. Android drops the app's access on uninstall, so after reinstalling the user picks
 * the file again with [restore].
 */
object FileBackup {
    private val writer = Executors.newSingleThreadExecutor()
    private lateinit var app: Context

    // SharedPreferences holds listeners weakly, so this reference keeps it alive.
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> save() }

    private val config get() = app.getSharedPreferences("backup", Context.MODE_PRIVATE)
    private val uri: Uri? get() = config.getString("uri", null)?.let(Uri::parse)

    fun init(context: Context) {
        app = context.applicationContext
        app.getSharedPreferences("progress", Context.MODE_PRIVATE)
            .registerOnSharedPreferenceChangeListener(listener)
    }

    /** Name of the backup file, or null if none has been chosen. */
    val fileName: String?
        get() {
            val target = uri ?: return null
            return runCatching {
                app.contentResolver.query(target, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { if (it.moveToFirst()) it.getString(0) else null }
            }.getOrNull() ?: target.lastPathSegment
        }

    /** Uses [target] as the backup file and writes the current progress to it. */
    fun saveTo(target: Uri, done: (Boolean) -> Unit) {
        keepAccess(target)
        save(done)
    }

    /** Replaces the progress with the content of [source], which then becomes the backup file. */
    fun restore(source: Uri): Boolean = runCatching {
        val text = app.contentResolver.openInputStream(source)!!.use { it.reader().readText() }
        val json = JSONObject(text)
        val wrong = json.getJSONArray("wrong")
        val wrongIds = (0 until wrong.length()).map { wrong.getInt(it) }.toSet()
        val answered = json.getInt("answered")
        val correct = json.getInt("correct")
        // Older backups have no list of attempted questions.
        val attempted = json.optJSONArray("attempted")?.let { a -> (0 until a.length()).map { a.getInt(it) }.toSet() }
        keepAccess(source)
        Progress(app).replace(answered, correct, wrongIds, attempted)
    }.onFailure { Log.w("FileBackup", "Restore failed", it) }.isSuccess

    private fun keepAccess(target: Uri) {
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                target,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }.onFailure { Log.w("FileBackup", "Access will not outlive this session", it) }
        config.edit().putString("uri", target.toString()).apply()
    }

    private fun save(done: ((Boolean) -> Unit)? = null) {
        val target = uri ?: return
        val progress = Progress(app)
        val text = JSONObject()
            .put("answered", progress.answered)
            .put("correct", progress.correct)
            .put("wrong", JSONArray(progress.wrongIds.sorted()))
            .put("attempted", JSONArray(progress.attemptedIds.sorted()))
            .toString()
        writer.execute {
            val ok = runCatching {
                app.contentResolver.openOutputStream(target, "wt")!!.use { it.write(text.toByteArray()) }
            }.onFailure { Log.w("FileBackup", "Save failed", it) }.isSuccess
            if (done != null) app.mainExecutorCompat { done(ok) }
        }
    }

    private fun Context.mainExecutorCompat(block: () -> Unit) =
        androidx.core.content.ContextCompat.getMainExecutor(this).execute(block)
}