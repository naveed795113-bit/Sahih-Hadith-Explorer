package org.sahihhadith.explorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF123C32)
private val Gold = Color(0xFFC5A45D)
private val Cream = Color(0xFFF7F4EC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HadithExplorer() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HadithExplorer() {
    var tab by remember { mutableStateOf("Home") }
    var search by remember { mutableStateOf("") }
    val topics = listOf("Prayer (Salah)", "Purification", "Faith (Iman)", "Fasting", "Zakat", "Hajj", "Quran", "Dua", "Character", "Marriage & Family", "Business & Trade", "Death & Hereafter")
    val grades = listOf("Sahih" to "Authentic narrations", "Hasan" to "Good narrations", "Da'if" to "Weak narrations", "Mawdu" to "Fabricated narrations")
    MaterialTheme(colorScheme = lightColorScheme(primary=Green, secondary=Gold, background=Cream, surface=Color.White)) {
        Scaffold(
            containerColor = Cream,
            topBar = { TopAppBar(title={ Column { Text("SAHIH HADITH", fontWeight=FontWeight.Bold, letterSpacing=1.4.sp); Text("Explore with references", fontSize=11.sp, color=Gold) } }, colors=TopAppBarDefaults.topAppBarColors(containerColor=Green, titleContentColor=Color.White)) },
            bottomBar = {
                NavigationBar(containerColor=Color.White) {
                    listOf("Home","Hadith","Search","Saved").forEach { item ->
                        val icon = when(item) { "Home"->Icons.Default.Home; "Hadith"->Icons.Default.MenuBook; "Search"->Icons.Default.Search; else->Icons.Default.Bookmarks }
                        NavigationBarItem(selected=tab==item,onClick={tab=item},icon={Icon(icon,contentDescription=item)},label={Text(item)})
                    }
                }
            }
        ) { pad ->
            when(tab) {
                "Search" -> Column(Modifier.fillMaxSize().padding(pad).padding(20.dp)) {
                    Text("Search Hadith",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Green)
                    OutlinedTextField(search,{search=it},Modifier.fillMaxWidth(),label={Text("Topic, keyword, collection or number")},singleLine=true)
                    Text("Search will include all imported languages and source references.",Modifier.padding(top=12.dp),color=Color.Gray)
                }
                "Saved" -> Box(Modifier.fillMaxSize().padding(pad),contentAlignment=Alignment.Center) { Text("Your bookmarked narrations will appear here.") }
                "Hadith" -> LazyColumn(Modifier.fillMaxSize().padding(pad).padding(18.dp)) {
                    item { Text("Hadith Library",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Green); Text("Authenticity categories",color=Color.Gray) }
                    items(grades.size) { i -> val (name,desc)=grades[i]; Card(Modifier.fillMaxWidth().padding(vertical=6.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) { Column(Modifier.padding(16.dp)) { Text(name,fontWeight=FontWeight.Bold,color=Green,fontSize=18.sp); Text(desc,color=Color.Gray); Text("Awaiting verified corpus import",color=Gold,fontSize=12.sp) } } }
                    item { Spacer(Modifier.height(12.dp)); Text("Collections",fontWeight=FontWeight.Bold,color=Green,fontSize=19.sp) }
                    items(listOf("Sahih al-Bukhari","Sahih Muslim","Sunan Abu Dawud","Jami' at-Tirmidhi","Sunan an-Nasa'i","Sunan Ibn Majah").size) { i -> Text("•  "+listOf("Sahih al-Bukhari","Sahih Muslim","Sunan Abu Dawud","Jami' at-Tirmidhi","Sunan an-Nasa'i","Sunan Ibn Majah")[i],Modifier.padding(vertical=7.dp)) }
                }
                else -> LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal=18.dp)) {
                    item {
                        Spacer(Modifier.height(20.dp))
                        Text("Assalamu Alaikum",fontSize=25.sp,fontWeight=FontWeight.Bold,color=Green)
                        Text("Explore narrations by subject and authenticity.",color=Color.Gray)
                        Spacer(Modifier.height(18.dp))
                        Card(colors=CardDefaults.cardColors(containerColor=Green),shape=RoundedCornerShape(20.dp)) { Column(Modifier.padding(20.dp)) { Text("Knowledge with source transparency",color=Gold,fontWeight=FontWeight.Bold); Spacer(Modifier.height(8.dp)); Text("Read Arabic originals, compare translations and verify every source and grading.",color=Color.White); Text("Browse Hadith  →",Modifier.clickable{tab="Hadith"}.padding(top=14.dp),color=Color.White,fontWeight=FontWeight.Bold) } }
                        Spacer(Modifier.height(22.dp)); Text("AUTHENTICITY SECTIONS",fontWeight=FontWeight.Bold,color=Green,letterSpacing=1.sp)
                    }
                    items(grades.size) { i -> Card(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable{tab="Hadith"},colors=CardDefaults.cardColors(containerColor=Color.White)) { Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically) { Text(grades[i].first.take(1),color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.width(14.dp)); Column { Text(grades[i].first,color=Green,fontWeight=FontWeight.Bold); Text(grades[i].second,color=Color.Gray,fontSize=12.sp) } } } }
                    item { Spacer(Modifier.height(18.dp)); Text("EXPLORE BY TOPIC",fontWeight=FontWeight.Bold,color=Green,letterSpacing=1.sp); Spacer(Modifier.height(8.dp)) }
                    items(topics.size) { i -> Card(Modifier.fillMaxWidth().padding(vertical=4.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) { Text("۞   "+topics[i],Modifier.padding(16.dp),color=Green,fontWeight=FontWeight.Medium) } }
                }
            }
        }
    }
}