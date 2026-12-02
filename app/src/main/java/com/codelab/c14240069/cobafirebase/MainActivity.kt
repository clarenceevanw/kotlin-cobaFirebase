package com.codelab.c14240069.cobafirebase

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.codelab.c14240069.cobafirebase.databinding.ActivityMainBinding
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    var dataProvinsi: MutableList<Map<String, Any>> = ArrayList()
    lateinit var lvAdapter: SimpleAdapter

    val db = FirebaseFirestore.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        readData(db)

        binding.btnSimpan.setOnClickListener {
            tambahData(
                db,
                binding.etProvinsi.text.toString(),
                binding.etIbukota.text.toString()
            )
        }

        lvAdapter = SimpleAdapter(
            this,
            dataProvinsi,
            R.layout.list_item_with_image,
            arrayOf<String>("Img", "Pro", "Ibu"),
            intArrayOf(R.id.imgLogo, R.id.text1, R.id.text2)
        )
        lvAdapter.setViewBinder { view, data, _ ->
            if (view.id == R.id.imgLogo) {
                val imgView = view as ImageView
                val defaultImage = R.drawable.ic_launcher_background

                if (data is String && data.isNotEmpty()) {
                    Glide.with(this@MainActivity)
                        .load(data)
                        .placeholder(defaultImage)
                        .error(defaultImage)
                        .centerCrop()
                        .into(imgView)
                } else {
                    imgView.setImageResource(defaultImage)
                }
                return@setViewBinder true
            }
            false
        }
        binding.lvData.adapter = lvAdapter

        binding.lvData.setOnItemLongClickListener { parent, view, position, id ->
            val namaProvinsi = dataProvinsi[position]["Pro"].toString()
            if (namaProvinsi != null) {
                db.collection("tbProvinsi")
                    .document(namaProvinsi)
                    .delete()
                    .addOnSuccessListener {
                        Log.d("Firebase", "$namaProvinsi berhasil dihapus")
                        readData(db)
                    }
                    .addOnFailureListener {
                        Log.d("Firebase", it.message.toString())
                    }
            }
            true
        }
    }

    private fun tambahData(db: FirebaseFirestore, provinsi: String, ibukota: String) {
        val dataBaru = dtProvinsi(provinsi, ibukota)
        db.collection("tbProvinsi")
            .document(dataBaru.provinsi)
            .set(dataBaru)
            .addOnSuccessListener {
                binding.etProvinsi.setText("")
                binding.etIbukota.setText("")
                readData(db)
                Log.d("Firebase", dataBaru.provinsi + " Berhasil Ditambahkan")
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString())
            }
    }

    private fun readData(db: FirebaseFirestore) {
        db.collection("tbProvinsi").get()
            .addOnSuccessListener {
                result ->
                dataProvinsi.clear()
                for (item in result) {
                    val dt: MutableMap<String, Any> = HashMap(3)
                    dt["Img"] = R.drawable.ic_launcher_background
                    dt["Pro"] = item.data["provinsi"].toString()
                    dt["Ibu"] = item.data["ibukota"].toString()
                    dataProvinsi.add(dt)
                }

                lvAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Log.d("Firebase", it.message.toString())
            }
    }
}