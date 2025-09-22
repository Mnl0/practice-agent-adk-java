package agents.multitool;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.Annotations.Schema;
import com.google.adk.tools.FunctionTool;
// ✅ PASO 1: Importar el AdkWebServer
import com.google.adk.web.AdkWebServer;
import java.text.Normalizer;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class WebAppAgent {

  public static final BaseAgent AGENT =
      LlmAgent.builder()
          .name("web_multi_tool_agent")
          .model("gemini-1.5-flash")
          .description("Agent (from Web UI) for time and weather in a city.")
          .instruction(
              "You are a helpful agent who can answer user questions about the time and weather in a city.")
          .tools(
              FunctionTool.create(WebAppAgent.class, "getCurrentTime"),
              FunctionTool.create(WebAppAgent.class, "getWeather"))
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
                "Sorry, I don`t have timezone information for " + city + "."));
  }

  public static Map<String, String> getWeather(
      @Schema(
              name = "city",
              description = "The name of the city for which to retrieve the weather report")
          String city) {
    if (city.toLowerCase().contains("new york")) {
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

  // ✅ PASO 2: Añadir el método main() para iniciar el servidor con este agente.
  public static void main(String[] args) {
    AdkWebServer.start(AGENT);
  }
}
