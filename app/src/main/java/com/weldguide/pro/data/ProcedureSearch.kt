package com.weldguide.pro.data

import java.util.Locale

/**
 * Searches the visible reference content while ignoring differences in case,
 * spaces and punctuation commonly used in KUKA signal names and device codes.
 *
 * Examples: "OUT25" matches "OUT 25"; "750 334" matches "750-334".
 */
fun Procedure.matchesSearchQuery(query: String): Boolean {
    val normalizedQuery = normalizeSearchText(query)
    if (normalizedQuery.isEmpty()) return true

    return searchableFields().any { field ->
        normalizeSearchText(field).contains(normalizedQuery)
    }
}

private fun Procedure.searchableFields(): List<String> = buildList {
    add(title)
    add(subtitle)

    steps.forEach { step ->
        add(step.title)
        add(step.text)
        step.caption?.let { add(it) }
        step.msgText?.let { add(it) }
        addAll(step.checks)

        step.legend.forEach { legend ->
            add(legend.num)
            add(legend.title)
            add(legend.desc)
        }

        step.hotspots.forEach { hotspot ->
            add(hotspot.num)
        }

        step.additionalImages.forEach { illustration ->
            add(illustration.caption)
        }
    }
}

private fun normalizeSearchText(value: String): String =
    value.lowercase(Locale.ROOT)
        .replace('ё', 'е')
        .filter(Char::isLetterOrDigit)
