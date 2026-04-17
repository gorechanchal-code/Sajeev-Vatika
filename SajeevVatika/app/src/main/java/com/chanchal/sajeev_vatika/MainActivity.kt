package com.chanchal.sajeev_vatika

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.slider.Slider
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private lateinit var plantRecyclerView: RecyclerView
    private lateinit var plantAdapter: PlantAdapter
    private lateinit var btnOpenRecommend: Button
    private lateinit var btnProfile: ImageButton
    private lateinit var btnFilter: ImageButton
    private lateinit var etSearchPlants: EditText
    private lateinit var tvGreeting: TextView

    // --- PAGINATION & SEARCH VARIABLES ---
    private var searchJob: Job? = null
    private var currentPage = 1
    private var isLastPage = false
    private var isLoading = false
    private val fullPlantList = mutableListOf<Plant>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Initialize Views
        plantRecyclerView = findViewById(R.id.recyclerViewPlants)
        btnOpenRecommend = findViewById(R.id.btnOpenRecommend)
        btnProfile = findViewById(R.id.btnProfile)
        btnFilter = findViewById(R.id.btnFilter)
        etSearchPlants = findViewById(R.id.etSearchPlants)
        tvGreeting = findViewById(R.id.tvGreeting)

        // 2. Greeting Logic
        val sharedPref = getSharedPreferences("SajeevPref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("USERNAME_KEY", "Guest")
        tvGreeting.text = "Hello, $username"

        // 3. Setup RecyclerView
        plantRecyclerView.layoutManager = LinearLayoutManager(this)
        plantAdapter = PlantAdapter(fullPlantList)
        plantRecyclerView.adapter = plantAdapter

        // 4. Infinite Scroll Listener
        plantRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if (!isLoading && !isLastPage) {
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0) {
                        loadNextPage()
                    }
                }
            }
        })

        // 5. Click Listeners
        btnProfile.setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.putExtra("USER_NAME", username)
            startActivity(intent)
        }

        btnOpenRecommend.setOnClickListener {
            startActivity(Intent(this, RecommendationActivity::class.java))
        }

        btnFilter.setOnClickListener { openFilterBottomSheet() }

        // 6. Search Bar Logic (Debounced for performance)
        etSearchPlants.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchText = s.toString().trim()
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(500)
                    currentPage = 1
                    isLastPage = false
                    fetchPlantData(query = searchText, page = 1)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Initial Load
        fetchPlantData(query = "", page = 1)
    }

    private fun loadNextPage() {
        if (!isLoading && !isLastPage) {
            currentPage++
            fetchPlantData(query = etSearchPlants.text.toString(), page = currentPage)
        }
    }

    private fun fetchPlantData(
        query: String,
        page: Int = 1,
        cat: String? = null,
        type: String? = null,
        sun: String? = null,
        wat: String? = null,
        mon: String? = null,
        air: Boolean? = null,
        poll: Boolean? = null,
        h: Float? = null,
        can: Float? = null,
        region: String? = null
    ) {
        isLoading = true
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // EXPLICIT MAPPING: Matches all 14 parameters in your Retrofit interface
                val response = RetrofitClient.instance.getPlants(
                    page = page,
                    searchQuery = query,
                    category = cat,
                    plantType = type,
                    sunlight = sun,
                    waterNeeds = wat,
                    floweringMonth = mon,
                    airPurifier = air,
                    pollinatorSupport = poll,
                    maxHeight = h,
                    maxCanopyWidth = can,
                    climateSuitability = sun,  // Map UI sun to model climate
                    soilType = mon,            // Map UI soil to model soil
                    regionState = region       // Map UI region to model region
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    val newPlants = body?.results ?: emptyList()
                    isLastPage = body?.next == null

                    withContext(Dispatchers.Main) {
                        if (page == 1) {
                            fullPlantList.clear()
                            fullPlantList.addAll(newPlants)
                            plantAdapter.updateList(fullPlantList)
                        } else {
                            plantAdapter.addItems(newPlants)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("SajeevVatika", "API Error: ${e.message}")
            } finally {
                withContext(Dispatchers.Main) { isLoading = false }
            }
        }
    }

    private fun openFilterBottomSheet() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_filter_sheet, null, false)
        dialog.setContentView(view)

        val tvToggle = view.findViewById<TextView>(R.id.tvToggleAdvanced)
        val llAdvanced = view.findViewById<LinearLayout>(R.id.llAdvancedFilters)
        val sliderHeight = view.findViewById<Slider>(R.id.sliderHeight)
        val sliderCanopy = view.findViewById<Slider>(R.id.sliderCanopy)

        tvToggle.setOnClickListener {
            if (llAdvanced.visibility == View.GONE) {
                llAdvanced.visibility = View.VISIBLE
                tvToggle.text = "Hide Advanced Specs (-)"
            } else {
                llAdvanced.visibility = View.GONE
                tvToggle.text = "Show Advanced Specs (+)"
            }
        }

        view.findViewById<Button>(R.id.btnApplyFilters).setOnClickListener {
            // SPEED FIX: Dismiss immediately so UI doesn't hang
            dialog.dismiss()

            currentPage = 1
            isLastPage = false

            fun getSpinnerValue(spinnerId: Int): String? {
                val spinner = view.findViewById<Spinner>(spinnerId)
                return if (spinner.selectedItemPosition == 0) null else spinner.selectedItem.toString()
            }

            // Capture selections from UI
            val selectedType = getSpinnerValue(R.id.spnPlantType)
            val selectedSun = getSpinnerValue(R.id.spnSunlight)
            val selectedWater = getSpinnerValue(R.id.spnWaterNeeds)
            val selectedSoil = getSpinnerValue(R.id.spnSoilType)
            val selectedRegion = getSpinnerValue(R.id.spnRegion)

            // Map Sunlight Text to Model Keywords for your 2k dataset
            val climateKeyword = when {
                selectedSun?.contains("Full") == true -> "Tropical"
                selectedSun?.contains("Partial") == true -> "Subtropical"
                else -> selectedSun
            }

            fetchPlantData(
                query = etSearchPlants.text.toString(),
                page = 1,
                type = selectedType,
                sun = climateKeyword,
                wat = selectedWater,
                mon = selectedSoil,
                region = selectedRegion,
                h = if (llAdvanced.visibility == View.VISIBLE) sliderHeight.value else null,
                can = if (llAdvanced.visibility == View.VISIBLE) sliderCanopy.value else null
            )

            Toast.makeText(this, "Filtering plants...", Toast.LENGTH_SHORT).show()
        }
        dialog.show()
    }
}