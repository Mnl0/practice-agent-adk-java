package agents.multitool;

import com.google.adk.agents.BaseAgent;
import com.google.adk.web.AdkWebServer;

import java.util.ArrayList;
import java.util.List;

public class AgentLauncher {
    public static void main(String[] args) {
        List<BaseAgent> allAgents = new ArrayList<>();
        allAgents.add(CityTimeWeather.AGENT);
        System.out.println("Started server with " + allAgents.size() + " agents");
        AdkWebServer.start(allAgents.toArray(new BaseAgent[0]));
    }
}
