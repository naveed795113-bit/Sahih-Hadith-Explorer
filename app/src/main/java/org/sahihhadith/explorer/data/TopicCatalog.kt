package org.sahihhadith.explorer.data

data class HadithTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val subtopics: List<String>
)

object TopicCatalog {
    val topics = listOf(
        HadithTopic("salah","Prayer (Salah)","Obligation, method and virtues of prayer", listOf("Obligation of Salah","Virtues and rewards","Conditions of prayer","Times of prayer","Wudu and purification","Adhan and Iqamah","Congregational prayer","Imam and following the Imam","Opening Takbir and recitation","Qiyam and standing","Ruku","Sujud","Tashahhud and sitting","Salam","Sunnah and voluntary prayers","Witr and Tahajjud","Jumu'ah prayer","Eid prayer","Prayer during travel","Missed prayers","Mistakes in prayer")),
        HadithTopic("purification","Purification","Taharah, cleanliness and ablution", listOf("Importance of purification","Wudu","Ghusl","Tayammum","Wiping over footwear","Menstruation and postnatal bleeding","Cleanliness and impurities","Siwak")),
        HadithTopic("iman","Faith (Iman)","Belief and foundations of faith", listOf("Pillars of Islam","Pillars of Iman","Tawheed","Shirk and its warnings","Angels","Revealed books","Prophets","Day of Judgement","Qadr","Signs of faith")),
        HadithTopic("quran","Quran","Recitation, learning and reflection", listOf("Virtues of the Quran","Learning and teaching","Recitation","Tajweed","Memorisation","Tafsir and reflection","Surahs and their virtues")),
        HadithTopic("fasting","Fasting (Sawm)","Ramadan and voluntary fasting", listOf("Obligation of fasting","Moon sighting","Intention and suhoor","Iftar","Things that invalidate fasting","Exemptions","Laylat al-Qadr","I'tikaf","Voluntary fasts")),
        HadithTopic("zakat","Zakat and Charity","Obligatory charity and voluntary giving", listOf("Obligation of Zakat","Nisab and eligible wealth","Recipients of Zakat","Sadaqah","Giving secretly","Endowments and ongoing charity")),
        HadithTopic("hajj","Hajj and Umrah","Pilgrimage rites and conduct", listOf("Obligation of Hajj","Ihram","Talbiyah","Tawaf","Sa'i","Arafah","Muzdalifah and Mina","Sacrifice","Umrah")),
        HadithTopic("dua","Dua and Dhikr","Supplication and remembrance", listOf("Etiquette of dua","Times when dua is accepted","Morning and evening adhkar","Tasbih and tahmid","Seeking forgiveness","Ruqyah")),
        HadithTopic("character","Character and Manners","Personal conduct and social ethics", listOf("Truthfulness","Trustworthiness","Patience","Gratitude","Humility","Mercy","Neighbours","Parents","Maintaining family ties","Backbiting and slander","Anger and forgiveness")),
        HadithTopic("family","Marriage and Family","Marriage, rights and family life", listOf("Marriage","Spousal rights","Divorce","Children and upbringing","Parents' rights","Family ties","Orphans")),
        HadithTopic("trade","Business and Trade","Transactions, earning and financial conduct", listOf("Permissible earnings","Honesty in trade","Interest (Riba)","Debt and repayment","Contracts","Weights and measures","Prohibited transactions")),
        HadithTopic("hereafter","Death and Hereafter","Death, resurrection and the afterlife", listOf("Remembrance of death","Sickness and visiting the ill","Funerals","Grave and Barzakh","Resurrection","Accountability","Paradise","Hellfire")),
        HadithTopic("other","Other source chapters","Imported chapters not assigned to a subject category are grouped by their original chapter heading", emptyList())
    )
    val grades = listOf("Sahih","Hasan","Da'if","Mawdu","Unverified")
    val collections = listOf("Sahih al-Bukhari","Sahih Muslim","Sunan Abi Dawud","Jami' at-Tirmidhi","Sunan an-Nasa'i","Sunan Ibn Majah","Muwatta Malik")
}
