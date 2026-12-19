package com.devekene.happyplace.data.local

data class DareWheelItem(
    val id: String,
    val shortLabel: String,
    val title: String,
    val instructions: String,
    val linkedKinkName: String,
    val pointsReward: Int = 15,
    val isCustom: Boolean = false
)

enum class PromptIntensity(val label: String) {
    SOFT_ROMANTIC("Soft & Romantic"),
    PLAYFUL_BRAT("Playful Brat"),
    DEEP_SUBMISSION("Deep Submission"),
    NAUGHTY_AFTER_DARK("Naughty After Dark")
}

data class PromptCardItem(
    val id: String,
    val type: String, // "Truth", "Tease", "Fantasy"
    val intensity: PromptIntensity,
    val prompt: String,
    val followUp: String
)

data class BratConsequenceItem(
    val id: String,
    val title: String,
    val detail: String,
    val linkedKinkName: String,
    val isCustom: Boolean = false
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

    val dareWheelItems: List<DareWheelItem> = listOf(
        DareWheelItem(
            id = "dare_praise",
            shortLabel = "Praise Note",
            title = "Whispered Praise Confession",
            instructions = "Send Master one honest confession about what made you blush or feel most submissive today.",
            linkedKinkName = "Praise & Degradation",
            pointsReward = 15
        ),
        DareWheelItem(
            id = "dare_blindfold",
            shortLabel = "Blindfold",
            title = "5-Minute Sensory Surrender",
            instructions = "Put on a soft blindfold or close your eyes for 5 minutes and trace your own collarbone slowly while breathing deeply.",
            linkedKinkName = "Sensory Deprivation",
            pointsReward = 20
        ),
        DareWheelItem(
            id = "dare_kneel",
            shortLabel = "Kneel",
            title = "Devoted Kneeling Pose",
            instructions = "Kneel comfortably on a cushion with hands behind your back for 3 quiet minutes and focus on your breathing.",
            linkedKinkName = "Obedience Rituals",
            pointsReward = 15
        ),
        DareWheelItem(
            id = "dare_silk",
            shortLabel = "Silk Tease",
            title = "Crimson Silk Tease Photo",
            instructions = "Take a tasteful, teasing close-up photo (neck, ribbon, lace, or shadows) and save it blurred in your Sensual Vault.",
            linkedKinkName = "Silk & Soft Bondage",
            pointsReward = 20
        ),
        DareWheelItem(
            id = "dare_whisper",
            shortLabel = "Whisper",
            title = "30-Second Voice Whisper",
            instructions = "Record a soft, breathy 15-second voice note describing your favorite fantasy scene for Master.",
            linkedKinkName = "Dirty Talk & Whispers",
            pointsReward = 20
        ),
        DareWheelItem(
            id = "dare_edging",
            shortLabel = "Patience",
            title = "Anticipation & Edge Check-In",
            instructions = "Wait 10 full minutes without touching yourself while writing down every naughty thought that crosses your mind.",
            linkedKinkName = "Tease & Denial",
            pointsReward = 25
        ),
        DareWheelItem(
            id = "dare_collar",
            shortLabel = "Collar",
            title = "Evening Collar Moment",
            instructions = "Wear your favorite choker, ribbon, or collar around your room tonight as a private reminder of your submission.",
            linkedKinkName = "Collaring & Ownership",
            pointsReward = 15
        ),
        DareWheelItem(
            id = "dare_roleplay",
            shortLabel = "Roleplay",
            title = "Midnight Roleplay Pitch",
            instructions = "Write a 3-sentence opening to a seductive roleplay scene you would love to act out with Master.",
            linkedKinkName = "Intimate Roleplay",
            pointsReward = 20
        )
    )

    val promptDeck: List<PromptCardItem> = listOf(
        // Soft & Romantic
        PromptCardItem(
            id = "p_soft_1",
            type = "Truth",
            intensity = PromptIntensity.SOFT_ROMANTIC,
            prompt = "What words of praise from Master make your knees go weak every single time?",
            followUp = "Share your favorite praise phrases so Master knows what melts you."
        ),
        PromptCardItem(
            id = "p_soft_2",
            type = "Truth",
            intensity = PromptIntensity.SOFT_ROMANTIC,
            prompt = "After an intense, breathless scene, what exact aftercare ritual makes you feel safest and most cherished?",
            followUp = "Make sure your aftercare wishes are saved in your Scene Agreement."
        ),
        PromptCardItem(
            id = "p_soft_3",
            type = "Fantasy",
            intensity = PromptIntensity.SOFT_ROMANTIC,
            prompt = "Describe a slow, candlelit evening where Master unhurriedly takes care of every detail for you.",
            followUp = "Save it to your Sexual Fantasies or whisper it to Master."
        ),
        // Playful Brat
        PromptCardItem(
            id = "p_brat_1",
            type = "Truth",
            intensity = PromptIntensity.PLAYFUL_BRAT,
            prompt = "When your bratty side comes out, what playful reaction are you secretly hoping to earn from Master?",
            followUp = "Adjust your Brat Meter and draw a playful task from the Consequence Jar."
        ),
        PromptCardItem(
            id = "p_brat_2",
            type = "Tease",
            intensity = PromptIntensity.PLAYFUL_BRAT,
            prompt = "What cheeky remark would you dare whisper to Master knowing a playful consequence is coming next?",
            followUp = "Send a teasing hint in private chat."
        ),
        PromptCardItem(
            id = "p_brat_3",
            type = "Tease",
            intensity = PromptIntensity.PLAYFUL_BRAT,
            prompt = "What outfit or lace detail makes you feel irresistibly bold the instant you put it on?",
            followUp = "Add it to your Outfits folder in the Sensual Vault so Master can pick it."
        ),
        // Deep Submission
        PromptCardItem(
            id = "p_sub_1",
            type = "Truth",
            intensity = PromptIntensity.DEEP_SUBMISSION,
            prompt = "What daily protocol or ritual helps your mind drop deepest into peaceful, devoted subspace?",
            followUp = "Schedule it on your Ritual Calendar to build your Obedience Streak."
        ),
        PromptCardItem(
            id = "p_sub_2",
            type = "Fantasy",
            intensity = PromptIntensity.DEEP_SUBMISSION,
            prompt = "Describe the exact feeling of kneeling at Master's feet with zero distractions and complete trust.",
            followUp = "Save it to your Fantasies or reflect on it in your evening check-in."
        ),
        PromptCardItem(
            id = "p_sub_3",
            type = "Tease",
            intensity = PromptIntensity.DEEP_SUBMISSION,
            prompt = "If Master controlled your entire Saturday evening from 8 PM to midnight, what would you crave most?",
            followUp = "Share your answer directly with Master."
        ),
        // Naughty After Dark
        PromptCardItem(
            id = "p_dark_1",
            type = "Fantasy",
            intensity = PromptIntensity.NAUGHTY_AFTER_DARK,
            prompt = "Blindfolded, silk-bound, or guided purely by Master's voice—which naughty sensory scene are you craving tonight?",
            followUp = "Save it to your Sexual Fantasies and check your Yes/Maybe/No list."
        ),
        PromptCardItem(
            id = "p_dark_2",
            type = "Tease",
            intensity = PromptIntensity.NAUGHTY_AFTER_DARK,
            prompt = "If Master gave you a secret 10-minute naughty assignment right now, what would make your heart race fastest?",
            followUp = "Send a breathy voice whisper to Master."
        ),
        PromptCardItem(
            id = "p_dark_3",
            type = "Fantasy",
            intensity = PromptIntensity.NAUGHTY_AFTER_DARK,
            prompt = "Describe the hottest forbidden roleplay scenario you've imagined but haven't confessed yet.",
            followUp = "Save it privately or send it straight to Master's chat."
        )
    )

    val bratConsequences: List<BratConsequenceItem> = listOf(
        BratConsequenceItem(
            id = "brat_1",
            title = "Write 5 Sweet Lines",
            detail = "Write \"I adore being Master's good submissive\" 5 times in a private message to Master.",
            linkedKinkName = "Obedience Rituals"
        ),
        BratConsequenceItem(
            id = "brat_2",
            title = "Corner Kneel & Deep Breaths",
            detail = "Kneel quietly for 2 minutes with hands resting on your thighs and zero sassy remarks.",
            linkedKinkName = "Obedience Rituals"
        ),
        BratConsequenceItem(
            id = "brat_3",
            title = "Confess a Secret Craving",
            detail = "Admit one naughty desire you were too shy to say out loud earlier today.",
            linkedKinkName = "Dirty Talk & Whispers"
        ),
        BratConsequenceItem(
            id = "brat_4",
            title = "Sensual Tease Tribute",
            detail = "Capture a classy, blurred boudoir tease photo and lock it into your Sensual Vault.",
            linkedKinkName = "Silk & Soft Bondage"
        ),
        BratConsequenceItem(
            id = "brat_5",
            title = "Hands-Off Patience",
            detail = "Keep your hands completely off yourself for the next 15 minutes while letting anticipation build.",
            linkedKinkName = "Tease & Denial"
        ),
        BratConsequenceItem(
            id = "brat_6",
            title = "Earn Praise Back",
            detail = "Complete one Timed Tease Challenge without pausing early to lower your Brat Meter.",
            linkedKinkName = "Praise & Degradation"
        )
    )

    fun promptsForIntensity(intensity: PromptIntensity): List<PromptCardItem> =
        promptDeck.filter { it.intensity == intensity }.ifEmpty { promptDeck }

    fun filterSafeDares(
        checklist: List<KinkChecklistEntity>,
        customItems: List<CustomPlayItemEntity> = emptyList()
    ): List<DareWheelItem> {
        val hardLimits = checklist
            .filter { it.status == KinkConsentStatus.HARD_LIMIT.name }
            .map { it.name.lowercase() }
            .toSet()
        val customDares = customItems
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
        val combined = customDares + dareWheelItems
        val safe = combined.filter { it.linkedKinkName.lowercase() !in hardLimits }
        return if (safe.isNotEmpty()) safe else listOf(dareWheelItems.first())
    }

    fun filterSafeConsequences(
        checklist: List<KinkChecklistEntity>,
        customItems: List<CustomPlayItemEntity> = emptyList()
    ): List<BratConsequenceItem> {
        val hardLimits = checklist
            .filter { it.status == KinkConsentStatus.HARD_LIMIT.name }
            .map { it.name.lowercase() }
            .toSet()
        val customConsequences = customItems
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
        val combined = customConsequences + bratConsequences
        val safe = combined.filter { it.linkedKinkName.lowercase() !in hardLimits }
        return if (safe.isNotEmpty()) safe else listOf(bratConsequences.first())
    }
}
