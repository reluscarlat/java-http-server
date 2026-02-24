package org.example.httpserver.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import org.example.httpserver.util.Json;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;

public class ConfigurationManager {

    private static ConfigurationManager configurationManager;
    private static Configuration currentConfiguration;

    private ConfigurationManager() {}

    public static synchronized ConfigurationManager getInstance() {
        if(configurationManager == null) {
            configurationManager = new ConfigurationManager();
        }
        return configurationManager;
    }

    /**
     * Used to load a configuration file by path provided
     * @param filePath
     */
    public void loadConfigurationFile(String filePath) {

        FileReader fileReader = null;
        try{
            fileReader = new FileReader(filePath);
        } catch (FileNotFoundException e) {
            throw new HttpConfigurationException(e);
        }

        StringBuffer stringBuffer = new StringBuffer();
        int i;
        try {
            while((i = fileReader.read()) != -1) {
                stringBuffer.append((char)i);
            }
        } catch (IOException e) {
            throw new HttpConfigurationException(e);
        }

        JsonNode conf = null;
        try {
            conf = Json.parse(stringBuffer.toString());
        } catch (IOException e) {
            throw new HttpConfigurationException("Error parsing the Configuration File",e);
        }

        try {
            currentConfiguration = Json.fromJson(conf, Configuration.class);
        } catch (JsonProcessingException e) {
            throw new HttpConfigurationException("Error parsing the Configuration file, internal",e);
        }

    }

    /**
     * Returns
     */
    public Configuration getCurrentConfiguration() {
        if(currentConfiguration == null) {
            throw new HttpConfigurationException("No current configuration set.");
        } else {
            return currentConfiguration;
        }
    }
}
