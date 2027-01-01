package dev.xerohero.patente2026

import android.app.Application
import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions

/**
 * Mirrors [Progress] to users/{uid} in Firestore. Each answer is sent as an increment, so two
 * devices add up instead of overwriting each other; Firestore queues writes made offline.
 * Does nothing until Firebase is configured and the user has signed in.
 */
object CloudSync {
    /** Set to true to bring back Google sign-in and sync. */
    const val ENABLED = false

    private lateinit var app: Context
    private var listener: ListenerRegistration? = null

    /** False while sync is switched off, or when the app was built without google-services.json. */
    val isConfigured: Boolean get() = ENABLED && FirebaseApp.getApps(app).isNotEmpty()

    val email: String? get() = if (isConfigured) FirebaseAuth.getInstance().currentUser?.email else null

    fun init(context: Context) {
        app = context.applicationContext
        start()
    }

    /** Call at launch and after signing in. */
    fun start() {
        val uid = uid() ?: return
        val doc = document(uid)
        val progress = Progress(app)

        // Progress made before the first sign-in is added to the account, once.
        val prefs = app.getSharedPreferences("sync", Context.MODE_PRIVATE)
        if (prefs.getString("merged", null) != uid) {
            val local = mutableMapOf<String, Any>(
                "answered" to FieldValue.increment(progress.answered.toLong()),
                "correct" to FieldValue.increment(progress.correct.toLong()),
            )
            val wrong = progress.wrongIds
            if (wrong.isNotEmpty()) local["wrong"] = FieldValue.arrayUnion(*wrong.toTypedArray())
            val attempted = progress.attemptedIds
            if (attempted.isNotEmpty()) local["attempted"] = FieldValue.arrayUnion(*attempted.toTypedArray())
            doc.set(local, SetOptions.merge())
            prefs.edit().putString("merged", uid).apply()
        }

        listener?.remove()
        listener = doc.addSnapshotListener { snapshot, _ ->
            // A cached copy may hold only this device's pending changes, so wait for the server.
            if (snapshot == null || !snapshot.exists() || snapshot.metadata.isFromCache) return@addSnapshotListener
            val wrong = (snapshot.get("wrong") as? List<*>).orEmpty()
            progress.replace(
                answered = snapshot.getLong("answered")?.toInt() ?: 0,
                correct = snapshot.getLong("correct")?.toInt() ?: 0,
                wrongIds = wrong.mapNotNull { (it as? Number)?.toInt() }.toSet(),
                attempted = (snapshot.get("attempted") as? List<*>)
                    ?.mapNotNull { (it as? Number)?.toInt() }?.toSet(),
            )
        }
    }

    fun record(id: Int, isCorrect: Boolean) {
        val uid = uid() ?: return
        val change = mutableMapOf<String, Any>(
            "answered" to FieldValue.increment(1),
            "correct" to FieldValue.increment(if (isCorrect) 1 else 0),
            "attempted" to FieldValue.arrayUnion(id),
        )
        if (!isCorrect) change["wrong"] = FieldValue.arrayUnion(id)
        document(uid).set(change, SetOptions.merge())
    }

    fun reset() {
        val uid = uid() ?: return
        document(uid).set(mapOf("answered" to 0, "correct" to 0, "wrong" to emptyList<Int>(), "attempted" to emptyList<Int>()))
    }

    private fun uid(): String? =
        if (::app.isInitialized && isConfigured) FirebaseAuth.getInstance().currentUser?.uid else null

    private fun document(uid: String) = FirebaseFirestore.getInstance().collection("users").document(uid)
}

class PatenteApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CloudSync.init(this)
        FileBackup.init(this)
    }
}