package agents.multitool;

/*
 * Copyright 2025 Google LLC
 * ... (resto de la licencia)
 */

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;
// Se elimina la importación de AdkWebServer, ya no es necesaria aquí.
import java.text.Normalizer;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Clase de agente simplificada. Solo define el agente y sus herramientas.
 * Ya no se encarga de iniciar el servidor.
 */
public class CityTimeWeather {

    // Renombrado de ROOT_AGENT a AGENT para mantener consistencia
    public static final BaseAgent AGENT =
            LlmAgent.builder()
                    .name("city_time_weather_agent") // Nombre actualizado
                    .model("gemini-1.5-flash")
                    .description("Agent to answer questions about the time and weather in a city.")
                    .instruction(
                            "You are a helpful agent who can answer user questions about the time and weather in"
                                    + " a city.")
                    .tools(
                            FunctionTool.create(CityTimeWeather.class, "getCurrentTime"),
                            FunctionTool.create(CityTimeWeather.class, "getWeather"))
                    .build();

    public static Map<String, String> getCurrentTime(
            @Schema(
                    name = "city",
                    description = "The name of the city for which to retrieve the current time")
            String city) {
        String normalizedCity =
                Normalizer.normalize(city, Normalizer.Form.NFD)
                        .trim()
                        .toLowerCase()
                        .replaceAll("(\\p{IsM}+|\\p{IsP}+)", "")
                        .replaceAll("\\s+", "_");

        return ZoneId.getAvailableZoneIds().stream()
                .filter(zid -> zid.toLowerCase().endsWith("/" + normalizedCity))
                .findFirst()
                .map(
                        zid ->
                                Map.of(
                                        "status",
                                        "success",
                                        "report",
                                        "The current time in "
                                                + city
                                                + " is "
                                                + ZonedDateTime.now(ZoneId.of(zid))
                                                .format(DateTimeFormatter.ofPattern("HH:mm"))
                                                + "."))
                .orElse(
                        Map.of(
                                "status",
                                "error",
                                "report",
                                "Sorry, I don't have timezone information for " + city + "."));
    }

    public static Map<String, String> getWeather(
            @Schema(
                    name = "city",
                    description = "The name of the city for which to retrieve the weather report")
            String city) {
        if (city.equalsIgnoreCase("new york")) {
            return Map.of(
                    "status",
                    "success",
                    "report",
                    "The weather in New York is sunny with a temperature of 25 degrees Celsius (77 degrees"
                            + " Fahrenheit).");

        } else {
            return Map.of(
                    "status", "error", "report", "Weather information for " + city + " is not available.");
        }
    }

    // ELIMINAMOS EL MÉTODO main(). El AgentLauncher se encarga de esto ahora.
    /*
    public static void main(String[] args) {
        AdkWebServer.start(AGENT);
    }
    */
}
