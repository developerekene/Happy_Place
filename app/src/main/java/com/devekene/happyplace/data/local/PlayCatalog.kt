package com.devekene.happyplace.data.local

data class DareWheelItem(
    val id: String,
    val shortLabel: String,
    val title: String,
    val instructions: String,
    val linkedKinkName: String,
    val pointsReward: Int = 15,
    val isCustom: Boolean = true
)

data class BratConsequenceItem(
    val id: String,
    val title: String,
    val detail: String,
    val linkedKinkName: String,
    val isCustom: Boolean = true
)

object PlayCatalog {

    val vaultFolders: List<String> = listOf("All", "Boudoir", "Outfits", "Lingerie", "For Master")

    val moodOptions: List<String> = listOf(
        "Playful",
        "Bratty",
        "Eager",
        "Craving Praise",
        "Subspace",
        "Need Aftercare"
    )

    fun filterSafeDares(
        checklist: List<KinkChecklistEntity>,
        customItems: List<CustomPlayItemEntity> = emptyList()
    ): List<DareWheelItem> {
        val hardLimits = checklist
            .filter { it.status == KinkConsentStatus.HARD_LIMIT.name }
            .map { it.name.lowercase() }
            .toSet()
        return customItems
            .filter { it.itemType == "DARE" }
            .map {
                DareWheelItem(
                    id = "custom_dare_${it.id}",
                    shortLabel = it.title.take(10),
                    title = it.title,
                    instructions = it.instructions,
                    linkedKinkName = it.linkedKinkName,
                    pointsReward = it.pointsReward,
                    isCustom = true
                )
            }
            .filter { it.linkedKinkName.lowercase() !in hardLimits }
    }

    fun filterSafeConsequences(
        checklist: List<KinkChecklistEntity>,
        customItems: List<CustomPlayItemEntity> = emptyList()
    ): List<BratConsequenceItem> {
        val hardLimits = checklist
            .filter { it.status == KinkConsentStatus.HARD_LIMIT.name }
            .map { it.name.lowercase() }
            .toSet()
        return customItems
            .filter { it.itemType == "CONSEQUENCE" }
            .map {
                BratConsequenceItem(
                    id = "custom_brat_${it.id}",
                    title = it.title,
                    detail = it.instructions,
                    linkedKinkName = it.linkedKinkName,
                    isCustom = true
                )
            }
            .filter { it.linkedKinkName.lowercase() !in hardLimits }
    }
}
