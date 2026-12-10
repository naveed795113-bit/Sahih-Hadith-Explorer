package org.sahihhadith.explorer

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.sahihhadith.explorer.data.TopicCatalog
import org.sahihhadith.explorer.data.HadithCorpusImporter
import org.sahihhadith.explorer.data.readerText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

private val Forest = Color(0xFF123C32)
private val Gold = Color(0xFFC5A45D)
private val Paper = Color(0xFFF6F3EA)
private val Ink = Color(0xFF202923)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SahihHadithApp(applicationContext) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SahihHadithApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("reader_settings", Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font", 1f)) }
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf<String?>(null) }
    var selectedSubtopic by remember { mutableStateOf<String?>(null) }
    var selectedGrade by remember { mutableStateOf<String?>(null) }
    var selectedCollection by remember { mutableStateOf<String?>(null) }
    var selectedRecord by remember { mutableStateOf<org.sahihhadith.explorer.data.HadithRecord?>(null) }
    var corpus by remember { mutableStateOf<List<org.sahihhadith.explorer.data.HadithRecord>>(emptyList()) }
    var corpusStatus by remember { mutableStateOf("No corpus imported yet. Import a verified JSON dataset to populate the library.") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(context) {
        corpus = withContext(Dispatchers.IO) {
            runCatching {
                context.openFileInput("hadith-corpus.json").bufferedReader().use { HadithCorpusImporter.parse(it).records }
            }.getOrElse {
                runCatching { context.assets.open("hadith-corpus.json").bufferedReader().use { HadithCorpusImporter.parse(it).records } }.getOrDefault(emptyList())
            }
        }
        if (corpus.isNotEmpty()) corpusStatus = "Loaded ${corpus.size} Hadith records for offline reading."
    }
    val corpusPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            corpusStatus = "Validating corpus…"
            val result = withContext(Dispatchers.IO) {
                val pendingFile = context.getFileStreamPath("hadith-corpus.pending")
                val corpusFile = context.getFileStreamPath("hadith-corpus.json")
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        pendingFile.outputStream().use { output -> input.copyTo(output) }
                    } ?: error("Could not read the selected file.")
                    val parsed = pendingFile.inputStream().bufferedReader().use { HadithCorpusImporter.parse(it) }
                    if (corpusFile.exists() && !corpusFile.delete()) error("Could not replace the existing corpus.")
                    if (!pendingFile.renameTo(corpusFile)) {
                        pendingFile.copyTo(corpusFile, overwrite = true)
                        pendingFile.delete()
                    }
                    parsed
                }.onFailure { pendingFile.delete() }
            }
            result.onSuccess { parsed ->
                corpus = parsed.records
                corpusStatus = "Imported ${parsed.records.size} records; rejected ${parsed.rejected.size}. Dataset: ${parsed.datasetId}"
            }.onFailure { error -> corpusStatus = "Import failed: ${error.message ?: "Invalid dataset"}" }
        }
    }
    androidx.activity.compose.BackHandler(enabled = selectedRecord != null || selectedSubtopic != null || selectedTopic != null || selectedGrade != null || selectedCollection != null) {
        when {
            selectedRecord != null -> selectedRecord = null
            selectedSubtopic != null -> selectedSubtopic = null
            selectedTopic != null -> selectedTopic = null
            selectedGrade != null -> selectedGrade = null
            selectedCollection != null -> selectedCollection = null
        }
    }
    val saved = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("saved", emptySet()) ?: emptySet()) } }
    val bg = if (dark) Color(0xFF101B18) else Paper
    val surface = if (dark) Color(0xFF1B2A25) else Color.White
    val text = if (dark) Color(0xFFF2F0E8) else Ink
    val muted = if (dark) Color(0xFFB8C3BC) else Color(0xFF69736D)

    MaterialTheme(colorScheme = if (dark) darkColorScheme(primary=Color(0xFF9CC7A9), secondary=Gold, background=bg, surface=surface) else lightColorScheme(primary=Forest, secondary=Gold, background=bg, surface=surface)) {
        Scaffold(
            containerColor = bg,
            topBar = {
                TopAppBar(
                    title = { Column {
                        Text("SAHIH HADITH EXPLORER", fontWeight=FontWeight.Bold, letterSpacing=1.sp, fontSize=16.sp)
                        Text("Topic-wise • Source-first • Offline-ready", fontSize=10.sp, color=Gold)
                    } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor=Forest, titleContentColor=Color.White)
                )
            },
            bottomBar = {
                NavigationBar(containerColor=surface) {
                    val tabs = listOf("Home","Topics","Search","Quran","Saved","Settings")
                    val icons = listOf(Icons.Default.Home,Icons.Default.MenuBook,Icons.Default.Search,Icons.Default.AutoStories,Icons.Default.Bookmarks,Icons.Default.Settings)
                    tabs.forEachIndexed { i, label ->
                        NavigationBarItem(selected=tab==label, onClick={ tab=label; selectedTopic=null; selectedSubtopic=null; selectedGrade=null; selectedCollection=null }, icon={ Icon(icons[i], contentDescription=label) }, label={ Text(label, fontSize=10.sp) })
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                selectedRecord != null -> HadithReaderScreen(selectedRecord!!, saved.contains(selectedRecord!!.id), text, muted, fontScale, { selectedRecord=null }, { record -> if(saved.contains(record.id)) saved.remove(record.id) else saved.add(record.id); prefs.edit().putStringSet("saved", saved.toSet()).apply() })
                selectedSubtopic != null -> {
                    val requestedWords = selectedSubtopic!!.lowercase()
                        .split(Regex("[^a-z0-9]+"))
                        .filter { it.length > 3 && it !in setOf("with", "from", "over", "into", "that", "this", "prayer", "salah", "salat", "kitab", "book", "hadith", "chapter") }
                    val matchingRecords = corpus.orEmpty().filter { record ->
                        val inParentTopic = record.topics.any { it.equals(selectedTopic, true) } && record.hasGrade(org.sahihhadith.explorer.data.HadithGrade.SAHIH)
                        val directSubtopic = record.topics.any { it.equals(selectedSubtopic, true) }
                        val headingMatch = listOfNotNull(record.chapterName, record.bookName)
                            .any { heading -> heading.equals(selectedSubtopic, ignoreCase = true) || requestedWords.any { heading.contains(it, ignoreCase = true) } }
                        inParentTopic && (directSubtopic || headingMatch)
                    }
                    HadithListScreen(selectedSubtopic!!, matchingRecords, text, muted, surface, fontScale, { selectedRecord=it }, { selectedSubtopic=null })
                }
                selectedTopic != null -> TopicDetail(selectedTopic!!, corpus.orEmpty(), text, muted, surface, fontScale) { selectedSubtopic=it }
                selectedGrade != null -> {
                    val grade = when(selectedGrade) { "Sahih" -> org.sahihhadith.explorer.data.HadithGrade.SAHIH; "Hasan" -> org.sahihhadith.explorer.data.HadithGrade.HASAN; "Da'if" -> org.sahihhadith.explorer.data.HadithGrade.DAIF; "Mawdu" -> org.sahihhadith.explorer.data.HadithGrade.MAWDU; else -> org.sahihhadith.explorer.data.HadithGrade.UNVERIFIED }
                    HadithListScreen("$selectedGrade narrations", corpus.orEmpty().filter { it.hasGrade(grade) }, text, muted, surface, fontScale, { selectedRecord=it }, { selectedGrade=null })
                }
                selectedCollection != null -> HadithListScreen(selectedCollection!!, corpus.orEmpty().filter { it.collectionName.equals(selectedCollection, true) }, text, muted, surface, fontScale, { selectedRecord=it }, { selectedCollection=null })
                else -> when(tab) {
                    "Topics" -> TopicScreen(text, muted, surface) { selectedTopic=it }
                    "Search" -> SearchScreen(query, {query=it}, text, muted, surface, corpus.orEmpty(), onOpen = { record -> selectedRecord=record })
                    "Quran" -> QuranScreen(text, muted, surface, corpus.orEmpty())
                    "Saved" -> HadithListScreen("Saved narrations", corpus.orEmpty().filter { saved.contains(it.id) }, text, muted, surface, fontScale, { selectedRecord=it }, { tab="Home" })
                    "Settings" -> SettingsScreen(dark, { dark=it; prefs.edit().putBoolean("dark",it).apply() }, fontScale, { fontScale=it; prefs.edit().putFloat("font",it).apply() }, text, muted, corpusStatus, { corpusPicker.launch(arrayOf("application/json", "text/json", "text/plain")) })
                    else -> HomeScreen(text, muted, surface, saved.size, corpus.size, onTopics={tab="Topics"}, onGrade={selectedGrade=it}, onCollection={selectedCollection=it}, onSettings={tab="Settings"}, onSaved={tab="Saved"})
                }
            }
            }
        }
    }
}

