package dev.dsmnh.horizon.chat.config;

import static org.junit.Assert.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.After;
import org.junit.Test;

public class AvatarPreferencesMigrationTest {
    private File root;
    private static void write(File f, String s) throws Exception { if (!f.getParentFile().isDirectory()) assertTrue(f.getParentFile().mkdirs()); Files.write(f.toPath(), s.getBytes(StandardCharsets.UTF_8)); }
    @After public void cleanup() throws Exception { Config.dir = null; if (root != null) delete(root); }
    private static void delete(File f) { File[] cs = f.listFiles(); if (cs != null) for (File c : cs) delete(c); f.delete(); }
    @Test public void importsLegacyPreferencesReadOnlyWhenNewKeysAreAbsent() throws Exception {
        root = Files.createTempDirectory("horizon-avatar-pref-").toFile(); File cfg = new File(root, "config/gtnchat");
        File legacy = new File(root, "SkinCache/config.json"); String original = "{\"enabled\":true,\"providers\":{},\"chatAvatars\":{\"enabled\":false,\"overrideNecroTempus\":false}}";
        write(legacy, original); write(new File(cfg, "config.yml"), "debug: false\n"); Config.dir = cfg; Config.reload();
        assertFalse(Config.avatarsEnabled); assertFalse(Config.avatarsOverrideNecroTempus); assertEquals(original, new String(Files.readAllBytes(legacy.toPath()), StandardCharsets.UTF_8));
    }
    @Test public void explicitNewKeysWinAndDefaultsContainOwnership() throws Exception {
        root = Files.createTempDirectory("horizon-avatar-pref-").toFile(); File cfg = new File(root, "config/gtnchat");
        write(new File(root, "SkinCache/config.json"), "{\"chatAvatars\":{\"enabled\":false,\"overrideNecroTempus\":false}}");
        write(new File(cfg, "config.yml"), "avatars:\n  enabled: true\n  overrideNecroTempus: false\n"); Config.dir = cfg; Config.reload();
        assertTrue(Config.avatarsEnabled); assertFalse(Config.avatarsOverrideNecroTempus);
        java.io.InputStream in = Config.class.getResourceAsStream("/defaults/config.yml"); assertNotNull(in); java.util.Scanner scanner = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A"); String defaults = scanner.hasNext() ? scanner.next() : ""; scanner.close();
        assertTrue(defaults.contains("avatars:\n  enabled: true")); assertTrue(defaults.contains("overrideNecroTempus: true"));
    }
}
