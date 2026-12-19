package com.devekene.happyplace.data.local

data class DareWheelItem(
    val id: String,
    val shortLabel: String,
    val title: String,
    val instructions: String,
    val linkedKinkName: String,
    val pointsReward: Int = 15
)

data class PromptCardItem(
    val id: String,
    val type: String, // "Truth", "Tease", "Fantasy"
    val prompt: String,
    val followUp: String
)

data class BratConsequenceItem(
    val id: String,
    val title: String,
    val detail: String,
    val linkedKinkName: String
)

object PlayCatalog {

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
        PromptCardItem(
            id = "p1",
            type = "Fantasy",
            prompt = "Describe the exact moment you surrender control in your hottest candlelit fantasy.",
            followUp = "Save this to your Sexual Fantasies or whisper it to Master."
        ),
        PromptCardItem(
            id = "p2",
            type = "Tease",
            prompt = "What outfit, fabric, or color makes you feel irresistibly naughty the instant you put it on?",
            followUp = "Plan it on your Ritual Calendar or add a blurred photo to your Vault."
        ),
        PromptCardItem(
            id = "p3",
            type = "Truth",
            prompt = "What words of praise from Master make your knees go weak every single time?",
            followUp = "Share your favorite praise phrases so Master knows what melts you."
        ),
        PromptCardItem(
            id = "p4",
            type = "Tease",
            prompt = "If Master gave you a secret 10-minute assignment tonight, what would you secretly hope it is?",
            followUp = "Send your hint directly to Master in private chat."
        ),
        PromptCardItem(
            id = "p5",
            type = "Fantasy",
            prompt = "Blindfolded, silk-bound, or kneeling by candlelight—which sensory scene are you craving most right now?",
            followUp = "Add it to your Fantasies list to keep track of your desires."
        ),
        PromptCardItem(
            id = "p6",
            type = "Truth",
            prompt = "When your bratty side comes out, what playful reaction are you really hoping to earn?",
            followUp = "Adjust your Brat Meter and draw a playful task from the Consequence Jar."
        ),
        PromptCardItem(
            id = "p7",
            type = "Fantasy",
            prompt = "Imagine a weekend sanctuary with zero distractions—describe the first 30 minutes of your ideal scene.",
            followUp = "Save it privately so you and Master can build it together."
        ),
        PromptCardItem(
            id = "p8",
            type = "Truth",
            prompt = "After an intense, breathless scene, what exact aftercare ritual makes you feel safest and most cherished?",
            followUp = "Make sure your aftercare wishes are saved in your Profile."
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

    fun filterSafeDares(checklist: List<KinkChecklistEntity>): List<DareWheelItem> {
        val hardLimits = checklist
            .filter { it.status == KinkConsentStatus.HARD_LIMIT.name }
            .map { it.name.lowercase() }
            .toSet()
        val safe = dareWheelItems.filter { it.linkedKinkName.lowercase() !in hardLimits }
        return if (safe.isNotEmpty()) safe else listOf(dareWheelItems.first())
    }

    fun filterSafeConsequences(checklist: List<KinkChecklistEntity>): List<BratConsequenceItem> {
        val hardLimits = checklist
            .filter { it.status == KinkConsentStatus.HARD_LIMIT.name }
            .map { it.name.lowercase() }
            .toSet()
        val safe = bratConsequences.filter { it.linkedKinkName.lowercase() !in hardLimits }
        return if (safe.isNotEmpty()) safe else listOf(bratConsequences.first())
    }
}
