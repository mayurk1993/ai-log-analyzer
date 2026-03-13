package io.jenkins.plugins;

import hudson.Extension;
import hudson.model.Run;
import hudson.model.TaskListener;
import hudson.model.listeners.RunListener;
import java.util.logging.Logger;
import java.util.logging.Level;

import java.util.List;

@Extension
public class BuildListener extends RunListener<Run<?, ?>>{
    
    private static final Logger LOGGER = Logger.getLogger(BuildListener.class.getName());
    
    public BuildListener() {
        LOGGER.info("AI Log Analyzer BuildListener initialized");
    }

    @Override
    public void onStarted(Run<?, ?> run, TaskListener listener) {
        LOGGER.info("AI Plugin: Build started: " + run.getDisplayName());
        listener.getLogger().println("AI Plugin: Build started");
    }

    @Override
    public void onCompleted(Run<?, ?> run, TaskListener listener){
        LOGGER.info("AI Plugin: onCompleted called for build: " + run.getDisplayName());
        listener.getLogger().println("AI Plugin: Build Completed!");

        try{
            List<String> logs = run.getLog(500);

            StringBuilder errors = new StringBuilder();

            for(String line : logs){
                if(line.contains("ERROR") || line.contains("Exception") || line.contains("FAILED")){
                    errors.append(line).append("\n");
                }
            }

            listener.getLogger().println("AI Plugin Error Summary");
            listener.getLogger().println(errors.toString());

            String suggestion = AiService.analyzeLogs(errors.toString());
            listener.getLogger().println("AI suggestions: ");
            listener.getLogger().println(suggestion);

            
            run.addAction(new AiAnalysisAction(suggestion));

        }
        catch (Exception e){
            LOGGER.log(Level.WARNING, "Error in AI Log Analyzer", e);
            listener.getLogger().println("AI Plugin Error: " + e.getMessage());
        }
    }

    @Override
    public void onFinalized(Run<?, ?> run) {
        LOGGER.info("AI Plugin: Build finalized: " + run.getDisplayName());
    }
}