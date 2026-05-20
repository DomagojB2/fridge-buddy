package com.example.frige_budy.data

import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.firestore.snapshots
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FoodItemRepository {

    private val dbCollection = Firebase.firestore.collection("items")

    fun getItemsInFridge(): Flow<List<FoodItem>> {
        return dbCollection
            .whereEqualTo("fridge", true)
            .orderBy("expirationDate", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects<FoodItem>()
            }
    }

    fun getItemsInPantry(): Flow<List<FoodItem>> {
        return dbCollection
            .whereEqualTo("fridge", false)
            .orderBy("expirationDate", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects<FoodItem>()
            }
    }

    suspend fun addItem(item: FoodItem) {
        try {
            val newDocRef = dbCollection.document()
            item.id = newDocRef.id
            newDocRef.set(item).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteFoodItem(itemId: String) {
        try {
            dbCollection.document(itemId).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
