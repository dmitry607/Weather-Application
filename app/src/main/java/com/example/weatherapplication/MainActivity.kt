package com.example.weatherapplication

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapplication.adapter.WeatherAdapter
import com.example.weatherapplication.api.ApiNinjasClient
import com.example.weatherapplication.api.ApiNinjasService
import com.example.weatherapplication.api.OpenMeteoClient
import com.example.weatherapplication.api.OpenMeteoService
import com.example.weatherapplication.model.CityInfo
import com.example.weatherapplication.model.CityWeatherItem
import com.example.weatherapplication.model.WeatherResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    companion object {
        private const val API_NINJAS_KEY = "LHb6YonyTmxValpfEWcBK5QMn3E9pu7qbkC4vtZE"
        private const val DAILY_PARAMS = "temperature_2m_max,temperature_2m_min,weathercode,wind_speed_10m_max"
        private val DEFAULT_CITIES = listOf("Moscow", "Kazan", "Saint Petersburg", "Novosibirsk", "Vladivostok")
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: WeatherAdapter
    private lateinit var btnAddCity: Button
    private val cityWeatherList = mutableListOf<CityWeatherItem>()
    private var pendingRequests = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        loadDefaultCities()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        btnAddCity = findViewById(R.id.btnAddCity)

        btnAddCity.setOnClickListener { showAddCityDialog() }
    }

    private fun setupRecyclerView() {
        adapter = WeatherAdapter(cityWeatherList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadDefaultCities() {
        DEFAULT_CITIES.forEach { city ->
            startCityWeatherLoad(city)
        }
    }

    private fun showAddCityDialog() {
        val input = EditText(this).apply {
            hint = "Например: Izhevsk"
            isSingleLine = true
            val padding = (16 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }

        AlertDialog.Builder(this)
            .setTitle("Добавить город")
            .setMessage("Введите название города на английском")
            .setView(input)
            .setPositiveButton("Добавить") { _, _ ->
                val cityName = input.text.toString().trim()
                when {
                    cityName.isEmpty() -> {
                        Toast.makeText(this, "Введите название города", Toast.LENGTH_SHORT).show()
                    }
                    cityWeatherList.any { it.cityInfo.name.equals(cityName, ignoreCase = true) } -> {
                        Toast.makeText(this, "Город уже в списке", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        startCityWeatherLoad(cityName)
                    }
                }
            }
            .setNegativeButton("Отмена") { dialog, _ -> dialog.cancel() }
            .show()
    }

    private fun startCityWeatherLoad(cityName: String) {
        incrementPending()

        val service = ApiNinjasClient.getClient().create(ApiNinjasService::class.java)
        val call = service.getCityCoordinates(API_NINJAS_KEY, cityName)

        call.enqueue(object : Callback<List<CityInfo>> {
            override fun onResponse(call: Call<List<CityInfo>>, response: Response<List<CityInfo>>) {
                if (response.isSuccessful && response.body() != null && response.body()!!.isNotEmpty()) {
                    val cityInfo = response.body()!![0]
                    val item = CityWeatherItem(cityInfo)
                    addItemToList(item)
                    loadWeatherData(item)
                } else {
                    decrementPending()
                    showToast("Город не найден: $cityName")
                }
            }

            override fun onFailure(call: Call<List<CityInfo>>, t: Throwable) {
                decrementPending()
                showToast("Ошибка сети: ${t.message}")
            }
        })
    }

    private fun loadWeatherData(item: CityWeatherItem) {
        val service = OpenMeteoClient.getClient().create(OpenMeteoService::class.java)
        val call = service.getWeather(
            item.cityInfo.latitude,
            item.cityInfo.longitude,
            true,
            DAILY_PARAMS,
            "auto",
            7
        )

        call.enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                decrementPending()
                val index = cityWeatherList.indexOf(item)
                if (index == -1) return

                if (response.isSuccessful && response.body() != null) {
                    item.updateWeatherResponse(response.body()!!)
                } else {
                    item.updateError("Ошибка API: ${response.code()}")
                }
                adapter.notifyItemChanged(index)
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                decrementPending()
                val index = cityWeatherList.indexOf(item)
                if (index == -1) return

                item.updateError("Нет соединения")
                adapter.notifyItemChanged(index)
            }
        })
    }

    private fun addItemToList(item: CityWeatherItem) {
        cityWeatherList.add(item)
        adapter.notifyItemInserted(cityWeatherList.size - 1)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun incrementPending() {
        pendingRequests++
        btnAddCity.isEnabled = pendingRequests == 0
    }

    private fun decrementPending() {
        pendingRequests = maxOf(0, pendingRequests - 1)
        btnAddCity.isEnabled = pendingRequests == 0
    }
}
