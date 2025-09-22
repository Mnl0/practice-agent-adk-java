package agents.multitool;

import com.google.adk.agents.BaseAgent; // ADK classes for defining LLM-based agents
import com.google.adk.agents.LlmAgent; // ADK classes for defining LLM-based agents
import com.google.adk.tools.Annotations; // annotation to document parameters in the tools
import com.google.adk.tools.FunctionTool; // turns methods into tools that the agent can invoke

import java.text.Normalizer; // to normalize texts (examples accents)
import java.time.ZoneId; // handling time zones and dates.
import java.time.ZonedDateTime; // handling time zones and dates.
import java.time.format.DateTimeFormatter; // handling time zones and dates.
import java.util.Map; // key/value structure to return responses.

public class CityTimeWeather {

    public static final BaseAgent AGENT =
            LlmAgent.builder()
                    .name("city_time_weather") // internal name of the agent
                    .model("gemini-1.5-flash") // used LLM model
                    .description("Agent to answer questions about the time and weather in a city.") // agent overview
                    .instruction("you are a helpful agent who can answer user questions about the time and weather in a city.") // instruction to guide your behavior
                    .tools( // defines which methods of this class will be exposed as tools
                            FunctionTool.create(CityTimeWeather.class,"getCurrentTime"),
                            FunctionTool.create(CityTimeWeather.class,"getCurrentWeather"))
                    .build();

    // method exposed as tool(tool) receives a city and returns a map with status and report.
    // The @schema notation describes the parameter for automatic documentation/use.
    public static Map<String, String> getCurrentTime(@Annotations.Schema(
            name = "city",
            description = "The name of the city for which to retrieve the current time")String city) {
        String normalizedCity =
                Normalizer.normalize(city, Normalizer.Form.NFD).trim().toLowerCase() // eliminates accents
                        .replaceAll("(\\p{IsM}+|\\p{IsP}+)","") // removes diacritical marks and punctuation
                        .replaceAll("\\s", "_"); // replace spaces with underscores
        return ZoneId.getAvailableZoneIds().stream() // spans all time zones
                .filter(zip -> zip.toLowerCase().endsWith("/"+ normalizedCity)) // Filter the one that ends with the normalized name of the city, for example "america/new_york"
                .findFirst()
                .map(
                        zid -> Map.of("status",
                                        "success",
                                        "report",
                                        "The current time in " + city + " is "
                                        + ZonedDateTime.now(ZoneId.of(zid)).format(DateTimeFormatter.ofPattern("HH:mm")) + ".")) // Build a map with status/success and report message with current time (HH:mm) in that city
                .orElse( Map.of("status",
                                "error",
                                "report",
                                "Sorry, I don't have timezone information for " + city + ".")); // returns a map with error status and an unavailability message
    }

    public static Map<String, String> getCurrentWeather(@Annotations.Schema(
            name = "city", description = "The name of the city for which to retrieve the weather report") String city) {
        if (city.equalsIgnoreCase("new york")){ // If the city is New York, it returns a fictitious weather report; if it is not New York, it returns an error.
            return Map.of("status", "success", "report", "The weather in New York is sunny with a temperature of 25 degrees Celsius (77 degrees" + " Fahrenheit).");
        }else{
            return Map.of("status","error","report","Weather information for " + city + " is invalid.");
        }
    }


}