@Composable
private fun HomeScreen(text: Color, muted: Color, surface: Color, savedCount: Int, corpusCount: Int, onTopics:()->Unit, onGrade:(String)->Unit, onCollection:(String)->Unit, onSettings:()->Unit, onSaved:()->Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp)) {
        item {
            Spacer(Modifier.height(20.dp))
            Text("Assalamu Alaikum", fontSize=25.sp, fontWeight=FontWeight.Bold, color=text)
            Text("Explore Hadith by subject, source and scholarly grading.", color=muted)
            Card(Modifier.fillMaxWidth().padding(top=12.dp).clickable { onSettings() }, colors=CardDefaults.cardColors(containerColor=surface), shape=RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text(if(corpusCount > 0) "$corpusCount records loaded" else "Hadith corpus not imported", color=text, fontWeight=FontWeight.Bold)
                    Text(if(corpusCount > 0) "Records available for offline browsing." else "Import a verified, source-attributed JSON corpus in Settings to populate the library.", color=muted, fontSize=12.sp, modifier=Modifier.padding(top=4.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            Card(colors=CardDefaults.cardColors(containerColor=Forest), shape=RoundedCornerShape(22.dp), modifier=Modifier.fillMaxWidth().clickable{onTopics()}) {
                Column(Modifier.padding(20.dp)) {
                    Text("THE HADITH LIBRARY", color=Gold, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
                    Text("Find narrations across collections by topic — not only by book.", color=Color.White, fontSize=20.sp, fontWeight=FontWeight.SemiBold, modifier=Modifier.padding(top=8.dp))
                    Text("Browse all topics  →", color=Color.White, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=14.dp))
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("AUTHENTICITY CATEGORIES", color=text, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
        }
        items(listOf("Sahih","Hasan","Da'if","Mawdu","Unverified")) { grade ->
            Card(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{onGrade(grade)}, colors=CardDefaults.cardColors(containerColor=surface)) {
                Row(Modifier.padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                    Text("۞", color=Gold, fontSize=22.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(grade, color=text, fontWeight=FontWeight.Bold); Text(when(grade){"Sahih"->"Authentic";"Hasan"->"Good";"Da'if"->"Weak";"Mawdu"->"Fabricated — clearly separated";else->"Grading not verified — separate section"}, color=muted, fontSize=12.sp) }
                    Icon(Icons.Default.ChevronRight, null, tint=muted)
                }
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Text("COLLECTIONS", color=text, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
        }
        items(TopicCatalog.collections) { name -> ListRow(name, "Browse source collection", text, muted, surface) { onCollection(name) } }
        item { Spacer(Modifier.height(12.dp)); Text("Saved narrations: $savedCount", color=muted, modifier=Modifier.clickable{onSaved()}.padding(8.dp)); Text("Reader settings", color=Forest, modifier=Modifier.clickable{onSettings()}.padding(8.dp)); Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun TopicScreen(text:Color, muted:Color, surface:Color, onSelect:(String)->Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("Explore by topic", color=text, fontSize=24.sp, fontWeight=FontWeight.Bold); Text("Browse Sahih narrations by available subject tags and original source chapters. Subject grouping is not yet exhaustive.", color=muted, modifier=Modifier.padding(bottom=12.dp)) }
        items(TopicCatalog.topics) { topic -> ListRow(topic.title, if (topic.id == "other") "Browse remaining chapters by original source headings" else topic.subtitle + " • subject subtopics and source chapters", text, muted, surface) { onSelect(topic.id) } }
    }
}

@Composable
private fun TopicDetail(id:String, records:List<org.sahihhadith.explorer.data.HadithRecord>, text:Color, muted:Color, surface:Color, fontScale:Float, onSubtopic:(String)->Unit) {
    val topic = TopicCatalog.topics.firstOrNull{it.id==id}
    val sourceChapters = remember(id, records) {
        records.asSequence()
            .filter { record -> record.hasGrade(org.sahihhadith.explorer.data.HadithGrade.SAHIH) && record.topics.any { it.equals(id, true) } }
            .mapNotNull { record -> record.chapterName?.takeIf { it.isNotBlank() } ?: record.bookName.takeIf { it.isNotBlank() } }
            .distinct()
            .sorted()
            .toList()
    }
    val subtopics = remember(topic, sourceChapters) { ((topic?.subtopics ?: emptyList()) + sourceChapters).distinct() }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text(topic?.title ?: id, color=text, fontSize=(25*fontScale).sp, fontWeight=FontWeight.Bold)
            Text(topic?.subtitle ?: "", color=muted, modifier=Modifier.padding(bottom=8.dp))
            Text("SAHIH NARRATIONS ONLY", color=Gold, fontSize=11.sp, fontWeight=FontWeight.Bold, modifier=Modifier.padding(bottom=10.dp))
            Text("SUBTOPICS AND SOURCE CHAPTERS", color=Gold, fontWeight=FontWeight.Bold)
        }
        items(subtopics) { sub -> ListRow(sub, "Open matching narrations", text, muted, surface) { onSubtopic(sub) } }
        item { Text("Important: imported subject tags are currently inferred from original source chapter titles, not individually reviewed against every Hadith text. This index is useful for browsing but is not an exhaustive list of every narration related to each subject. Original source chapters are shown separately.", color=muted, modifier=Modifier.padding(12.dp)) }
    }
}

@Composable
private fun DetailPlaceholder(title:String, context:String, saved:MutableList<String>, text:Color, muted:Color, surface:Color, fontScale:Float, onBack:()->Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("‹  Back", color=Forest, modifier=Modifier.clickable{onBack()}.padding(bottom=16.dp))
        Text(title, color=text, fontSize=(24*fontScale).sp, fontWeight=FontWeight.Bold)
        Text(context, color=muted, modifier=Modifier.padding(top=4.dp,bottom=18.dp))
        Card(colors=CardDefaults.cardColors(containerColor=surface)) {
            Column(Modifier.padding(18.dp)) {
                Text("No verified narrations loaded", color=text, fontWeight=FontWeight.Bold)
                Text("This topic is ready to receive records with Arabic original, Hinglish transliteration, collection, book, source number, attributed grading and Quran references.", color=muted, modifier=Modifier.padding(top=8.dp))
            }
        }
        Text("Source and grading transparency is preserved for every imported record.", color=muted, modifier=Modifier.padding(top=14.dp))
    }
}

@Composable
private fun SearchScreen(query:String, onQuery:(String)->Unit, text:Color, muted:Color, surface:Color, records:List<org.sahihhadith.explorer.data.HadithRecord>, onOpen:(org.sahihhadith.explorer.data.HadithRecord)->Unit) {
    val matches = remember(query, records) {
        if (query.isBlank()) emptyList() else records.filter { record ->
            listOfNotNull(record.arabicText, record.hinglishTransliteration
                    ?: org.sahihhadith.explorer.data.ArabicHinglishTransliterator.transliterate(record.arabicText),
                record.collectionName,
                record.bookName, record.hadithNumber, record.arabicNumber, record.chapterName, record.topics.joinToString(" "),
                record.gradingOpinions.joinToString(" ") { "${it.grade} ${it.scholarOrAuthority} ${it.explanation.orEmpty()}" },
                record.quranReferences.joinToString(" ") { "${it.surahName} ${it.surahNumber}:${it.ayahStart}-${it.ayahEnd}" })
                .any { it.contains(query.trim(), ignoreCase = true) }
        }
    }
    LazyColumn(Modifier.fillMaxSize().padding(18.dp)) {
        item {
            Text("Search library", color=text, fontSize=25.sp, fontWeight=FontWeight.Bold)
            OutlinedTextField(value=query,onValueChange=onQuery,modifier=Modifier.fillMaxWidth().padding(top=12.dp),label={Text("Topic, Arabic, Hinglish transliteration, collection or number")},singleLine=true,keyboardOptions=KeyboardOptions(capitalization=KeyboardCapitalization.Sentences),trailingIcon={ if(query.isNotEmpty()) IconButton(onClick={onQuery("")}){Icon(Icons.Default.Close,null)} })
            Text("Search scope", color=muted, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=18.dp,bottom=8.dp))
            Text("Arabic original • Hinglish transliteration • collection • book • Hadith number • chapter • topics • grading authorities • Quran references", color=muted, fontSize=12.sp)
            if (query.isNotBlank() && matches.isEmpty()) Text("No matching record in the imported verified corpus.", color=muted, modifier=Modifier.padding(top=12.dp))
        }
        items(matches, key={it.id}) { record ->
            Card(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable { onOpen(record) }, colors=CardDefaults.cardColors(containerColor=surface)) {
                Column(Modifier.padding(14.dp)) {
                    Text(record.arabicText, color=text, fontSize=20.sp)
                    Text("SOURCE-PROVIDED HINGLISH TRANSLITERATION", color=Gold, fontWeight=FontWeight.Bold, fontSize=10.sp, modifier=Modifier.padding(top=8.dp))
            Text(record.transliterations.hinglish ?: record.hinglishTransliteration ?: "Verified Hinglish transliteration unavailable", color=text, modifier=Modifier.padding(top=3.dp))
                    Text(referencePreview(record), color=muted, fontSize=11.sp, modifier=Modifier.padding(top=8.dp))
            record.sourceAttribution?.let { Text("Source: $it", color=muted, fontSize=10.sp, modifier=Modifier.padding(top=3.dp)) }

                    Text(gradeSummary(record), color=Gold, fontSize=11.sp)
                }
            }
        }
    }
}

@Composable
private fun HadithCard(record:org.sahihhadith.explorer.data.HadithRecord, text:Color, muted:Color, surface:Color, onClick:()->Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable{onClick()}, colors=CardDefaults.cardColors(containerColor=surface)) {
        Column(Modifier.padding(14.dp)) {
            Text(record.arabicText, color=text, fontSize=21.sp)
            Text("SOURCE-PROVIDED HINGLISH TRANSLITERATION", color=Gold, fontWeight=FontWeight.Bold, fontSize=10.sp, modifier=Modifier.padding(top=8.dp))
            Text(record.transliterations.hinglish ?: record.hinglishTransliteration ?: "Verified Hinglish transliteration unavailable", color=text, modifier=Modifier.padding(top=3.dp))
            Text(referencePreview(record), color=muted, fontSize=11.sp, modifier=Modifier.padding(top=8.dp))
            record.sourceAttribution?.let { Text("Source: $it", color=muted, fontSize=10.sp, modifier=Modifier.padding(top=3.dp)) }
            Text(gradeSummary(record), color=Gold, fontSize=11.sp)
        }
    }
}

@Composable
private fun HadithListScreen(title:String, records:List<org.sahihhadith.explorer.data.HadithRecord>, text:Color, muted:Color, surface:Color, fontScale:Float, onOpen:(org.sahihhadith.explorer.data.HadithRecord)->Unit, onBack:()->Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("‹ Back", color=Forest, modifier=Modifier.clickable{onBack()}.padding(bottom=12.dp)); Text(title, color=text, fontSize=(24*fontScale).sp, fontWeight=FontWeight.Bold); Text("${records.size} imported records", color=muted) }
        if(records.isEmpty()) item { Text("No verified Sahih narrations are currently loaded for this topic.", color=muted, modifier=Modifier.padding(top=14.dp)) }
        items(records, key={it.id}) { record -> HadithCard(record,text,muted,surface){onOpen(record)} }
    }
}

@Composable
private fun HadithReaderScreen(record:org.sahihhadith.explorer.data.HadithRecord, isSaved:Boolean, text:Color, muted:Color, fontScale:Float, onBack:()->Unit, onSave:(org.sahihhadith.explorer.data.HadithRecord)->Unit) {
    val reader = record.readerText()
    val uriHandler = LocalUriHandler.current
    val referenceLine = referencePreview(record)
    LazyColumn(Modifier.fillMaxSize().padding(18.dp)) {
        item {
            Text("‹ Back", color=Forest, modifier=Modifier.clickable{onBack()}.padding(bottom=14.dp))
            Text(referenceLine, color=muted, fontSize=12.sp)
            Text("ARABIC ORIGINAL", color=Gold, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=18.dp))
            Text(reader.arabicOriginal, color=text, fontSize=(26*fontScale).sp, modifier=Modifier.padding(top=8.dp))
            Text("TRANSLITERATION / PRONUNCIATION", color=Gold, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=20.dp))
            Text("URDU SCRIPT", color=muted, fontWeight=FontWeight.SemiBold, fontSize=11.sp, modifier=Modifier.padding(top=10.dp))
            Text(reader.urduTransliteration ?: "Source-verified Urdu-script transliteration not available for this narration.", color=text, fontSize=(17*fontScale).sp, modifier=Modifier.padding(top=4.dp))
            Text("HINGLISH TRANSLITERATION (SOURCE-PROVIDED)", color=muted, fontWeight=FontWeight.SemiBold, fontSize=11.sp, modifier=Modifier.padding(top=10.dp))
            Text(reader.hinglishTransliteration ?: "Verified Hinglish transliteration is not available for this narration.", color=text, fontSize=(17*fontScale).sp, modifier=Modifier.padding(top=4.dp))
            reader.generatedHinglishReadingAid?.let { aid ->
                Text("AUTOMATIC APPROXIMATION — NOT VERIFIED", color=muted, fontWeight=FontWeight.SemiBold, fontSize=10.sp, modifier=Modifier.padding(top=12.dp))
                Text(aid, color=muted, fontSize=(15*fontScale).sp, modifier=Modifier.padding(top=4.dp))
                Text("Generated mechanically from Arabic script. Short vowels, pronunciation and tajweed may be wrong; do not treat this as an authoritative transliteration.", color=muted, fontSize=11.sp, modifier=Modifier.padding(top=5.dp))
            }
            record.transliterations.hinglishAttribution?.let { Text("Hinglish transliteration source: $it", color=muted, fontSize=10.sp) }
            Text("ENGLISH / ACADEMIC ROMAN", color=muted, fontWeight=FontWeight.SemiBold, fontSize=11.sp, modifier=Modifier.padding(top=10.dp))
            Text(reader.englishTransliteration ?: "Source-verified English transliteration not available for this narration.", color=text, fontSize=(17*fontScale).sp, modifier=Modifier.padding(top=4.dp))
            Text("TRANSLATIONS / MEANINGS", color=Gold, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=24.dp))
            Text("URDU", color=muted, fontWeight=FontWeight.SemiBold, fontSize=11.sp, modifier=Modifier.padding(top=10.dp))
            Text(record.translations.urdu ?: "Urdu translation not available in the imported source.", color=text, fontSize=(17*fontScale).sp, modifier=Modifier.padding(top=4.dp))
            record.translations.urduAttribution?.let { Text("Translator/source: $it", color=muted, fontSize=10.sp) }
            Text("HINGLISH", color=muted, fontWeight=FontWeight.SemiBold, fontSize=11.sp, modifier=Modifier.padding(top=12.dp))
            Text(record.translations.hinglish ?: "Hinglish translation not available in the imported source.", color=text, fontSize=(17*fontScale).sp, modifier=Modifier.padding(top=4.dp))
            record.translations.hinglishAttribution?.let { Text("Translator/source: $it", color=muted, fontSize=10.sp) }
            Text("ENGLISH", color=muted, fontWeight=FontWeight.SemiBold, fontSize=11.sp, modifier=Modifier.padding(top=12.dp))
            Text(record.translations.english ?: "English translation not available in the imported source.", color=text, fontSize=(17*fontScale).sp, modifier=Modifier.padding(top=4.dp))
            record.translations.englishAttribution?.let { Text("Translator/source: $it", color=muted, fontSize=10.sp) }
            Text("GRADING",color=Gold,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=20.dp))
            if (record.gradingOpinions.isEmpty()) {
                Text(gradeSummary(record),color=muted,modifier=Modifier.padding(top=5.dp))
            } else record.gradingOpinions.forEach { opinion ->
                Column(modifier=Modifier.padding(top=7.dp)) {
                    Text("${opinion.grade} — ${opinion.scholarOrAuthority}",color=text)
                    opinion.explanation?.let { Text(it,color=muted,fontSize=11.sp,modifier=Modifier.padding(top=2.dp)) }
                }
            }
            Text("SOURCE",color=Gold,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=20.dp))
            Text(record.sourceAttribution ?: "Source attribution not supplied",color=muted,modifier=Modifier.padding(top=6.dp))
            record.textEdition?.let { Text("Edition: $it",color=muted,fontSize=11.sp,modifier=Modifier.padding(top=5.dp)) }
            record.sourceUrl?.let { source -> Text("Open source edition",color=Forest,fontWeight=FontWeight.SemiBold,modifier=Modifier.clickable { uriHandler.openUri(source) }.padding(top=8.dp)) }
            Button(onClick={onSave(record)},modifier=Modifier.fillMaxWidth().padding(top=20.dp)) { Text(if(isSaved) "Remove bookmark" else "Save narration") }
        }
    }
}

