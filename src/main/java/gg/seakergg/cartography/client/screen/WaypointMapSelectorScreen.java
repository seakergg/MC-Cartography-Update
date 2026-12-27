package gg.seakergg.cartography.client.screen;

import gg.seakergg.cartography.book.MapBookContents;
import gg.seakergg.cartography.item.MapBookItem;
import gg.seakergg.cartography.network.PlaceWaypointPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Small destination picker shown when a Map Pin is used beside a Map Book. */
public final class WaypointMapSelectorScreen extends Screen {
    private static final int PAGE_SIZE = 8;
    private static final int PANEL_WIDTH = 260;
    private final boolean bookInMainHand;
    private final ItemStack bookStack;
    private int page;
    private String selectedMapId;

    public WaypointMapSelectorScreen(boolean bookInMainHand, ItemStack bookStack) {
        super(Component.translatable("gui.cartography.waypoint_selector.title"));
        this.bookInMainHand = bookInMainHand;
        this.bookStack = bookStack;
    }

    @Override
    protected void init() {
        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        List<MapBookContents.MapEntry> maps = contents.maps();
        int pageCount = Math.max(1, (maps.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        this.page = Math.max(0, Math.min(this.page, pageCount - 1));
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(20, (this.height - 230) / 2);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"),
                button -> this.onClose())
                .bounds(left + 8, this.height - 34, 76, 20).build());

        if (this.selectedMapId != null && contents.find(this.selectedMapId).isPresent()
                && ClientPlayNetworking.canSend(PlaceWaypointPayload.TYPE)) {
            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.cartography.waypoint_selector.confirm"),
                    button -> this.placeWaypoint())
                    .bounds(left + PANEL_WIDTH - 116, this.height - 34, 108, 20).build());
        }

        int start = this.page * PAGE_SIZE;
        int end = Math.min(maps.size(), start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            MapBookContents.MapEntry entry = maps.get(i);
            String name = entry.displayName().isBlank()
                    ? "Map " + entry.mapId() : entry.displayName();
            String id = entry.mapId();
            this.addRenderableWidget(Button.builder(
                    Component.literal((id.equals(this.selectedMapId) ? "› " : "") + name),
                    button -> {
                        this.selectedMapId = id;
                        this.clearWidgets();
                        this.init();
                    }).bounds(left + 10, top + 44 + (i - start) * 20, PANEL_WIDTH - 20, 18).build());
        }

        if (this.page > 0) {
            this.addRenderableWidget(Button.builder(Component.literal("<"),
                    button -> changePage(-1))
                    .bounds(left + 92, this.height - 34, 28, 20).build());
        }
        if (this.page + 1 < pageCount) {
            this.addRenderableWidget(Button.builder(Component.literal(">"),
                    button -> changePage(1))
                    .bounds(left + 126, this.height - 34, 28, 20).build());
        }
    }

    private void changePage(int delta) {
        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        int pageCount = Math.max(1, (contents.maps().size() + PAGE_SIZE - 1) / PAGE_SIZE);
        this.page = Math.max(0, Math.min(pageCount - 1, this.page + delta));
        this.clearWidgets();
        this.init();
    }

    private void placeWaypoint() {
        if (this.selectedMapId == null || !ClientPlayNetworking.canSend(PlaceWaypointPayload.TYPE)) return;
        ClientPlayNetworking.send(new PlaceWaypointPayload(this.bookInMainHand, this.selectedMapId));
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                   float partialTick) {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(20, (this.height - 230) / 2);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 214, 0xE820252B);
        graphics.outline(left, top, PANEL_WIDTH, 214, 0xFF777D83);
        graphics.centeredText(this.font, this.title, this.width / 2, top + 14, 0xFFFFFFFF);
        graphics.centeredText(this.font,
                Component.translatable("gui.cartography.waypoint_selector.hint"),
                this.width / 2, top + 29, 0xFFD6C7A1);
        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        int pages = Math.max(1, (contents.maps().size() + PAGE_SIZE - 1) / PAGE_SIZE);
        graphics.centeredText(this.font,
                Component.literal((this.page + 1) + " / " + pages),
                this.width / 2, this.height - 48, 0xFFB8C0C8);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
