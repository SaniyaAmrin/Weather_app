package com.example.demo.weather.controller;

import com.example.demo.weather.model.WeatherHistory;
import com.example.demo.weather.repository.WeatherRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")  // allow frontend to connect
public class WeatherController {

    @Value("${openweather.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final WeatherRepository weatherRepository;

    public WeatherController(WeatherRepository weatherRepository) {
        this.weatherRepository = weatherRepository;
    }

    // ✅ Fetch weather by city + save to DB
    @GetMapping("/weather")
    public Object getWeatherByCity(@RequestParam String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                     + city + "&appid=" + apiKey + "&units=metric";

        Map response = restTemplate.getForObject(url, Map.class);

        if (response != null && response.containsKey("main")) {
            Map main = (Map) response.get("main");
            double temp = ((Number) main.get("temp")).doubleValue();
            double humidity = ((Number) main.get("humidity")).doubleValue();
            String desc = ((Map)((List) response.get("weather")).get(0)).get("description").toString();

            WeatherHistory history = new WeatherHistory();
            history.setCity(city);
            history.setTemperature(temp);
            history.setHumidity(humidity);        // ✅ added
            history.setDescription(desc);
            history.setRecordedAt(LocalDateTime.now()); // ✅ fixed

            weatherRepository.save(history); // save to MySQL
        }

        return response;
    }

    // ✅ Fetch weather by coordinates + save to DB
    @GetMapping("/weather/coords")
    public Object getWeatherByCoords(@RequestParam double lat, @RequestParam double lon) {
        String url = "https://api.openweathermap.org/data/2.5/weather?lat="
                     + lat + "&lon=" + lon + "&appid=" + apiKey + "&units=metric";

        Map response = restTemplate.getForObject(url, Map.class);

        if (response != null && response.containsKey("name")) {
            String city = response.get("name").toString();
            Map main = (Map) response.get("main");
            double temp = ((Number) main.get("temp")).doubleValue();
            double humidity = ((Number) main.get("humidity")).doubleValue();
            String desc = ((Map)((List) response.get("weather")).get(0)).get("description").toString();

            WeatherHistory history = new WeatherHistory();
            history.setCity(city);
            history.setTemperature(temp);
            history.setHumidity(humidity);        // ✅ added
            history.setDescription(desc);
            history.setRecordedAt(LocalDateTime.now()); // ✅ fixed

            weatherRepository.save(history);
        }

        return response;
    }

    // ✅ Get all stored weather history
    @GetMapping("/history")
    public List<WeatherHistory> getHistory() {
        return weatherRepository.findAll();
    }
}
