package com.qms.core.config;



import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public final class ConfigLoader {
    private static final Logger log = LogManager.getLogger(ConfigLoader.class);
    private ConfigLoader() {}

    public static Properties load(Path propertiesPath) throws IOException {
        log.info("Loading properties from {}", propertiesPath);
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(propertiesPath)) {
            props.load(in);
        }
        return props;
    }

    public static String prop(Properties p, String key, String defaultValue) {
        return p.getProperty(key, defaultValue);
    }

    public static int propInt(Properties p, String key, int defaultValue) {
        try { return Integer.parseInt(p.getProperty(key, String.valueOf(defaultValue))); }
        catch (NumberFormatException e) { return defaultValue; }
    }

    public static double propDouble(Properties p, String key, double defaultValue) {
        try { return Double.parseDouble(p.getProperty(key, String.valueOf(defaultValue))); }
        catch (NumberFormatException e) { return defaultValue; }
    }
}
