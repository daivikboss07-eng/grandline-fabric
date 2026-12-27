package com.grandline.system;

public enum Faction {
    CIVILIAN("civilian", "Civilian"),
    PIRATE("pirate", "Pirate"),
    MARINE("marine", "Marine"),
    BOUNTY_HUNTER("bounty_hunter", "Bounty Hunter");

    private final String id;
    private final String displayName;

    Faction(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Faction byId(String id) {
        for (Faction faction : values()) {
            if (faction.id.equalsIgnoreCase(id)) return faction;
        }
        return CIVILIAN;
    }
}
