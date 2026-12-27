package gg.seakergg.cartography.book;

import java.util.Locale;
import java.util.Optional;

/** Ordered Map Book progression. Capacity -1 means no configured gameplay cap. */
public enum BookTier {
    LEATHER(9, "minecraft:leather", "Cartographer"),
    COPPER(18, "minecraft:copper_ingot", "Growing Collection"),
    IRON(27, "minecraft:iron_ingot", "Master Cartographer"),
    GOLD(36, "minecraft:gold_ingot", "Aren't it a bit addicted to exploring?"),
    DIAMOND(45, "minecraft:diamond", "I didn't think anyone will get this advancement"),
    NETHERITE(-1, "minecraft:netherite_ingot", "Wat da hail u say?");

    private final int capacity;
    private final String upgradeIngredient;
    private final String advancementName;

    BookTier(int capacity, String upgradeIngredient, String advancementName) {
        this.capacity = capacity;
        this.upgradeIngredient = upgradeIngredient;
        this.advancementName = advancementName;
    }

    public int capacity() { return capacity; }
    public String upgradeIngredient() { return upgradeIngredient; }
    public String advancementName() { return advancementName; }
    /** Stable lower-case key shared by the item model selector and tier texture files. */
    public String modelKey() { return name().toLowerCase(Locale.ROOT); }
    public boolean isUnlimited() { return capacity < 0; }

    public boolean canHold(int entryCount) {
        return entryCount >= 0 && (isUnlimited() || entryCount <= capacity);
    }

    public Optional<BookTier> next() {
        int nextOrdinal = ordinal() + 1;
        return nextOrdinal < values().length
                ? Optional.of(values()[nextOrdinal])
                : Optional.empty();
    }
}
