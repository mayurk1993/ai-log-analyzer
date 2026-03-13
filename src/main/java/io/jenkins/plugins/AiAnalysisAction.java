package io.jenkins.plugins;

import hudson.model.Action;

public class AiAnalysisAction implements Action{

    private final String analysis;

    public AiAnalysisAction(String analysis){
        this.analysis = analysis;
    }

    public String getAnalysis(){
        return analysis;
    }

    @Override
    public String getIconFileName(){
        return "symbol-analytics";
    }

    @Override
    public String getDisplayName(){
        return "AI Log Analysis";
    }

    @Override
    public String getUrlName(){
        return "ai-analysis";
    }
}