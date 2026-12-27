package gg.seakergg.cartography.book;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookTierTest {
    @Test
    void tiersFollowTheSpecifiedProgressionAndCapacities() {
        assertArrayEquals(
                new BookTier[] {
                        BookTier.LEATHER, BookTier.COPPER, BookTier.IRON,
                        BookTier.GOLD, BookTier.DIAMOND, BookTier.NETHERITE
                },
                BookTier.values());
        assertEquals(9, BookTier.LEATHER.capacity());
        assertEquals(18, BookTier.COPPER.capacity());
        assertEquals(27, BookTier.IRON.capacity());
        assertEquals(36, BookTier.GOLD.capacity());
        assertEquals(45, BookTier.DIAMOND.capacity());
        assertTrue(BookTier.NETHERITE.isUnlimited());
    }

    @Test
    void eachTierAcceptsItsCapacityButRejectsOverflowAndNegativeCounts() {
        for (BookTier tier : BookTier.values()) {
            assertTrue(tier.canHold(0));
            assertFalse(tier.canHold(-1));
            if (tier.isUnlimited()) {
                assertTrue(tier.canHold(Integer.MAX_VALUE));
            } else {
                assertTrue(tier.canHold(tier.capacity()));
                assertFalse(tier.canHold(tier.capacity() + 1));
            }
        }
    }

    @Test
    void upgradeIngredientsMatchTheSpecifiedTierOrder() {
        assertEquals("minecraft:leather", BookTier.LEATHER.upgradeIngredient());
        assertEquals("minecraft:copper_ingot", BookTier.COPPER.upgradeIngredient());
        assertEquals("minecraft:iron_ingot", BookTier.IRON.upgradeIngredient());
        assertEquals("minecraft:gold_ingot", BookTier.GOLD.upgradeIngredient());
        assertEquals("minecraft:diamond", BookTier.DIAMOND.upgradeIngredient());
        assertEquals("minecraft:netherite_ingot", BookTier.NETHERITE.upgradeIngredient());
        assertEquals(BookTier.COPPER, BookTier.LEATHER.next().orElseThrow());
        assertEquals(BookTier.IRON, BookTier.COPPER.next().orElseThrow());
        assertEquals(BookTier.GOLD, BookTier.IRON.next().orElseThrow());
        assertEquals(BookTier.DIAMOND, BookTier.GOLD.next().orElseThrow());
        assertEquals(BookTier.NETHERITE, BookTier.DIAMOND.next().orElseThrow());
        assertTrue(BookTier.NETHERITE.next().isEmpty());
    }

    @Test
    void tierModelKeysAreStableAndMatchTheirTextureNames() {
        assertArrayEquals(
                new String[] {"leather", "copper", "iron", "gold", "diamond", "netherite"},
                java.util.Arrays.stream(BookTier.values()).map(BookTier::modelKey).toArray(String[]::new));
    }

    @Test
    void preservesTheRequestedAdvancementNames() {
        assertEquals("Cartographer", BookTier.LEATHER.advancementName());
        assertEquals("Growing Collection", BookTier.COPPER.advancementName());
        assertEquals("Master Cartographer", BookTier.IRON.advancementName());
        assertEquals("Aren't it a bit addicted to exploring?", BookTier.GOLD.advancementName());
        assertEquals("I didn't think anyone will get this advancement", BookTier.DIAMOND.advancementName());
        assertEquals("Wat da hail u say?", BookTier.NETHERITE.advancementName());
    }
}
