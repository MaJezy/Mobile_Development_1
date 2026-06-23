package com.example.gson_klon

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import photosData.Photo
import android.content.Context
import timber.log.Timber

class PhotoAdapter(private val photos: List<Photo>, private val context: Context) :
    RecyclerView.Adapter<PhotoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.imageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.rview_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val photo = photos[position]
        val url = "https://farm${photo.farm}.staticflickr.com/${photo.server}/${photo.id}_${photo.secret}_z.jpg"

        Glide.with(context).load(url).into(holder.imageView)

        holder.imageView.setOnClickListener {
            val intent = Intent(context, PicViewer::class.java)
            intent.putExtra("picLink", url)
            (context as MainActivity).startActivityForResult(intent, 1)
        }
    }

    override fun getItemCount() = photos.size
}