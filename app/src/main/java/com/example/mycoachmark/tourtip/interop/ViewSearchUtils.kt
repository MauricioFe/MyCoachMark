package com.example.testheader.coachmark.interop

import android.content.res.Resources
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.children

/**
 * Utilities to locate a child inside a third‑party View when ids are not exposed.
 */

@PublishedApi
internal fun <T : View> findFirstByTypeImpl(
    root: View,
    clazz: Class<T>,
    predicate: (T) -> Boolean
): T? {
    val stack = ArrayDeque<View>()
    stack.add(root)
    while (stack.isNotEmpty()) {
        val v = stack.removeLast()
        if (clazz.isInstance(v)) {
            @Suppress("UNCHECKED_CAST")
            val t = v as T
            if (predicate(t)) return t
        }
        if (v is ViewGroup) {
            for (child in v.children) stack.add(child)
        }
    }
    return null
}

inline fun <reified T : View> View.findFirstByType(
    crossinline predicate: (T) -> Boolean = { true }
): T? {
    return findFirstByTypeImpl(this, T::class.java) { t -> predicate(t) }
}

fun View.findByContentDescriptionContains(query: String): View? =
    findFirstByType<View> { v ->
        val cd = v.contentDescription?.toString() ?: return@findFirstByType false
        cd.contains(query, ignoreCase = true)
    }

fun View.findTextContains(query: String): TextView? =
    findFirstByType<TextView> { tv -> tv.text?.toString()?.contains(query, true) == true }

fun View.findByResourceNameContains(query: String, res: Resources = resources): View? =
    findFirstByType<View> { v ->
        val id = v.id
        if (id == View.NO_ID) return@findFirstByType false
        return@findFirstByType try {
            res.getResourceEntryName(id).contains(query, ignoreCase = true)
        } catch (_: Resources.NotFoundException) {
            false
        }
    }
