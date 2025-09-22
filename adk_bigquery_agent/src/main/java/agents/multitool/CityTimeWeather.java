package agents.multitool;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations;
import com.google.adk.tools.FunctionTool;

import java.text.Normalizer;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class CityTimeWeather {

    public static final BaseAgent AGENT =
            LlmAgent.builder()
                    .name("city_time_weather")
                    .model("gemini-1.5-flash")
                    .description("Agent to answer questions about the time and weather in a city.")
                    .instruction("you are a helpful agent who can answer user questions about the time and weather in a city.")
                    .tools(
                            FunctionTool.create(CityTimeWeather.class,"getCurrentTime"),
                            FunctionTool.create(CityTimeWeather.class,"getCurrentWeather"))
                    .build();

    public static Map<String, String> getCurrentTime(@Annotations.Schema(
            name = "city",
            description = "The name of the city for which to retrieve the current time")String city) {
        String normalizedCity =
                Normalizer.normalize(city, Normalizer.Form.NFD).trim().toLowerCase()
                        .replaceAll("(\\p{IsM}+|\\p{IsP}+)","")
                        .replaceAll("\\s", "_");
        return ZoneId.getAvailableZoneIds().stream()
                .filter(zip -> zip.toLowerCase().endsWith("/"+ normalizedCity))
                .findFirst()
                .map(
                        zid -> Map.of("status",
                                        "success",
                                        "report",
                                        "The current time in " + city + " is "
                                        + ZonedDateTime.now(ZoneId.of(zid)).format(DateTimeFormatter.ofPattern("HH:mm")) + "."))
                .orElse( Map.of("status",
                                "error",
                                "report",
                                "Sorry, I don't have timezone information for " + city + "."));
    }

    public static Map<String, String> getCurrentWeather(@Annotations.Schema(
            name = "city", description = "The name of the city for which to retrieve the weather report") String city) {
        if (city.equalsIgnoreCase("new york")){
            return Map.of("status", "success", "report", "The weather in New York is sunny with a temperature of 25 degrees Celsius (77 degrees" + " Fahrenheit).");
        }else{
            return Map.of("status","error","report","Weather information for " + city + " is invalid.");
        }
    }


}
