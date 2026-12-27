package com.alexduzi.sensors.temperature.monitoring.api.controller;

import com.alexduzi.sensors.temperature.monitoring.api.model.SensorAlertInput;
import com.alexduzi.sensors.temperature.monitoring.api.model.SensorAlertOutput;
import com.alexduzi.sensors.temperature.monitoring.domain.model.SensorAlert;
import com.alexduzi.sensors.temperature.monitoring.domain.model.SensorId;
import com.alexduzi.sensors.temperature.monitoring.domain.repository.SensorAlertRepository;
import io.hypersistence.tsid.TSID;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "/api/sensors/{sensorId}/alert")
@RequiredArgsConstructor
public class SensorAlertController {

    private final SensorAlertRepository sensorAlertRepository;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public SensorAlertOutput get(@PathVariable TSID sensorId) {
        SensorAlert sensorAlert = getOrFail(sensorId);
        return SensorAlertOutput.builder()
                .id(sensorAlert.getId().getValue())
                .maxTemperature(sensorAlert.getMaxTemperature())
                .minTemperature(sensorAlert.getMinTemperature())
                .build();
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public SensorAlertOutput update(@PathVariable TSID sensorId, @RequestBody SensorAlertInput input) {
        sensorAlertRepository.findById(new SensorId(sensorId))
                .ifPresentOrElse(sensorAlert1 -> {
                    sensorAlert1.setMaxTemperature(input.getMaxTemperature());
                    sensorAlert1.setMinTemperature(input.getMinTemperature());
                    sensorAlertRepository.saveAndFlush(sensorAlert1);
                }, () -> sensorAlertRepository.saveAndFlush(SensorAlert.builder()
                        .id(new SensorId(sensorId))
                        .maxTemperature(input.getMaxTemperature())
                        .minTemperature(input.getMinTemperature())
                        .build()));
        return sensorAlertRepository.findById(new SensorId(sensorId)).map(sensorAlert -> SensorAlertOutput.builder()
                .id(sensorAlert.getId().getValue())
                .maxTemperature(sensorAlert.getMaxTemperature())
                .minTemperature(sensorAlert.getMinTemperature())
                .build()).get();
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable TSID sensorId) {
        SensorAlert sensorAlert = getOrFail(sensorId);
        sensorAlertRepository.deleteById(sensorAlert.getId());
    }

    private @NonNull SensorAlert getOrFail(TSID sensorId) {
        return sensorAlertRepository.findById(new SensorId(sensorId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
