package com.example.gson_klon

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import photosData.Photo
import photosData.FlickrApi
import photosData.Wrapper
import photosData.PhotoPage


class MainActivity : AppCompatActivity() {

    private lateinit var photoList: List<Photo>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        Timber.plant(Timber.DebugTree())

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loadPhotos()
    }

    private fun loadPhotos() {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.flickr.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(FlickrApi::class.java)
        val call = api.searchPhotos(apiKey = "ff49fcd4d4a08aa6aafb6ea3de826464")

        call.enqueue(object : Callback<Wrapper> {
            override fun onResponse(call: Call<Wrapper>, response: Response<Wrapper>) {
                if (response.isSuccessful) {
                    val photos = response.body()?.photos?.photo ?: emptyList()
                    for (i in 4 until photos.size step 5) {
                        Timber.d("Photo: ${photos[i]}")
                    }
                    photoList = photos
                    setupRecyclerView()
                } else {
                    Timber.e("Error: ${response.errorBody()}")
                }
            }

            override fun onFailure(call: Call<Wrapper>, t: Throwable) {
                Timber.e("Failure: ${t.message}")
            }
        })
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.rView)
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = PhotoAdapter(photoList, this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
            val picLink = data?.getStringExtra("picLink")
            val isFavorite = data?.getBooleanExtra("isFavorite", false) ?: false
            if (isFavorite && picLink != null) {
                val snackbar = Snackbar.make(findViewById(R.id.main), "Картинка добавлена в избранное", Snackbar.LENGTH_LONG)

                snackbar.setAction("Открыть") {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(picLink))
                    startActivity(browserIntent)
                }
                snackbar.show()
            }
        }
    }
}