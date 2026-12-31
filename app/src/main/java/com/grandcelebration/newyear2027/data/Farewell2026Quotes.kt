package com.grandcelebration.newyear2027.data

import com.grandcelebration.newyear2027.model.TributeLanguage

data class EmotionalChapter(
    val chapterTag: String,
    val titleEn: String,
    val messageEn: String,
    val messageHi: String
)

object Farewell2026Quotes {

    val chapters: List<EmotionalChapter> = listOf(
        EmotionalChapter(
            chapterTag = "CHAPTER I • THE LESSONS",
            titleEn = "Thank You, 2026",
            messageEn = "For every quiet battle we fought, every tear nobody saw, and every lesson that made our heart stronger.",
            messageHi = "Shukriya 2026 — har us mushkil pal, har aansoo aur har seekh ke liye jisne humein aur mazboot banaya."
        ),
        EmotionalChapter(
            chapterTag = "CHAPTER II • THE PEOPLE",
            titleEn = "Forever Grateful",
            messageEn = "To the family, friends, and souls who stayed beside us through every storm and made us smile again.",
            messageHi = "Un sabhi apno ka dil se shukriya jo har toofan mein saath khade rahe aur chehre par muskaan laaye."
        ),
        EmotionalChapter(
            chapterTag = "CHAPTER III • LETTING GO",
            titleEn = "With Love & Peace",
            messageEn = "Tonight we release every heavy worry, heartbreak, and unfinished regret into the sky as golden light.",
            messageHi = "Aaj raat har dard, har gila-shikwa aur adhoori yaadon ko pyaar aur maafi ke saath aasmaan mein chhod dete hain."
        ),
        EmotionalChapter(
            chapterTag = "CHAPTER IV • A NEW DAWN",
            titleEn = "Hello, 2027",
            messageEn = "May 2027 bring healing, answered prayers, endless peace, and moments worth remembering forever.",
            messageHi = "Alvida 2026… Swagat hai 2027! Dua hai yeh naya saal sukoon, khushiyan aur kamyabi lekar aaye."
        )
    )

    val homeWhispersEn: List<String> = listOf(
        "Thank you, 2026 — for every lesson & quiet victory.",
        "Leaving worries in 2026, carrying love into 2027.",
        "Some chapters end with tears, yet they taught us to shine.",
        "Grateful for everyone who stayed in 2026.",
        "Goodbye 2026. Your memories live forever in our hearts."
    )

    val homeWhispersHi: List<String> = listOf(
        "Shukriya 2026 — har seekh aur har muskaan ke liye.",
        "Jo chhoot gaya use alvida, jo mila uska dil se shukriya.",
        "2026 ki yaadein dil mein, 2027 ke sapne aankhon mein.",
        "Har mushkil ke baad naya savera aata hai… Swagat 2027!",
        "Alvida 2026 — tumne jeena aur sambhalna sikhaya."
    )

    val presetLanternWishes: List<String> = listOf(
        "Shukriya 2026, har seekh ke liye ♥",
        "Thank you 2026 for my family & friends",
        "Leaving pain behind, welcoming peace in 2027",
        "2027 mein saare sapne poore hon ✨",
        "Grateful for everyone who stayed with me",
        "Forgiving the past, trusting a brighter 2027"
    )

    fun pickWhisper(index: Int, language: TributeLanguage): String {
        val en = homeWhispersEn[index % homeWhispersEn.size]
        val hi = homeWhispersHi[index % homeWhispersHi.size]
        return when (language) {
            TributeLanguage.ENGLISH -> en
            TributeLanguage.HINGLISH -> hi
            TributeLanguage.BOTH -> if (index % 2 == 0) en else hi
        }
    }

    fun formatChapterMessage(chapter: EmotionalChapter, language: TributeLanguage): String {
        return when (language) {
            TributeLanguage.ENGLISH -> chapter.messageEn
            TributeLanguage.HINGLISH -> chapter.messageHi
            TributeLanguage.BOTH -> "${chapter.messageEn}\n\n${chapter.messageHi}"
        }
    }
}
