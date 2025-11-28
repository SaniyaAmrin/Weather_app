
package com.example.demo.weather.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.demo.weather.model.WeatherHistory;

@Repository
public interface WeatherRepository extends JpaRepository<WeatherHistory, Long> {
}
