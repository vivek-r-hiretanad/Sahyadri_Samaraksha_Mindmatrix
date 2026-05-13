package com.example.sahyadrisamrakshane.data

import android.util.Log
import com.example.sahyadrisamrakshane.model.IncidentReport
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("reports")

    fun getReports(): Flow<List<IncidentReport>> = callbackFlow {
        val subscription = collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirestoreRepository", "Listen failed.", error)
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val reports = snapshot.toObjects(IncidentReport::class.java)
                    trySend(reports)
                }
            }

        awaitClose { subscription.remove() }
    }

    fun addReport(report: IncidentReport) {
        collection.document(report.id)
            .set(report)
            .addOnFailureListener { e ->
                Log.e("FirestoreRepository", "Error adding report", e)
            }
    }

    fun updateReport(report: IncidentReport) {
        collection.document(report.id)
            .set(report)
            .addOnFailureListener { e ->
                Log.e("FirestoreRepository", "Error updating report", e)
            }
    }
}
