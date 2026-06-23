package com.example.mydialer

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import timber.log.Timber
import java.io.InputStreamReader
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var contactList: List<Contact>
    private lateinit var adapter: ContactAdapter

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

        loadContactsFromJson()

        val etSearch = findViewById<EditText>(R.id.et_search)
        val btnSearch = findViewById<Button>(R.id.btn_search)
        val rView = findViewById<RecyclerView>(R.id.rView)

        rView.layoutManager = LinearLayoutManager(this)
        adapter = ContactAdapter(emptyList())
        rView.adapter = adapter

        btnSearch.setOnClickListener {
            val query = etSearch.text.toString()
            val filtered = contactList.filter { it.name.contains(query, ignoreCase = true) }
            adapter.updateData(filtered)
        }
    }

    private fun loadContactsFromJson() {
        Thread {
            try {
                val url = URL("https://drive.google.com/u/0/uc?id=1-KO-9GA3NzSgIc1dkAsNm8Dqw0fuPxcR&export=download")
                val reader = InputStreamReader(url.openStream())
                val gson = Gson()
                val contacts: Array<Contact> = gson.fromJson(reader, Array<Contact>::class.java)
                contactList = contacts.toList()
                runOnUiThread {
                    adapter.updateData(contactList)
                }
            } catch (e: Exception) {
                Timber.e("Error loading JSON: ${e.message}")
            }
        }.start()
    }
}