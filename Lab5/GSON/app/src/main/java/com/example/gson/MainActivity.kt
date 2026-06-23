package com.example.gson

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import photosData.FlickrApi
import photosData.Photo
import photosData.Wrapper
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.io.InputStreamReader
import java.net.URL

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
        loadFromApi()
    }

    private fun loadFromApi() {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.flickr.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(FlickrApi::class.java)
        val call = api.searchPhotos()

        call.enqueue(object : Callback<Wrapper> {
            override fun onResponse(call: Call<Wrapper>, response: Response<Wrapper>) {
                Timber.d("Response code: ${response.code()}")
                if (response.isSuccessful) {
                    val photos = response.body()?.photos?.photo ?: emptyList()
                    Timber.d("Total photos: ${photos.size}")
                    if (photos.isEmpty()) {
                        Timber.e("No photos found in response")
                    } else {
                        for (i in 4 until photos.size step 5) {
                            Timber.d("Photo: ${photos[i]}")
                        }
                        photoList = photos
                        setupRecyclerView()
                    }
                } else {
                    Timber.e("Error: ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<Wrapper>, t: Throwable) {
                Timber.e("Failure: ${t.message}")
            }
        })
    }

    private fun loadFromLocalJson() {
        Thread {
            try {
                val url = URL("https://drive.google.com/u/0/uc?id=1-KO-9GA3NzSgIc1dkAsNm8Dqw0fuPxcR&export=download")
                val reader = InputStreamReader(url.openStream())
                val gson = Gson()
                val wrapper: Wrapper = gson.fromJson(reader, Wrapper::class.java)
                val photos = wrapper.photos.photo
                Timber.d("Loaded ${photos.size} photos from local JSON")
                runOnUiThread {
                    photoList = photos
                    setupRecyclerView()
                }
            } catch (e: Exception) {
                Timber.e("Error loading local JSON: ${e.message}")
            }
        }.start()
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.rView)
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = PhotoAdapter(photoList, this)
    }
}