package com.example.retrofitforecaster

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class WeatherAdapter : ListAdapter<ForecastItem, RecyclerView.ViewHolder>(DiffCallback()) {

    companion object {
        private const val TYPE_HOT = 0
        private const val TYPE_COLD = 1
    }

    override fun getItemViewType(position: Int): Int {
        val item = getItem(position)
        return if (item.main.temp >= 0) TYPE_HOT else TYPE_COLD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HOT) {
            val view = inflater.inflate(R.layout.item_weather_hot, parent, false)
            ViewHolderHot(view)
        } else {
            val view = inflater.inflate(R.layout.item_weather_cold, parent, false)
            ViewHolderCold(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        if (holder is ViewHolderHot) {
            holder.bind(item)
        } else if (holder is ViewHolderCold) {
            holder.bind(item)
        }
    }

    class ViewHolderHot(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvTemp: TextView = itemView.findViewById(R.id.tvTemp)

        fun bind(item: ForecastItem) {
            tvDate.text = item.dtTxt
            tvTemp.text = "${String.format("%.1f", item.main.temp)}°C"
        }
    }

    class ViewHolderCold(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvTemp: TextView = itemView.findViewById(R.id.tvTemp)

        fun bind(item: ForecastItem) {
            tvDate.text = item.dtTxt
            tvTemp.text = "${String.format("%.1f", item.main.temp)}°C"
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ForecastItem>() {
        override fun areItemsTheSame(oldItem: ForecastItem, newItem: ForecastItem): Boolean =
            oldItem.dtTxt == newItem.dtTxt

        override fun areContentsTheSame(oldItem: ForecastItem, newItem: ForecastItem): Boolean =
            oldItem == newItem
    }
}