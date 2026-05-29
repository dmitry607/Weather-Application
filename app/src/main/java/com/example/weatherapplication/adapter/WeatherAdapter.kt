package com.example.weatherapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapplication.R
import com.example.weatherapplication.model.CityWeatherItem
import com.example.weatherapplication.model.CurrentWeather
import com.example.weatherapplication.model.DailyWeather
import com.example.weatherapplication.util.WeatherUtils

class WeatherAdapter(private val items: List<CityWeatherItem>) :
    RecyclerView.Adapter<WeatherAdapter.WeatherViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WeatherViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_weather, parent, false)
        return WeatherViewHolder(view)
    }

    override fun onBindViewHolder(holder: WeatherViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class WeatherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val tvCityName: TextView = itemView.findViewById(R.id.tvCityName)
        private val tvCountry: TextView = itemView.findViewById(R.id.tvCountry)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.progressBar)
        private val layoutWeatherData: LinearLayout = itemView.findViewById(R.id.layoutWeatherData)
        private val tvEmoji: TextView = itemView.findViewById(R.id.tvEmoji)
        private val tvCurrentTemp: TextView = itemView.findViewById(R.id.tvCurrentTemp)
        private val tvWeatherDesc: TextView = itemView.findViewById(R.id.tvWeatherDesc)
        private val tvWindSpeed: TextView = itemView.findViewById(R.id.tvWindSpeed)
        private val tvCoordinates: TextView = itemView.findViewById(R.id.tvCoordinates)
        private val layoutForecast: LinearLayout = itemView.findViewById(R.id.layoutForecast)
        private val tvDay1: TextView = itemView.findViewById(R.id.tvDay1)
        private val tvDay2: TextView = itemView.findViewById(R.id.tvDay2)
        private val tvDay3: TextView = itemView.findViewById(R.id.tvDay3)
        private val tvDay4: TextView = itemView.findViewById(R.id.tvDay4)
        private val tvDay5: TextView = itemView.findViewById(R.id.tvDay5)
        private val tvError: TextView = itemView.findViewById(R.id.tvError)

        fun bind(item: CityWeatherItem) {
            tvCityName.text = item.cityInfo.name
            tvCountry.text = "🌍 ${item.cityInfo.country}"
            tvCoordinates.text = String.format(
                "%.2f°N  %.2f°E",
                item.cityInfo.latitude,
                item.cityInfo.longitude
            )

            when {
                item.isLoading -> {
                    progressBar.visibility = View.VISIBLE
                    layoutWeatherData.visibility = View.GONE
                    layoutForecast.visibility = View.GONE
                    tvError.visibility = View.GONE
                }
                item.hasError -> {
                    progressBar.visibility = View.GONE
                    layoutWeatherData.visibility = View.GONE
                    layoutForecast.visibility = View.GONE
                    tvError.visibility = View.VISIBLE
                    tvError.text = "⚠️ ${item.errorMessage}"
                }
                else -> {
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.GONE
                    layoutWeatherData.visibility = View.VISIBLE
                    layoutForecast.visibility = View.VISIBLE
                    bindCurrentWeather(item)
                    bindDailyForecast(item)
                }
            }
        }


        private fun bindCurrentWeather(item: CityWeatherItem) {
            val cw = item.weatherResponse?.currentWeather ?: return
            tvEmoji.text = WeatherUtils.getWeatherEmoji(cw.weatherCode, cw.isDay)
            tvCurrentTemp.text = WeatherUtils.formatTemperature(cw.temperature)
            tvWeatherDesc.text = WeatherUtils.getWeatherDescription(cw.weatherCode)
            tvWindSpeed.text = "💨 Ветер: ${WeatherUtils.formatWindSpeed(cw.windSpeed)}"
        }

        private fun bindDailyForecast(item: CityWeatherItem) {
            val daily = item.weatherResponse?.daily
            if (daily == null || daily.daysCount == 0) {
                layoutForecast.visibility = View.GONE
                return
            }

            val dayViews = arrayOf(tvDay1, tvDay2, tvDay3, tvDay4, tvDay5)
            val daysToShow = minOf(5, daily.daysCount)

            for (i in dayViews.indices) {
                if (i < daysToShow) {
                    dayViews[i].visibility = View.VISIBLE
                    val date = daily.time[i]
                    val dayName = if (i == 0) "Сегодня" else WeatherUtils.getDayOfWeek(date)
                    val maxTemp = WeatherUtils.formatTemperature(daily.getSafeMax(i))
                    val minTemp = WeatherUtils.formatTemperature(daily.getSafeMin(i))
                    val emoji = WeatherUtils.getWeatherEmoji(daily.getSafeWeatherCode(i), true)

                    dayViews[i].text = String.format(
                        "%s  %s  %s / %s", dayName, emoji, maxTemp, minTemp
                    )
                } else {
                    dayViews[i].visibility = View.GONE
                }
            }
        }
    }
}