@Composable
private fun QuranScreen(text:Color, muted:Color, surface:Color, records:List<org.sahihhadith.explorer.data.HadithRecord>) {
    val refs = records.flatMap { record -> record.quranReferences.map { record to it } }
    LazyColumn(Modifier.fillMaxSize().padding(18.dp)) {
        item { Text("Quran references", color=text, fontSize=25.sp, fontWeight=FontWeight.Bold); Text("References explicitly supplied with imported narrations.", color=muted, modifier=Modifier.padding(bottom=14.dp)) }
        if(refs.isEmpty()) item { Text("No verified Quran references are present in the imported corpus.", color=muted) }
        items(refs) { pair ->
            val record = pair.first
            val ref = pair.second
            Card(Modifier.fillMaxWidth().padding(vertical=5.dp), colors=CardDefaults.cardColors(containerColor=surface)) {
                Column(Modifier.padding(14.dp)) {
                    Text("${ref.surahName} ${ref.surahNumber}:${ref.ayahStart}${if(ref.ayahEnd>ref.ayahStart) "-${ref.ayahEnd}" else ""}", color=text, fontWeight=FontWeight.Bold)
                    Text(if(ref.relationship == org.sahihhadith.explorer.data.ReferenceRelationship.DIRECT_QUOTATION) "Direct quotation" else "Related theme", color=Gold, fontSize=12.sp)
                    ref.arabicText?.let { Text(it, color=text, modifier=Modifier.padding(top=8.dp)) }
                    Text(referencePreview(record), color=muted, fontSize=11.sp, modifier=Modifier.padding(top=8.dp))
                    record.sourceAttribution?.let { Text("Source: $it", color=muted, fontSize=10.sp, modifier=Modifier.padding(top=3.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SavedScreen(saved:List<String>, text:Color, muted:Color, surface:Color, onRemove:(String)->Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Saved narrations", color=text, fontSize=25.sp, fontWeight=FontWeight.Bold)
        if(saved.isEmpty()) Text("Your bookmarks will appear here. Save a narration from its reading screen.", color=muted, modifier=Modifier.padding(top=12.dp))
        else saved.forEach { id -> ListRow(id,"Saved item",text,muted,surface){onRemove(id)} }
    }
}

@Composable
private fun SettingsScreen(dark:Boolean, onDark:(Boolean)->Unit, scale:Float, onScale:(Float)->Unit, text:Color, muted:Color, corpusStatus:String, onImport:()->Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(20.dp)) {
        item { Text("Reader settings", color=text, fontSize=25.sp, fontWeight=FontWeight.Bold) }
        item { Row(Modifier.fillMaxWidth().padding(top=18.dp),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)){Text("Dark mode",color=text);Text("Comfortable low-light reading",color=muted,fontSize=12.sp)}; Switch(dark,onDark) } }
        item { Text("Reading font size", color=text, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=22.dp)) }
        item { Slider(value=scale,onValueChange=onScale,valueRange=0.85f..1.5f) }
        item { Text("Preview size: ${(16*scale).toInt()} sp", color=muted) }
        item { Text("Offline-first design • No advertisements • No account required", color=muted, modifier=Modifier.padding(top=24.dp)) }
        item { Text("HADITH DATASET", color=text, fontWeight=FontWeight.Bold, modifier=Modifier.padding(top=22.dp)) }
        item { Text(corpusStatus, color=muted, modifier=Modifier.padding(top=8.dp)) }
        item { Button(onClick=onImport, modifier=Modifier.fillMaxWidth().padding(top=12.dp)) { Text("Import Hadith JSON dataset") } }
        item { Text("Import preserves source credits and attributed grading. Invalid records are rejected; imported data stays on this device.", color=muted, fontSize=12.sp, modifier=Modifier.padding(top=8.dp)) }
    }
}

@Composable
private fun EmptyResults(title:String, message:String, text:Color, muted:Color) {
    Column(Modifier.fillMaxSize().padding(22.dp)) { Text(title,color=text,fontSize=24.sp,fontWeight=FontWeight.Bold); Text(message,color=muted,modifier=Modifier.padding(top=10.dp)) }
}

@Composable
private fun ListRow(title:String, subtitle:String, text:Color, muted:Color, surface:Color, onClick:()->Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{onClick()}, colors=CardDefaults.cardColors(containerColor=surface), shape=RoundedCornerShape(14.dp)) {
        Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(title,color=text,fontWeight=FontWeight.SemiBold); Text(subtitle,color=muted,fontSize=11.sp) }
            Icon(Icons.Default.ChevronRight,null,tint=muted)
        }
    }
}


private fun referencePreview(record: org.sahihhadith.explorer.data.HadithRecord): String = buildString {
    append(record.collectionName)
    append(" • ")
    append(record.bookName)
    append(" • #")
    append(record.hadithNumber)
    record.arabicNumber?.takeIf { it != record.hadithNumber }?.let {
        append(" • Arabic #")
        append(it)
    }
}

private fun gradeSummary(record: org.sahihhadith.explorer.data.HadithRecord): String =
    when {
        record.gradingOpinions.isNotEmpty() -> record.gradingOpinions.joinToString { "${it.grade} — ${it.scholarOrAuthority}" }
        record.isSahihCollectionEntry() -> "SAHIH — included in ${record.collectionName} (collection classification)"
        else -> "UNVERIFIED — no grading opinion supplied by the source."
    }
