package com.fr.plugin.daterange.widget;

import com.fr.json.JSONArray;
import com.fr.json.JSONObject;
import com.fr.stable.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Local file-backed store for user-saved custom style presets in FineReport Designer.
 * Persists presets as UTF-8 JSON under ~/.finereport/ant-daterangepicker-presets.json
 * (overrideable via system property "ant.daterange.presets.file" for tests).
 */
public final class CustomStylePresetStore {

    public static final String SYS_PROP_FILE = "ant.daterange.presets.file";

    private CustomStylePresetStore() {
    }

    public static File getStoreFile() {
        String override = System.getProperty(SYS_PROP_FILE);
        if (StringUtils.isNotBlank(override)) {
            return new File(override.trim());
        }
        String home = System.getProperty("user.home", ".");
        return new File(new File(home, ".finereport"), "ant-daterangepicker-presets.json");
    }

    public static synchronized Map<String, AntDateRangeAppearance> loadAll() {
        Map<String, AntDateRangeAppearance> map = new LinkedHashMap<>();
        File file = getStoreFile();
        if (!file.exists() || !file.isFile()) {
            return map;
        }
        try {
            String content = readFileUtf8(file);
            if (StringUtils.isBlank(content)) {
                return map;
            }
            JSONArray arr = new JSONArray(content);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject entry = arr.optJSONObject(i);
                if (entry == null) continue;
                String name = entry.optString("name", "").trim();
                JSONObject appJson = entry.optJSONObject("appearance");
                if (name.isEmpty() || appJson == null) continue;
                AntDateRangeAppearance app = AntDateRangeAppearance.fromJSON(appJson);
                app.setStylePreset(AntDateRangeAppearance.toUserPresetKey(name));
                map.put(name, app);
            }
        } catch (Exception ignored) {
            // Keep resilient if preset file is malformed or unreadable
        }
        return map;
    }

    public static synchronized List<String> listNames() {
        return new ArrayList<>(loadAll().keySet());
    }

    public static synchronized boolean exists(String name) {
        if (StringUtils.isBlank(name)) return false;
        return loadAll().containsKey(name.trim());
    }

    public static synchronized AntDateRangeAppearance findPreset(String name) {
        if (StringUtils.isBlank(name)) return null;
        AntDateRangeAppearance found = loadAll().get(name.trim());
        return found == null ? null : found.clone();
    }

    public static synchronized AntDateRangeAppearance findPresetByKey(String key) {
        String name = AntDateRangeAppearance.extractUserPresetName(key);
        return name.isEmpty() ? null : findPreset(name);
    }

    public static synchronized boolean savePreset(String name, AntDateRangeAppearance appearance) {
        if (StringUtils.isBlank(name) || appearance == null) {
            return false;
        }
        String trimmed = name.trim();
        Map<String, AntDateRangeAppearance> all = loadAll();
        AntDateRangeAppearance copy = appearance.clone();
        copy.setStylePreset(AntDateRangeAppearance.toUserPresetKey(trimmed));
        all.put(trimmed, copy);
        return writeAll(all);
    }

    public static synchronized boolean deletePreset(String name) {
        if (StringUtils.isBlank(name)) {
            return false;
        }
        Map<String, AntDateRangeAppearance> all = loadAll();
        if (all.remove(name.trim()) == null) {
            return false;
        }
        return writeAll(all);
    }

    private static boolean writeAll(Map<String, AntDateRangeAppearance> all) {
        File file = getStoreFile();
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            return false;
        }
        try {
            JSONArray arr = JSONArray.create();
            for (Map.Entry<String, AntDateRangeAppearance> e : all.entrySet()) {
                JSONObject item = new JSONObject();
                item.put("name", e.getKey());
                item.put("appearance", e.getValue().toJSON());
                arr.add(item);
            }
            writeFileUtf8(file, arr.toString());
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private static String readFileUtf8(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = fis.read(buf)) != -1) {
                bos.write(buf, 0, len);
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static void writeFileUtf8(File file, String content) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content.getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }
    }
}
