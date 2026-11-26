package com.cockroach.tailoringmeasurements.data

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

/**
 * The tailor's own shop profile — shop name + shop photo.
 * Stored in Firestore at users/{uid}/profile/shop (shopName, imageUrl).
 * The photo file lives in Firebase Storage at users/{uid}/shop.jpg
 * and its download URL is saved in the profile document.
 * Only the signed-in tailor can read/write their own profile
 * (see firestore.rules and storage.rules).
 */
data class ShopProfile(
    val shopName: String = "",
    val imageUrl: String = "",
)

class ShopProfileRepository(uid: String) {

    private val profileDoc = FirebaseFirestore.getInstance()
        .collection("users").document(uid)
        .collection("profile").document("shop")

    private val photoRef = FirebaseStorage.getInstance().reference
        .child("users").child(uid).child("shop.jpg")

    private val _profile = MutableStateFlow(ShopProfile())
    val profile: StateFlow<ShopProfile> = _profile

    private var listener: ListenerRegistration? = null

    fun startListening() {
        if (listener != null) return
        listener = profileDoc.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            _profile.value = ShopProfile(
                shopName = snapshot?.getString("shopName") ?: "",
                imageUrl = snapshot?.getString("imageUrl") ?: "",
            )
        }
    }

    fun stopListening() {
        listener?.remove()
        listener = null
    }

    /** Saves the shop name. Keeps the existing photo URL unless a new one is given. */
    suspend fun saveProfile(shopName: String, imageUrl: String? = null): Result<Unit> = try {
        val data = mutableMapOf<String, Any>("shopName" to shopName)
        if (imageUrl != null) data["imageUrl"] = imageUrl
        profileDoc.set(data, com.google.firebase.firestore.SetOptions.merge()).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Uploads a new shop photo and returns its download URL. */
    suspend fun uploadShopPhoto(photoUri: Uri): Result<String> = try {
        photoRef.putFile(photoUri).await()
        val url = photoRef.downloadUrl.await().toString()
        Result.success(url)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
