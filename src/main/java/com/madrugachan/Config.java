package com.madrugachan;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("madrugachan.json");

    public boolean enabled = true;
    public boolean emptyOnly = false;
    public int delayTicks = 1;
    public boolean allowInScreens = false;
    public boolean showHud = true;
    public int hudX = 6;
    public int hudY = 6;
    public boolean warnWhenEmpty = true;

    public static Config load() {
        try {
            if (Files.exists(PATH)) {
                Config c = GSON.fromJson(Files.readString(PATH), Config.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) {}
        Config c = new Config();
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
        } catch (Exception ignored) {}
    }
}
