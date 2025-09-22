package agents.multitool;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LlmAgent;
/**
 * This is the main agent that acts as a router.
 * It has no tools of its own; it only knows the sub-agents and delegates tasks.
 */
public class RootAgent {
    public static final BaseAgent AGENT = LlmAgent.builder()
            .name("main_assistant")
            .model("gemini-1.5-flash")
            .instruction("You are a friendly and helpful main assistant. "
                    + "Your primary role is to understand the user's request and delegate it to the appropriate specialized sub-agent. "
                    + "First, greet the user, then analyze their query. "
                    + "Do not try to answer questions about time or weather yourself; always use the specialized agent for that.")
            // Here we register the other agents as "children" of this one.
            // The LLM will use their names and descriptions to know which one to call.
            .subAgents(CityTimeWeather.AGENT)
            .build();
}
