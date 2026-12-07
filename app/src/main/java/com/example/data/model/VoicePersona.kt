package com.example.data.model

enum class VoiceCategory(val label: String, val iconEmoji: String) {
    BOY_CREATORS("👦 Boy Voices (Reels)", "👦"),
    ALL("🎙️ All Voices", "🎙️"),
    VIRAL_REEL("🔥 Viral Creators", "🔥"),
    GEMINI_AI("✨ Gemini Neural AI", "✨")
}

data class VoiceDeliveryTone(
    val id: String,
    val label: String,
    val iconEmoji: String,
    val rateModifier: Float,
    val pitchModifier: Float
) {
    companion object {
        val ALL = listOf(
            VoiceDeliveryTone("viral", "Viral Reel", "🔥", 1.12f, 1.05f),
            VoiceDeliveryTone("energetic", "High Energy", "⚡", 1.20f, 1.15f),
            VoiceDeliveryTone("sarcastic", "Sarcastic Rant", "😏", 1.10f, 1.02f),
            VoiceDeliveryTone("dramatic", "Dramatic", "🎬", 0.92f, 0.88f),
            VoiceDeliveryTone("cinematic", "Cinematic", "🍿", 0.90f, 0.85f),
            VoiceDeliveryTone("casual", "Casual Story", "☕", 1.00f, 1.00f),
            VoiceDeliveryTone("hype", "Hype / Hook", "🚀", 1.25f, 1.10f)
        )
    }
}

