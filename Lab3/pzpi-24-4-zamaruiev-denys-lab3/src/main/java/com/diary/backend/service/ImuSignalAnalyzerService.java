package com.diary.backend.service;

import com.diary.backend.entity.enums.GestureType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Математичний аналіз телеметрії акселерометра (IMU) для фільтрації хибних спрацювань
 * та обчислення індексу впевненості розпізнаного жесту.
 */
@Service
public class ImuSignalAnalyzerService {

    @Value("${app.imu.noise-threshold-g:1.15}")
    private double noiseThresholdG;

    @Value("${app.imu.high-confidence-g:1.65}")
    private double highConfidenceG;

    public record ImuAnalysisResult(
            double accelerationMagnitudeG,
            double confidenceScore,
            boolean noiseSuspected
    ) {}

    public ImuAnalysisResult analyze(GestureType gestureType, Map<String, Object> imuData) {
        if (imuData == null || imuData.isEmpty()) {
            return new ImuAnalysisResult(1.0, 0.75, false);
        }

        double ax = extractDouble(imuData, "ax", 0.0);
        double ay = extractDouble(imuData, "ay", 0.0);
        double az = extractDouble(imuData, "az", 1.0);
        double durationMs = extractDouble(imuData, "durationMs", 250.0);

        // Евклідова норма вектора прискорення: |a| = sqrt(ax^2 + ay^2 + az^2)
        double magnitude = Math.sqrt(ax * ax + ay * ay + az * az);

        // Відсіювання випадкового фонового шуму для динамічного жесту SHAKE
        boolean isNoise = (gestureType == GestureType.SHAKE) && (magnitude < noiseThresholdG);

        // Нормалізований коефіцієнт впевненості [0.0; 1.0] із урахуванням тривалості утримання
        double amplitudeFactor = Math.min(1.0, magnitude / highConfidenceG);
        double durationFactor = (gestureType == GestureType.LONG_PRESS)
                ? Math.min(1.0, durationMs / 800.0)
                : 1.0;

        double confidence = Math.round((0.7 * amplitudeFactor + 0.3 * durationFactor) * 100.0) / 100.0;
        double roundedMagnitude = Math.round(magnitude * 1000.0) / 1000.0;

        return new ImuAnalysisResult(roundedMagnitude, confidence, isNoise);
    }

    private double extractDouble(Map<String, Object> map, String key, double defaultValue) {
        Object val = map.get(key);
        if (val instanceof Number number) {
            return number.doubleValue();
        }
        if (val instanceof String str) {
            try {
                return Double.parseDouble(str);
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
}