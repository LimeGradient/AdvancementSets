package dev.limegradient.achievementsets;

public class AdvancementSet {
    public String id;
    public String name;
    public String icon;
    public String[] advancements;

    public AdvancementSet(String id, String name, String icon, String[] advancements) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.advancements = advancements;
    }

    public String validate() {
        if (id == null || id.isBlank()) return "Missing \"id\"";
        if (name == null || name.isBlank()) return "Missing \"name\"";
        if (icon == null || icon.isBlank()) return "Missing \"icon\"";
        if (advancements == null || advancements.length == 0) return "Missing \"advancements\"";

        return null;
    }
}
