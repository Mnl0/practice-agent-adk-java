package agents.multitool;

import com.google.adk.agents.BaseAgent;
import com.google.adk.web.AdkWebServer;
import java.util.ArrayList;
import java.util.List;

public class AgentLauncher {
    public static void main(String[] args) {
        List<BaseAgent> allAgents = new ArrayList<>();

        allAgents.add(CityTimeWeather.AGENT);
        allAgents.add(WebAppAgent.AGENT);

        System.out.println("Iniciando servidor con " + allAgents.size() + " agentes...");

        AdkWebServer.start(allAgents.toArray(new BaseAgent[0]));
    }
}
