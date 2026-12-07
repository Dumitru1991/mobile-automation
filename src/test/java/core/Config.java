package core;   // pachetul = folderul în care se află fișierul

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class Config {   // final = nimeni nu poate moșteni clasa (nu are sens)

    // Properties = o colecție cheie -> valoare, citită din fișierul .properties
    private static final Properties PROPS = new Properties();

    // Bloc static: rulează o singură dată, când clasa e folosită prima oară
    static {
        // Caută fișierul în src/test/resources (Maven îl pune pe "classpath")
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("config.properties nu a fost găsit în src/test/resources");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Nu pot citi config.properties", e);
        }
    }

    private Config() { }   // constructor privat: clasa are doar metode statice, nu se creează obiecte

    public static String get(String key) {
        // 1. O valoare dată din linia de comandă are prioritate: mvn test -Ddevice.name=emulator-5556
        String fromCommandLine = System.getProperty(key);
        if (fromCommandLine != null) {
            return fromCommandLine;
        }
        // 2. Altfel, valoarea din config.properties
        String value = PROPS.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Lipsește cheia din config.properties: " + key);
        }
        return value.trim();   // trim() elimină spațiile accidentale de la capete
    }
}