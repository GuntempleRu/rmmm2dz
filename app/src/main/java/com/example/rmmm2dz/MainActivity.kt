package com.example.rmmm2dz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.rmmm2dz.ui.theme.Rmmm2dzTheme

class Picture(
    val id: Int,
    val author: String,
    val url: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Rmmm2dzTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun PictureCard(item: Picture, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            GlideImage(
                model = item.url,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
            Text(
                text = item.author,
                modifier = Modifier.padding(12.dp),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MainScreen() {
    var gallery by remember { mutableStateOf(generateSamplePictures()) }
    var isGrid by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    
    val filteredGallery = gallery.filter { it.author.lowercase().contains(searchText.lowercase().trim()) }
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val pool = generateSamplePictures()
                val picked = pool.random()
                
                var alreadyHas = false
                for (item in gallery) {
                    if (item.url == picked.url) {
                        alreadyHas = true
                    }
                }
                
                if (!alreadyHas) {
                    val newPic = Picture(
                        id = (1..999999).random(),
                        author = picked.author,
                        url = picked.url
                    )
                    val updated = gallery.toMutableList()
                    updated.add(newPic)
                    gallery = updated
                }
            }) {
                Text("+", fontSize = 32.sp)
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Text(
                text = "МОЯ ГАЛЕРЕЯ",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(16.dp)
            )

            TextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Поиск (можно по-русски)...") },
                singleLine = true
            )

            Row(modifier = Modifier.padding(16.dp)) {
                Button(onClick = { isGrid = !isGrid }) {
                    Text(if (isGrid) "ПОКАЗАТЬ СПИСКОМ" else "ПОКАЗАТЬ СЕТКОЙ")
                }
                
                Button(
                    onClick = { gallery = emptyList() },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("УДАЛИТЬ ВСЁ")
                }
            }
            
            if (isGrid) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(filteredGallery) { element ->
                        PictureCard(item = element, onClick = {
                            val temp = gallery.toMutableList()
                            temp.remove(element)
                            gallery = temp
                        })
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(filteredGallery) { element ->
                        PictureCard(item = element, onClick = {
                            val temp = gallery.toMutableList()
                            temp.remove(element)
                            gallery = temp
                        })
                    }
                }
            }
        }
    }
}

fun generateSamplePictures(): List<Picture> {
    val pkg = "com.example.rmmm2dz"
    val list = mutableListOf<Picture>()
    
    list.add(Picture(1, "Черный Тим", "android.resource://$pkg/drawable/black_tim"))
    list.add(Picture(2, "Иван Золотой", "android.resource://$pkg/drawable/ivan_zolotoi"))
    list.add(Picture(3, "Миша Колекторов", "android.resource://$pkg/drawable/misha_kolektorov"))
    list.add(Picture(4, "Money Long", "android.resource://$pkg/drawable/money_long"))
    list.add(Picture(5, "Педро Радригез", "android.resource://$pkg/drawable/ptdro_radrigez"))
    list.add(Picture(6, "Сергей Пригожин", "android.resource://$pkg/drawable/sergay_prigoshin"))
    list.add(Picture(7, "Владмер Пьянь", "android.resource://$pkg/drawable/vladimer_pian"))
    
    return list
}
