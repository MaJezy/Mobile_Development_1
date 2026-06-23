package com.example.recyclerview

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

data class ColorData(val colorName: String, val colorHex: Int)

interface CellClickListener {
    fun onCellClickListener(colorName: String)
}

class Adapter(private val context: Context, private val list: ArrayList<ColorData>, private val cellClickListener: CellClickListener) : RecyclerView.Adapter<Adapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val colorView: View = itemView.findViewById(R.id.color_view)
        val colorName: TextView = itemView.findViewById(R.id.color_name)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.rview_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.colorView.setBackgroundColor(item.colorHex)
        holder.colorName.text = item.colorName
        holder.itemView.setOnClickListener {
            cellClickListener.onCellClickListener(item.colorName)
        }
    }

    override fun getItemCount(): Int = list.size
}

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val list = ArrayList<ColorData>()
        list.add(ColorData("White", Color.WHITE))
        list.add(ColorData("Black", Color.BLACK))
        list.add(ColorData("Blue", Color.BLUE))
        list.add(ColorData("Red", Color.RED))
        list.add(ColorData("Magenta", Color.MAGENTA))

        val cellClickListener = object : CellClickListener {
            override fun onCellClickListener(colorName: String) {
                Toast.makeText(this@MainActivity, "IT’S $colorName", Toast.LENGTH_SHORT).show()
            }
        }

        val recyclerView = findViewById<RecyclerView>(R.id.rView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = Adapter(this, list, cellClickListener)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
