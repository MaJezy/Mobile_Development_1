package com.example.retrofitforecaster

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: WeatherAdapter
    private val BASE_URL = "https://api.openweathermap.org/"
    private val API_KEY = "b763a1e8c2a003224e51d9ba127b8d73"
    private val TAG = "WeatherLog"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Настройка RecyclerView и адаптера
        val recyclerView = findViewById<RecyclerView>(R.id.r_view)
        adapter = WeatherAdapter()
        recyclerView.adapter = adapter

        // Проверяем, откуда брать данные: из сети или из памяти
        if (savedInstanceState == null) {
            Log.d(TAG, "onCreate: Запущено впервые, отправляем запрос в сеть...")
            loadWeatherData()
        } else {
            val jsonString = savedInstanceState.getString("weather_cache")
            if (!jsonString.isNullOrEmpty()) {
                Log.d(TAG, "Данные восстановлены из savedInstanceState: $jsonString")

                // Десериализуем JSON-строку обратно в список объектов
                val itemType = object : com.google.gson.reflect.TypeToken<List<ForecastItem>>() {}.type
                val restoredList: List<ForecastItem> = com.google.gson.Gson().fromJson(jsonString, itemType)

                adapter.submitList(restoredList)
            } else {
                loadWeatherData()
            }
        }
    }

    private fun loadWeatherData() {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(WeatherApi::class.java)

        api.getForecast("Shklov", API_KEY).enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val weatherResponse = response.body()!!

                    // Превращаем ответ в JSON-строку для вывода в лог
                    val jsonResponse = com.google.gson.Gson().toJson(weatherResponse)
                    Log.d(TAG, "Данные получены из сети: $jsonResponse")

                    adapter.submitList(weatherResponse.list)
                } else {
                    Toast.makeText(this@MainActivity, "Ошибка сервера: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Ошибка сети: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        val currentList = adapter.currentList
        if (currentList.isNotEmpty()) {
            // Сериализуем текущий список в строку перед уничтожением Activity
            val jsonString = com.google.gson.Gson().toJson(currentList)
            outState.putString("weather_cache", jsonString)
            Log.d(TAG, "onSaveInstanceState: Данные сохранены в Bundle")
        }
    }
}