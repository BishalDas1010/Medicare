package com.example.madicare.util

import android.content.Context
import android.net.Uri
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.madicare.R
import org.xmlpull.v1.XmlPullParser

/**
 * Validates whether a resource ID points to a valid drawable resource.
 * If it is invalid, points to a non-drawable, or is an XML file that is not a <vector>,
 * returns [fallbackId].
 */
fun resolveDrawableResId(
    context: Context,
    @DrawableRes id: Int,
    @DrawableRes fallbackId: Int = R.drawable.bluebotttle
): Int {
    if (id == 0) return fallbackId
    return try {
        val type = context.resources.getResourceTypeName(id)
        if (type == "drawable") {
            val value = TypedValue()
            context.resources.getValue(id, value, true)
            val path = value.string
            if (path != null && path.endsWith(".xml")) {
                @Suppress("ResourceType")
                val parser = context.resources.getXml(id)
                var eventType = parser.eventType
                while (eventType != XmlPullParser.START_TAG && eventType != XmlPullParser.END_DOCUMENT) {
                    eventType = parser.next()
                }
                if (eventType == XmlPullParser.START_TAG && parser.name == "vector") {
                    id
                } else {
                    fallbackId
                }
            } else {
                id
            }
        } else {
            fallbackId
        }
    } catch (_: Exception) {
        fallbackId
    }
}

/**
 * Safely loads a [Painter] from a drawable resource ID.
 *
 * If [id] is invalid, 0, points to a non-drawable resource (such as string, color, or xml
 * resource due to resource ID changes across builds), or points to a non-vector XML drawable,
 * this function safely falls back to [fallbackId].
 */
@Composable
fun safePainterResource(
    @DrawableRes id: Int,
    @DrawableRes fallbackId: Int = R.drawable.bluebotttle
): Painter {
    val context = LocalContext.current
    val validId = remember(context, id, fallbackId) {
        resolveDrawableResId(context, id, fallbackId)
    }
    return painterResource(id = validId)
}

/**
 * Composable that displays a user's profile image from either a URL/URI string
 * (e.g. Gmail/Google profile photo URL or gallery image URI) or a fallback drawable resource.
 */
@Composable
fun ProfileImage(
    photoUrl: String?,
    @DrawableRes photoRes: Int = R.drawable.user,
    contentDescription: String? = "Profile Picture",
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (!photoUrl.isNullOrBlank()) {
        val context = LocalContext.current
        val fallbackPainter = safePainterResource(photoRes, R.drawable.user)
        coil.compose.AsyncImage(
            model = coil.request.ImageRequest.Builder(context)
                .data(photoUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            placeholder = fallbackPainter,
            error = fallbackPainter,
            modifier = modifier,
            contentScale = contentScale
        )
    } else {
        androidx.compose.foundation.Image(
            painter = safePainterResource(photoRes, R.drawable.user),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

/**
 * Copies an image from a content Uri into the app's internal files directory and returns
 * the local file Uri string.
 */
fun saveUriToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val fileName = "profile_photo_${System.currentTimeMillis()}.jpg"
        val file = java.io.File(context.filesDir, fileName)
        file.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        Uri.fromFile(file).toString()
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
