package io.jenkins.plugins;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.io.OutputStream;

public class AiService {
    
    private static String escapeJsonString(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static String analyzeLogs(String logs){

        try{
            URL url = new URL("http://localhost:11434/api/generate");

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String prompt = 
            "You are a devops expert. Analyze the Jenkins pipeline failure log below. "
            + "Identify the root cause and suggest a short fix.\n\n"
            + "ERROR LOG: \n"
            + logs
            + "\n\nReturn response in this format:\n"
            + "Root cause:\n"
            + "Fix: ";
            String jsonInput = 
                "{\"model\":\"tinyllama\",\"prompt\":\"" +
                        escapeJsonString(prompt) +
                        "\",\"stream\":false}";

            OutputStream os = conn.getOutputStream();
            os.write(jsonInput.getBytes());
            os.flush();
            os.close();

            Scanner scanner = new Scanner(conn.getInputStream());

            StringBuilder response = new StringBuilder();

            while(scanner.hasNext()){
                response.append(scanner.nextLine());
            }

            scanner.close();

            // Parse JSON response to extract just the text
            String jsonResponse = response.toString();
            int responseIndex = jsonResponse.indexOf("\"response\":\"");
            if(responseIndex != -1) {
                int startIndex = responseIndex + 12; // length of "response":"
                int endIndex = jsonResponse.indexOf("\"", startIndex);
                if(endIndex != -1) {
                    String textResponse = jsonResponse.substring(startIndex, endIndex);
                    // Unescape JSON special characters
                    textResponse = textResponse.replace("\\n", "\n")
                            .replace("\\\"", "\"")
                            .replace("\\\\", "\\");
                    return textResponse;
                }
            }

            return jsonResponse;

        }catch(Exception e){
            return "AI analysis failed: " + e.getMessage();
        }
    }
}
