package com.certverify.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Reads app.properties; environment variables (KEY_NAME form) override. Secrets stay server-side. */
public final class Config {
    private static final Properties P = new Properties();
    static {
        try (InputStream in = Config.class.getResourceAsStream("/app.properties")) {
            if (in != null) P.load(in);
        } catch (IOException e) { throw new ExceptionInInitializerError(e); }
    }
    private Config() {}

    public static String get(String key, String def) {
        String env = System.getenv(key.toUpperCase().replace('.', '_'));
        if (env != null && !env.isEmpty()) return env;
        String v = P.getProperty(key);
        return (v == null || v.isEmpty()) ? def : v;
    }

    public static Path uploadDir() {
        return Paths.get(get("UPLOAD_DIR", System.getProperty("user.home") + "/certverify-uploads"));
    }
}
