package ir.music.rinu.amir.core.vault

import ir.music.rinu.amir.core.common.sort.NumberSection
import ir.music.rinu.amir.core.common.sort.SortField
import ir.music.rinu.amir.core.common.sort.durationSection
import ir.music.rinu.amir.core.common.sort.monthOfEpochMillisSection
import ir.music.rinu.amir.core.common.sort.sectionOf
import ir.music.rinu.amir.core.common.sort.sortedByFields
import ir.music.rinu.amir.core.model.sort.SortCriterion
import ir.music.rinu.amir.core.model.sort.SortDirection
import ir.music.rinu.amir.core.model.sort.SortOrder
import ir.music.rinu.amir.core.vault.data.VaultItem

/**
 * How the Private Folder's lists are sorted: by what a file kept on its own still knows of itself - its name,
 * its length, when it came in, and how often it was listened to through - each tie broken by its name, as the
 * library's lists break theirs - and named by the same sections in the fast scroller's popup. Newest first until the
 * user chooses otherwise.
 */
internal object VaultSort {

    private val title = SortField.Name<VaultItem>({ it.title })

    private val orderings: Map<SortCriterion, List<SortField<VaultItem>>> = mapOf(
        SortCriterion.NAME to listOf(title),
        SortCriterion.DURATION to listOf(SortField.Number<VaultItem>(::durationSection) { it.durationMs }, title),
        SortCriterion.DATE_ADDED to listOf(SortField.Number<VaultItem>(::monthOfEpochMillisSection) { it.addedAt }, title),
        SortCriterion.PLAY_COUNT to listOf(SortField.Number<VaultItem>(NumberSection) { it.playCount.toLong() }, title),
    )

    /** What the sort sheet offers, in the order it lists them. */
    val criteria: List<SortCriterion> = orderings.keys.toList()

    /** [stored] if it is still one the folder offers, otherwise newest first. */
    fun resolve(stored: SortOrder?): SortOrder =
        stored?.takeIf { it.criterion in orderings } ?: SortOrder(SortCriterion.DATE_ADDED, SortDirection.DESCENDING)

    fun sort(items: List<VaultItem>, order: SortOrder, intelligentSorting: Boolean): List<VaultItem> =
        items.sortedByFields(orderings.getValue(order.criterion), order.direction, intelligentSorting)

    /** The section [item] sits in sorted by [order] - see [sectionOf]. */
    fun section(item: VaultItem, order: SortOrder, intelligentSorting: Boolean): String? =
        orderings.getValue(order.criterion).sectionOf(item, intelligentSorting)
}
