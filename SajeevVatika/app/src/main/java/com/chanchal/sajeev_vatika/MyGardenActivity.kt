package com.chanchal.sajeev_vatika

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class MyGardenActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MyGardenAdapter
    private var gardenList = mutableListOf<MyGardenPlant>()
    private var selectedImageUri: Uri? = null
    private var dialogPreview: ImageView? = null

    // Image Picker Launcher
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            dialogPreview?.setPadding(0, 0, 0, 0)
            dialogPreview?.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_garden)

        recyclerView = findViewById(R.id.rvMyGarden)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = MyGardenAdapter(
            gardenList,
            onWaterClick = { id -> waterPlantAction(id) },
            onPruneClick = { id -> prunePlantAction(id) },
            onFertilizeClick = { id -> fertilizePlantAction(id) },
            onEditClick = { plant -> showEditPlantDialog(plant) },
            onDeleteClick = { plant -> confirmDeletePlant(plant) }
        )
        recyclerView.adapter = adapter

        findViewById<MaterialButton>(R.id.btnAddCustomPlantCenter).setOnClickListener {
            showAddPlantDialog()
        }

        loadMyGarden()
    }

    private fun loadMyGarden() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getMyGarden()
                if (response.isSuccessful) {
                    gardenList.clear()
                    gardenList.addAll(response.body() ?: emptyList())
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                Log.e("MyGarden", "Load Error: ${e.message}")
            }
        }
    }

    private fun waterPlantAction(id: Int) {
        lifecycleScope.launch {
            try {
                if (RetrofitClient.instance.waterPlant(id).isSuccessful) {
                    Toast.makeText(this@MyGardenActivity, "Hydrated! 💧", Toast.LENGTH_SHORT).show()
                    loadMyGarden()
                }
            } catch (e: Exception) { }
        }
    }

    private fun prunePlantAction(id: Int) {
        lifecycleScope.launch {
            try {
                if (RetrofitClient.instance.prunePlant(id).isSuccessful) {
                    Toast.makeText(this@MyGardenActivity, "Pruned! ✂️", Toast.LENGTH_SHORT).show()
                    loadMyGarden()
                }
            } catch (e: Exception) { }
        }
    }

    private fun fertilizePlantAction(id: Int) {
        lifecycleScope.launch {
            try {
                if (RetrofitClient.instance.fertilizePlant(id).isSuccessful) {
                    Toast.makeText(this@MyGardenActivity, "Fertilized! 🌱", Toast.LENGTH_SHORT).show()
                    loadMyGarden()
                }
            } catch (e: Exception) { }
        }
    }

    private fun confirmDeletePlant(plant: MyGardenPlant) {
        AlertDialog.Builder(this)
            .setTitle("Delete ${plant.custom_name}?")
            .setMessage("Are you sure? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.deletePlant(plant.id)
                        if (response.isSuccessful) {
                            Toast.makeText(this@MyGardenActivity, "Removed", Toast.LENGTH_SHORT).show()
                            loadMyGarden()
                        }
                    } catch (e: Exception) { }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // --- UPDATED: EDIT DIALOG LOGIC ---
    private fun showEditPlantDialog(plant: MyGardenPlant) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_plant, null)
        val etName = dialogView.findViewById<EditText>(R.id.etPlantName)
        val spLoc = dialogView.findViewById<Spinner>(R.id.spLocation)
        val btnSave = dialogView.findViewById<Button>(R.id.btnAddPlant)
        val cardImg = dialogView.findViewById<MaterialCardView>(R.id.cardSelectImage)
        dialogPreview = dialogView.findViewById(R.id.ivImagePreview)

        etName.setText(plant.custom_name)
        btnSave.text = "UPDATE"

        val locations = arrayOf("Indoor", "Outdoor", "Balcony", "Terrace")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locations)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spLoc.adapter = spinnerAdapter

        val locIndex = locations.indexOf(plant.location)
        if (locIndex >= 0) spLoc.setSelection(locIndex)

        cardImg.setOnClickListener { pickImageLauncher.launch("image/*") }

        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        btnSave.setOnClickListener {
            val newName = etName.text.toString()
            if (newName.isNotEmpty()) {
                updatePlantAction(plant.id, newName, spLoc.selectedItem.toString())
                dialog.dismiss()
            }
        }
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    // --- STEP 2: FIXED UPDATE ACTION (NO MORE 400 ERROR) ---
    private fun updatePlantAction(id: Int, name: String, loc: String) {
        lifecycleScope.launch {
            try {
                val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val locPart = loc.toRequestBody("text/plain".toMediaTypeOrNull())

                var imagePart: MultipartBody.Part? = null

                // Only build image part if a new image was actually selected
                selectedImageUri?.let { uri ->
                    val file = File(cacheDir, "update_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(file).use { output -> input.copyTo(output) }
                    }
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    imagePart = MultipartBody.Part.createFormData("image", file.name, requestFile)
                }

                val response = RetrofitClient.instance.updatePlant(id, namePart, locPart, imagePart)
                if (response.isSuccessful) {
                    Toast.makeText(this@MyGardenActivity, "Plant Updated!", Toast.LENGTH_SHORT).show()
                    selectedImageUri = null // Reset picker
                    loadMyGarden()
                } else {
                    Log.e("MyGarden", "Update Failed: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("MyGarden", "Error: ${e.message}")
            }
        }
    }

    // --- ADD CUSTOM PLANT DIALOG ---
    private fun showAddPlantDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_plant, null)
        val etName = dialogView.findViewById<EditText>(R.id.etPlantName)
        val spLoc = dialogView.findViewById<Spinner>(R.id.spLocation)
        val cardImg = dialogView.findViewById<MaterialCardView>(R.id.cardSelectImage)
        val btnAdd = dialogView.findViewById<Button>(R.id.btnAddPlant)
        dialogPreview = dialogView.findViewById(R.id.ivImagePreview)

        val locations = arrayOf("Indoor", "Outdoor", "Balcony", "Terrace")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, locations)
        spLoc.adapter = spinnerAdapter

        cardImg.setOnClickListener { pickImageLauncher.launch("image/*") }

        val dialog = AlertDialog.Builder(this).setView(dialogView).create()
        btnAdd.setOnClickListener {
            val name = etName.text.toString()
            if (name.isNotEmpty()) {
                savePlant(name, spLoc.selectedItem.toString())
                dialog.dismiss()
            }
        }
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    private fun savePlant(name: String, loc: String) {
        lifecycleScope.launch {
            try {
                val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
                val locPart = loc.toRequestBody("text/plain".toMediaTypeOrNull())

                var imagePart: MultipartBody.Part? = null
                selectedImageUri?.let { uri ->
                    val file = File(cacheDir, "new_plant_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(file).use { output -> input.copyTo(output) }
                    }
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                    imagePart = MultipartBody.Part.createFormData("image", file.name, requestFile)
                }

                val response = RetrofitClient.instance.addCustomWithImage(namePart, locPart, imagePart)
                if (response.isSuccessful) {
                    selectedImageUri = null
                    loadMyGarden()
                }
            } catch (e: Exception) { }
        }
    }
}