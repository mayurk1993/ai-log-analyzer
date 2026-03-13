package io.jenkins.plugins;

import hudson.Extension;
import jenkins.model.GlobalConfiguration;
import org.kohsuke.stapler.DataBoundSetter;

@Extension
public class AiPluginConfiguration extends GlobalConfiguration {

    private boolean enabled;
    private String ollamaUrl = "http://localhost:11434";
    private String modelName = "tinyllama";

    public AiPluginConfiguration(){
        load();
    }

    public static AiPluginConfiguration get(){
        return GlobalConfiguration.all().get(AiPluginConfiguration.class);
    }

    @Override
    public String getDisplayName() {
        return "AI Log Analyzer";
    }

    public boolean isEnabled(){
        return enabled;
    }

    @DataBoundSetter
    public void setEnabled(boolean enabled){
        this.enabled = enabled;
        save();
    }

    public String getOllamaUrl(){
        return ollamaUrl;
    }

    @DataBoundSetter
    public void setOllamaUrl(String ollamaUrl){
        this.ollamaUrl = ollamaUrl;
        save();
    }

    public String getModelName(){
        return modelName;
    }

    @DataBoundSetter
    public void setModelName(String modelName){
        this.modelName = modelName;
        save();
    }

}