data class VoicePersona(
    val id: String,
    val name: String,
    val roleDesc: String,
    val gender: String,
    val badge: String,
    val avatarColor: Long,
    val defaultRate: Float = 1.08f,
    val defaultPitch: Float = 1.0f,
    val isGeminiVoice: Boolean = false,
    val geminiVoiceName: String = "",
    val category: VoiceCategory = VoiceCategory.ALL,
    val isBoyVoice: Boolean = false,
    val vibeTag: String = "Creator",
    val preferredLocale: String = "en-US",
    val sampleQuote: String = ""
) {
    companion object {
        val ALL = listOf(
            // --- 1. SIGNATURE BOY REEL VOICES (Inspired by reference video) ---
            VoicePersona(
                id = "boy_kabir_desireel",
                name = "Kabir (Desi Boy)",
                roleDesc = "Exact reference video style: relatable Indian boy monologue, sarcastic, punchy & expressive",
                gender = "Male",
                badge = "Ref Video Vibe",
                avatarColor = 0xFFF59E0B, // Amber
                defaultRate = 1.14f,
                defaultPitch = 1.05f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Ghar Ka Ladka",
                preferredLocale = "hi-IN",
                sampleQuote = "Aur main ghar ka vo ladka hun jiske bahar jaate hi ghar walon ki 50 se 100 calls aane lagengi!"
            ),
            VoicePersona(
                id = "boy_aarav_anime",
                name = "Aarav (Anime Boy)",
                roleDesc = "High-energy expressive anime reel protagonist, dramatic reactions and passionate rants",
                gender = "Male",
                badge = "Anime Dub",
                avatarColor = 0xFF8B5CF6, // Violet
                defaultRate = 1.18f,
                defaultPitch = 1.12f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Anime Protagonist",
                preferredLocale = "hi-IN",
                sampleQuote = "Ye impossible hai! Ab main is situation ko apne dum par handle karke dikhaunga!"
            ),
            VoicePersona(
                id = "boy_rohan_college",
                name = "Rohan (College Guy)",
                roleDesc = "Effortless, funny storytelling about hostel life, exams, and broke engineering student struggles",
                gender = "Male",
                badge = "Hostel Life",
                avatarColor = 0xFF06B6D4, // Cyan
                defaultRate = 1.08f,
                defaultPitch = 0.98f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Desi College",
                preferredLocale = "hi-IN",
                sampleQuote = "Exam kal subah aath baje hai, aur main abhi tak subject ka naam search kar raha hun!"
            ),
            VoicePersona(
                id = "boy_vivaan_sarcastic",
                name = "Vivaan (Sarcastic Rant)",
                roleDesc = "Deadpan witty complaints about daily family drama and hilarious relatable moments",
                gender = "Male",
                badge = "Sarcasm Master",
                avatarColor = 0xFFEC4899, // Pink
                defaultRate = 1.10f,
                defaultPitch = 1.02f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Sarcastic Rant",
                preferredLocale = "hi-IN",
                sampleQuote = "Ghar se bahar jaate hi aise call karenge jaise meri vajah se koi desh ka budget ruka pada ho!"
            ),
            VoicePersona(
                id = "boy_aryan_gamer",
                name = "Aryan (Gamer Boy)",
                roleDesc = "Fast, energetic, high adrenaline gaming clips, clutch hooks and clutch streamer reactions",
                gender = "Male",
                badge = "Gamer Clutches",
                avatarColor = 0xFF10B981, // Emerald
                defaultRate = 1.24f,
                defaultPitch = 1.14f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Hype Gamer",
                preferredLocale = "en-IN",
                sampleQuote = "Bro wait till the end! How did I even survive that insane 1v4 clutch in the final circle?!"
            ),
            VoicePersona(
                id = "boy_dev_tech",
                name = "Dev (Tech Explainer)",
                roleDesc = "Crisp, modern, punchy explanatory delivery for AI tools, shortcuts and student lifehacks",
                gender = "Male",
                badge = "Tech Hacks",
                avatarColor = 0xFF3B82F6, // Blue
                defaultRate = 1.16f,
                defaultPitch = 0.96f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Tech Explainer",
                preferredLocale = "en-IN",
                sampleQuote = "Save this reel right now! These 3 AI websites will do your homework and assignments in 10 seconds."
            ),
            VoicePersona(
                id = "boy_kunal_teen",
                name = "Kunal (Teen / School)",
                roleDesc = "Youthful, mischievous, energetic school boy voice for funny childhood nostalgia reels",
                gender = "Male",
                badge = "Teen Boy",
                avatarColor = 0xFFF97316, // Orange
                defaultRate = 1.16f,
                defaultPitch = 1.22f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "School Boy",
                preferredLocale = "hi-IN",
                sampleQuote = "Maine bola homework ghar pe bhool gaya, teacher ne bola register kholke dikhao!"
            ),
            VoicePersona(
                id = "boy_yash_hustle",
                name = "Yash (Hustle & Gym)",
                roleDesc = "Punchy, disciplined, motivational delivery for workout reels and self-improvement shorts",
                gender = "Male",
                badge = "Gym Grind",
                avatarColor = 0xFFEF4444, // Red
                defaultRate = 1.12f,
                defaultPitch = 0.92f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Hustle Boy",
                preferredLocale = "en-IN",
                sampleQuote = "Nobody cares about your excuses. Wake up at 5 AM, hit the gym, and build your discipline."
            ),
            VoicePersona(
                id = "boy_samir_midnight",
                name = "Samir (Midnight POV)",
                roleDesc = "Gentle, calm, warm aesthetic storyteller for emotional thoughts and late-night aesthetic reels",
                gender = "Male",
                badge = "Aesthetic POV",
                avatarColor = 0xFF6366F1, // Indigo
                defaultRate = 0.96f,
                defaultPitch = 0.90f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Midnight Story",
                preferredLocale = "hi-IN",
                sampleQuote = "Kabhi kabhi raat ke 2 baje akele baithkar socho toh pata chalta hai ki hum kitna aage aa gaye."
            ),
            VoicePersona(
                id = "boy_rishi_meme",
                name = "Rishi (Meme & Slang)",
                roleDesc = "Rapid-fire Gen-Z slang, witty comic timing, pop culture commentary and viral audio dubs",
                gender = "Male",
                badge = "Viral Slang",
                avatarColor = 0xFF14B8A6, // Teal
                defaultRate = 1.22f,
                defaultPitch = 1.08f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Meme King",
                preferredLocale = "hi-IN",
                sampleQuote = "Bro ne socha tha cool aesthetic reel banayega, par background me mummy ne sabzi laane ko bol diya!"
            ),
            VoicePersona(
                id = "boy_arjun_mystery",
                name = "Arjun (Mystery Reel)",
                roleDesc = "Gripping, suspenseful narrative voice for crime stories, thriller facts, and plot twist storytelling",
                gender = "Male",
                badge = "Thriller Facts",
                avatarColor = 0xFF475569, // Slate
                defaultRate = 1.04f,
                defaultPitch = 0.95f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Mystery Story",
                preferredLocale = "hi-IN",
                sampleQuote = "Ek aisi mysterious ghatna jiska explanation aaj tak duniya ke kisi scientist ke paas nahi hai!"
            ),
            VoicePersona(
                id = "boy_neil_vlogger",
                name = "Neil (Daily Vlogger)",
                roleDesc = "Friendly, conversational daily life vlogger boy voice, upbeat and easygoing narrative cadence",
                gender = "Male",
                badge = "Daily Vlogger",
                avatarColor = 0xFFEAB308, // Gold
                defaultRate = 1.06f,
                defaultPitch = 1.02f,
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Daily Vlog",
                preferredLocale = "en-IN",
                sampleQuote = "Welcome back to day 47 of romanticizing my normal life and searching for the best chai in the city!"
            ),
            VoicePersona(
                id = "gemini_puck",
                name = "Puck (Gemini AI Boy)",
                roleDesc = "Playful, expressive, animated boy voice synthesized by Google Gemini Neural AI",
                gender = "Male",
                badge = "Gemini AI",
                avatarColor = 0xFF4F46E5,
                defaultRate = 1.08f,
                defaultPitch = 1.04f,
                isGeminiVoice = true,
                geminiVoiceName = "Puck",
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Neural AI Boy",
                sampleQuote = "What is up everyone! Let us create an unforgettable viral reel today!"
            ),
            VoicePersona(
                id = "gemini_charon",
                name = "Charon (Gemini Guy)",
                roleDesc = "Confident, sharp, tech-savvy guy voice synthesized by Google Gemini Neural AI",
                gender = "Male",
                badge = "Gemini AI",
                avatarColor = 0xFF0284C7,
                defaultRate = 1.05f,
                defaultPitch = 0.98f,
                isGeminiVoice = true,
                geminiVoiceName = "Charon",
                category = VoiceCategory.BOY_CREATORS,
                isBoyVoice = true,
                vibeTag = "Gemini Creator",
                sampleQuote = "Here is the exact blueprint you need to automate your content creation workflow."
            ),

            // --- 2. CLASSIC & PRO REEL NARRATORS ---
            VoicePersona(
                id = "adam_hormozi",
                name = "Adam",
                roleDesc = "Bold, authoritative voice for high-impact hooks & business reels",
                gender = "Male",
                badge = "Hormozi Style",
                avatarColor = 0xFF8B5CF6,
                defaultRate = 1.12f,
                defaultPitch = 0.90f,
                category = VoiceCategory.VIRAL_REEL,
                vibeTag = "Business Hook"
            ),
            VoicePersona(
                id = "rachel_viral",
                name = "Rachel",
                roleDesc = "Energetic, clear and friendly reel narration voice",
                gender = "Female",
                badge = "Reel Favorite",
                avatarColor = 0xFFEC4899,
                defaultRate = 1.10f,
                defaultPitch = 1.15f,
                category = VoiceCategory.VIRAL_REEL,
                vibeTag = "Vibrant Host"
            ),
            VoicePersona(
                id = "antoni_story",
                name = "Antoni",
                roleDesc = "Confident, smooth pacing with clear articulation",
                gender = "Male",
                badge = "Storyteller",
                avatarColor = 0xFF06B6D4,
                defaultRate = 1.05f,
                defaultPitch = 0.98f,
                category = VoiceCategory.VIRAL_REEL,
                vibeTag = "Documentary"
            ),
            VoicePersona(
                id = "bella_aesthetic",
                name = "Bella",
                roleDesc = "Soft, warm and engaging lifestyle narration",
                gender = "Female",
                badge = "Vlogger",
                avatarColor = 0xFFF59E0B,
                defaultRate = 1.00f,
                defaultPitch = 1.08f,
                category = VoiceCategory.VIRAL_REEL,
                vibeTag = "Lifestyle"
            ),
            VoicePersona(
                id = "josh_deep",
                name = "Josh",
                roleDesc = "Deep, resonant cinematic voice for documentaries",
                gender = "Male",
                badge = "Cinematic",
                avatarColor = 0xFF6366F1,
                defaultRate = 0.95f,
                defaultPitch = 0.80f,
                category = VoiceCategory.VIRAL_REEL,
                vibeTag = "Deep Cinema"
            ),
            VoicePersona(
                id = "sam_tech",
                name = "Sam",
                roleDesc = "Fast, punchy delivery for tech hacks & top-3 lists",
                gender = "Male",
                badge = "Fast Tech",
                avatarColor = 0xFF10B981,
                defaultRate = 1.20f,
                defaultPitch = 1.02f,
                category = VoiceCategory.VIRAL_REEL,
                vibeTag = "Speed Hack"
            ),
            VoicePersona(
                id = "gemini_fenrir",
                name = "Fenrir (Gemini)",
                roleDesc = "Deep, rich cinematic narrator from Google Gemini",
                gender = "Male",
                badge = "Gemini AI",
                avatarColor = 0xFF0284C7,
                defaultRate = 0.98f,
                defaultPitch = 0.95f,
                isGeminiVoice = true,
                geminiVoiceName = "Fenrir",
                category = VoiceCategory.GEMINI_AI,
                vibeTag = "Deep Voice"
            ),
            VoicePersona(
                id = "gemini_kore",
                name = "Kore (Gemini)",
                roleDesc = "Warm, balanced natural studio speech from Google Gemini",
                gender = "Female",
                badge = "Gemini AI",
                avatarColor = 0xFFD946EF,
                defaultRate = 1.02f,
                defaultPitch = 1.0f,
                isGeminiVoice = true,
                geminiVoiceName = "Kore",
                category = VoiceCategory.GEMINI_AI,
                vibeTag = "Warm Natural"
            )
        )

        /**
         * Filtered list of all Boy Voices (14 distinct personas)
         */
        val BOY_VOICES = ALL.filter { it.isBoyVoice }
    }
}
