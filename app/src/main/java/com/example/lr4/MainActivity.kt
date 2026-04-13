package com.example.lr4

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : ComponentActivity() {
    private lateinit var db: DatabaseHandler
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val rootContainer = findViewById<android.view.View>(R.id.rootContainer)
        applyTopInset(rootContainer)

        db = DatabaseHandler(this)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etArtist = findViewById<EditText>(R.id.etArtist)
        val etGenre = findViewById<EditText>(R.id.etGenre)
        val etReleaseYear = findViewById<EditText>(R.id.etReleaseYear)
        val etTrackCount = findViewById<EditText>(R.id.etTrackCount)
        val btnAddAlbum = findViewById<Button>(R.id.btnAddAlbum)
        val listViewAlbums = findViewById<ListView>(R.id.listViewAlbums)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        listViewAlbums.adapter = adapter

        loadAlbumsFromDatabase()

        btnAddAlbum.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val artist = etArtist.text.toString().trim()
            val genre = etGenre.text.toString().trim()
            val releaseYear = etReleaseYear.text.toString().toIntOrNull()
            val trackCount = etTrackCount.text.toString().toIntOrNull()

            if (title.isEmpty() || artist.isEmpty() || genre.isEmpty() || releaseYear == null || trackCount == null) {
                Toast.makeText(this, getString(R.string.input_error), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val album = MusicAlbum(
                title = title,
                artist = artist,
                genre = genre,
                releaseYear = releaseYear,
                trackCount = trackCount
            )
            db.addAlbum(album)

            etTitle.text.clear()
            etArtist.text.clear()
            etGenre.text.clear()
            etReleaseYear.text.clear()
            etTrackCount.text.clear()

            loadAlbumsFromDatabase()
        }
    }

    private fun loadAlbumsFromDatabase() {
        val albumTitles = db.getAllAlbums().map { album ->
            "${album.title} - ${album.artist} (${album.releaseYear}), ${album.genre}, треків: ${album.trackCount}"
        }
        adapter.clear()
        adapter.addAll(albumTitles)
        adapter.notifyDataSetChanged()
    }

    private fun applyTopInset(rootView: android.view.View) {
        val sidePadding = rootView.paddingLeft
        val bottomPadding = rootView.paddingBottom
        val extraTopDp = 16
        val extraTopPx = (extraTopDp * resources.displayMetrics.density).toInt()

        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(sidePadding, systemBars.top + extraTopPx, sidePadding, bottomPadding)
            insets
        }
        ViewCompat.requestApplyInsets(rootView)
    }
}