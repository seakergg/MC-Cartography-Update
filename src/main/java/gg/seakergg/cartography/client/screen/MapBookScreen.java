package gg.seakergg.cartography.client.screen;

import gg.seakergg.cartography.book.BookTier;
import gg.seakergg.cartography.book.MapBookContents;
import gg.seakergg.cartography.item.MapBookItem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Read-only first version of the Map Book index screen. */
public final class MapBookScreen extends Screen {
    private static final int PAGE_SIZE = 12;
    private static final int PANEL_WIDTH = 300;
    private final ItemStack bookStack;
    private int page;

    public MapBookScreen(ItemStack bookStack) {
        super(Component.translatable("item.cartography.map_book"));
        if (bookStack == null || bookStack.isEmpty() || !(bookStack.getItem() instanceof MapBookItem)) {
            throw new IllegalArgumentException("A Map Book stack is required");
        }
        this.bookStack = bookStack;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.done"),
                button -> this.onClose()
        ).bounds(this.width / 2 - 100, this.height - 32, 200, 20).build());

        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        int pageCount = Math.max(1, (contents.maps().size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (this.page > 0) {
            this.addRenderableWidget(Button.builder(
                    Component.literal("<"),
                    button -> this.changePage(-1)
            ).bounds(left + 8, this.height - 32, 36, 20).build());
        }
        if (this.page + 1 < pageCount) {
            this.addRenderableWidget(Button.builder(
                    Component.literal(">"),
                    button -> this.changePage(1)
            ).bounds(left + PANEL_WIDTH - 44, this.height - 32, 36, 20).build());
        }
    }

    private void changePage(int delta) {
        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        int pageCount = Math.max(1, (contents.maps().size() + PAGE_SIZE - 1) / PAGE_SIZE);
        this.page = Math.max(0, Math.min(pageCount - 1, this.page + delta));
        this.clearWidgets();
        this.init();
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        BookTier tier = contents.tier();
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(24, (this.height - 260) / 2);
        int right = left + PANEL_WIDTH;

        graphics.fill(left, top, right, this.height - 58, 0xE820252B);
        graphics.outline(left, top, PANEL_WIDTH, this.height - 58 - top, 0xFF777D83);
        graphics.centeredText(this.font, Component.translatable("gui.cartography.map_book.title"),
                this.width / 2, top + 12, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal(tier.modelKey().toUpperCase() + "  •  " + contents.maps().size()
                        + " / " + (tier.isUnlimited() ? "∞" : tier.capacity()) + " maps"),
                this.width / 2, top + 28, 0xFFD6C7A1);

        List<MapBookContents.MapEntry> maps = contents.maps();
        int start = this.page * PAGE_SIZE;
        int end = Math.min(maps.size(), start + PAGE_SIZE);
        if (maps.isEmpty()) {
            graphics.centeredText(this.font, Component.translatable("gui.cartography.map_book.empty"),
                    this.width / 2, top + 76, 0xFFB8C0C8);
        } else {
            for (int index = start; index < end; index++) {
                MapBookContents.MapEntry entry = maps.get(index);
                int row = index - start;
                int y = top + 52 + row * 14;
                String name = entry.displayName().isBlank()
                        ? "Map " + entry.mapId()
                        : entry.displayName();
                graphics.text(this.font, Component.literal(name), left + 14, y, 0xFFFFFFFF);
                String details = "Scale " + entry.scale() + "  •  " + entry.waypoints().size() + " waypoints";
                graphics.text(this.font, Component.literal(details), right - 14 - this.font.width(details),
                        y, 0xFFADB6BF);
            }
        }

        int pageCount = Math.max(1, (maps.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        graphics.centeredText(this.font, Component.literal((this.page + 1) + " / " + pageCount),
                this.width / 2, this.height - 48, 0xFFB8C0C8);
    }

    @Override
    public void onClose() {
        super.onClose();
    }
}
