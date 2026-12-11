package com.example.madicare.util

import android.content.Context
import android.util.TypedValue
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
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
