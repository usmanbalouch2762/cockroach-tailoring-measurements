package com.cockroach.tailoringmeasurements.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

/**
 * The tailor's own shop profile — shop name, tailor name, shop phone + shop photo.
 * Stored in Firestore at users/{uid}/profile/shop.
 * The photo is stored as a base64 JPEG string (max 512px on the long side,
 * quality 70) so it stays well under Firestore's 1 MB document limit.
 * NO Firebase Storage is used — Storage now needs a paid Blaze billing
 * account, and this app must stay 100% free. The photo still syncs with
 * the Gmail login like the rest of the book. Only the signed-in tailor
 * can read/write their own profile (see firestore.rules).
 */
data class ShopProfile(
    val shopName: String = "",
    val tailorName: String = "",
    val shopPhone: String = "",
    val shopImageBase64: String = "",
)

/** Decodes a base64 JPEG string back to a bitmap (null when invalid). */
fun base64ToBitmap(base64: String): Bitmap? = try {
    val bytes = Base64.decode(base64, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
} catch (e: Exception) {
    null
}

class ShopProfileRepository(uid: String) {

    private val profileDoc = FirebaseFirestore.getInstance()
        .collection("users").document(uid)
        .collection("profile").document("shop")

    private val _profile = MutableStateFlow(ShopProfile())
    val profile: StateFlow<ShopProfile> = _profile

    private var listener: ListenerRegistration? = null

    fun startListening() {
        if (listener != null) return
        listener = profileDoc.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            _profile.value = ShopProfile(
                shopName = snapshot?.getString("shopName") ?: "",
                tailorName = snapshot?.getString("tailorName") ?: "",
                shopPhone = snapshot?.getString("shopPhone") ?: "",
                shopImageBase64 = snapshot?.getString("shopImageBase64") ?: "",
            )
        }
    }

    fun stopListening() {
        listener?.remove()
        listener = null
    }

    /** Saves the shop branding. Keeps the existing photo unless a new one is given. */
    suspend fun saveProfile(
        shopName: String,
        tailorName: String = "",
        shopPhone: String = "",
        imageBase64: String? = null,
    ): Result<Unit> = try {
        val data = mutableMapOf<String, Any>(
            "shopName" to shopName,
            "tailorName" to tailorName,
            "shopPhone" to shopPhone,
        )
        if (imageBase64 != null) data["shopImageBase64"] = imageBase64
        profileDoc.set(data, com.google.firebase.firestore.SetOptions.merge()).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Reads a picked gallery photo, downscales it to max 512px on the long
     * side, fixes EXIF rotation, compresses to JPEG quality 70 and returns
     * it as a base64 string (roughly 40–100 KB — safely under Firestore's
     * 1 MB document limit).
     */
    suspend fun photoUriToBase64(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                val width = bounds.outWidth
                val height = bounds.outHeight
                if (width <= 0 || height <= 0) {
                    return@withContext Result.failure(
                        IllegalStateException("Photo read nahi ho saki")
                    )
                }
                var sampleSize = 1
                while (maxOf(width, height) / sampleSize > MAX_PHOTO_SIDE_PX) sampleSize *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                var bitmap = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                } ?: return@withContext Result.failure(
                    IllegalStateException("Photo read nahi ho saki")
                )
                val scale = MAX_PHOTO_SIDE_PX.toFloat() / maxOf(bitmap.width, bitmap.height)
                if (scale < 1f) {
                    val scaled = Bitmap.createScaledBitmap(
                        bitmap,
                        (bitmap.width * scale).roundToInt(),
                        (bitmap.height * scale).roundToInt(),
                        true,
                    )
                    if (scaled !== bitmap) bitmap.recycle()
                    bitmap = scaled
                }
                bitmap = applyExifRotation(resolver, uri, bitmap)
                val out = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, PHOTO_JPEG_QUALITY, out)
                bitmap.recycle()
                Result.success(Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun applyExifRotation(
        resolver: ContentResolver,
        uri: Uri,
        bitmap: Bitmap,
    ): Bitmap {
        return try {
            val exif = resolver.openInputStream(uri)?.use { ExifInterface(it) } ?: return bitmap
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) return bitmap
            val matrix = Matrix().apply { postRotate(degrees) }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            bitmap
        }
    }

    companion object {
        const val MAX_PHOTO_SIDE_PX = 512
        const val PHOTO_JPEG_QUALITY = 70
    }
}
