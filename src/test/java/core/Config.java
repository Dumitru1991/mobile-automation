package core;   // package = the folder the file lives in

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {   // final = no class can extend it (there is no reason to)

    // Properties = a key -> value collection, read from the .properties file
    private static final Properties PROPS = new Properties();

    // Static block: runs once, the first time the class is used
    static {
        // Look for the file in src/test/resources (Maven puts it on the "classpath")
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties was not found in src/test/resources");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read config.properties", e);
        }
    }

    private Config() { }   // private constructor: the class only has static methods, no objects are created

    public static String get(String key) {
        // 1. A value given on the command line wins: mvn test -Ddevice.name=emulator-5556
        String fromCommandLine = System.getProperty(key);
        if (fromCommandLine != null) {
            return fromCommandLine;
        }
        // 2. Otherwise, the value from config.properties
        String value = PROPS.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Missing key in config.properties: " + key);
        }
        return value.trim();   // trim() removes accidental spaces at both ends
    }
}
