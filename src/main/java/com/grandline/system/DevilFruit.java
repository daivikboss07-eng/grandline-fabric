package com.grandline.system;

import java.util.List;

public enum DevilFruit {
    NONE("none", "None", List.of("Quick Strike", "Heavy Kick")),
    FLAME("flame", "Flare-Flare Fruit", List.of("Fire Fist", "Flame Pillar", "Flare Dash")),
    RUBBER("rubber", "Stretch-Stretch Fruit", List.of("Rubber Pistol", "Rocket Launch", "Gatling Flurry")),
    QUAKE("quake", "Tremor-Tremor Fruit", List.of("Shockwave Punch", "Sea Quake", "Air Crack")),
    ICE("ice", "Frost-Frost Fruit", List.of("Ice Saber", "Glacier Path", "Frost Nova"));

    private final String id;
    private final String displayName;
    private final List<String> techniques;

    DevilFruit(String id, String displayName, List<String> techniques) {
        this.id = id;
        this.displayName = displayName;
        this.techniques = techniques;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getTechniques() {
        return techniques;
    }

    public String getTechniqueName(int index) {
        if (techniques.isEmpty()) return "None";
        int safe = Math.floorMod(index, techniques.size());
        return techniques.get(safe);
    }

    public static DevilFruit byId(String id) {
        for (DevilFruit fruit : values()) {
            if (fruit.id.equalsIgnoreCase(id)) return fruit;
        }
        return NONE;
    }
}
