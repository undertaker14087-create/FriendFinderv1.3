package com.example.friendfinder;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class FriendConfig {
    // Usernames to draw lines to (case-insensitive). Edit config/friendfinder.json.
    public List<String> friends = new ArrayList<>(List.of("ExampleFriend1", "ExampleFriend2"));
    public String colorHex = "#00FF66";
    public float lineWidth = 1.5f;
    public double maxDistance = 0; // blocks; 0 = unlimited

    public transient float r = 0f, g = 1f, b = 0.4f;
    public transient Set<String> lower = new HashSet<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("friendfinder.json"); }

    public static FriendConfig load() {
        FriendConfig c;
        try {
            Path p = path();
            if (Files.exists(p)) c = GSON.fromJson(Files.readString(p), FriendConfig.class);
            else { c = new FriendConfig(); Files.writeString(p, GSON.toJson(c)); }
            if (c == null) c = new FriendConfig();
        } catch (Exception e) { c = new FriendConfig(); }
        c.prepare();
        return c;
    }

    private void prepare() {
        lower = new HashSet<>();
        if (friends != null) for (String f : friends) lower.add(f.toLowerCase(Locale.ROOT));
        try {
            int rgb = Integer.parseInt(colorHex.replace("#", ""), 16);
            r = ((rgb >> 16) & 255) / 255f; g = ((rgb >> 8) & 255) / 255f; b = (rgb & 255) / 255f;
        } catch (Exception e) { r = 0f; g = 1f; b = 0.4f; }
    }

    public boolean isFriend(String name) { return name != null && lower.contains(name.toLowerCase(Locale.ROOT)); }
}
