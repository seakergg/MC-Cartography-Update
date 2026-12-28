package gg.seakergg.cartography.client.screen;

import gg.seakergg.cartography.book.BookTier;
import gg.seakergg.cartography.book.MapBookContents;
import gg.seakergg.cartography.item.MapBookItem;
import gg.seakergg.cartography.client.screen.WaypointShareScreen;
import gg.seakergg.cartography.network.ImportMapPayload;
import gg.seakergg.cartography.network.ManageMapBookPayload;
import gg.seakergg.cartography.network.SortInventoryPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.List;

/** Selectable, paginated Map Book index with a compact map and waypoint detail pane. */
public final class MapBookScreen extends Screen {
    private static final int PAGE_SIZE = 6;
    private static final int PANEL_WIDTH = 300;
    private final ItemStack bookStack;
    private final boolean bookInMainHand;
    private int page;
    private String selectedMapId;
    private EditBox renameInput;

    public MapBookScreen(ItemStack bookStack, boolean bookInMainHand) {
        super(Component.translatable("item.cartography.map_book"));
        if (bookStack == null || bookStack.isEmpty() || !(bookStack.getItem() instanceof MapBookItem)) {
            throw new IllegalArgumentException("A Map Book stack is required");
        }
        this.bookStack = bookStack;
        this.bookInMainHand = bookInMainHand;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(24, (this.height - 260) / 2);
        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        List<MapBookContents.MapEntry> maps = contents.maps();
        int pageCount = Math.max(1, (maps.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        this.page = Math.max(0, Math.min(pageCount - 1, this.page));

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.done"),
                button -> this.onClose()
        ).bounds(this.width / 2 - 100, this.height - 32, 200, 20).build());

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && ClientPlayNetworking.canSend(SortInventoryPayload.TYPE)) {
            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.cartography.inventory.sort_main"),
                    button -> this.sortInventory(false)
            ).bounds(left + 12, top + 34, 86, 18).build());
            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.cartography.inventory.sort_hotbar"),
                    button -> this.sortInventory(true)
            ).bounds(left + 102, top + 34, 86, 18).build());
        }
        ItemStack otherHand = minecraft.player == null ? ItemStack.EMPTY
                : (this.bookInMainHand ? minecraft.player.getOffhandItem() : minecraft.player.getMainHandItem());
        if (minecraft.player != null && minecraft.level != null
                && otherHand.getItem() instanceof MapItem) {
            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.cartography.map_book.import_map"),
                    button -> this.addOffhandMap()
            ).bounds(left + 192, top + 34, 100, 18).build());
        }

        int start = this.page * PAGE_SIZE;
        int end = Math.min(maps.size(), start + PAGE_SIZE);
        for (int index = start; index < end; index++) {
            MapBookContents.MapEntry entry = maps.get(index);
            String mapId = entry.mapId();
            String label = entry.displayName().isBlank()
                    ? "Map " + entry.mapId()
                    : entry.displayName();
            this.addRenderableWidget(Button.builder(
                    Component.literal((mapId.equals(this.selectedMapId) ? "› " : "") + label),
                    button -> this.selectMap(mapId)
            ).bounds(left + 12, top + 48 + (index - start) * 20, 132, 18).build());
        }

        MapBookContents.MapEntry selected = selectedMap(contents);
        if (selected != null && !selected.waypoints().isEmpty()) {
            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.cartography.waypoint.share_open"),
                    button -> Minecraft.getInstance().gui.setScreen(
                            new WaypointShareScreen(this.bookInMainHand, selected.mapId(),
                                    selected.waypoints().get(0).name()))
            ).bounds(left + 156, top + 184, 136, 18).build());
        }
        int detailTop = top + 52 + PAGE_SIZE * 20 + 8;
        int controlsTop = this.height - 58 - 26;
        if (selected != null && controlsTop > detailTop + 28) {
            this.renameInput = new EditBox(this.font, left + 14, controlsTop, 116, 18,
                    Component.translatable("gui.cartography.map_book.rename_hint"));
            this.renameInput.setMaxLength(48);
            this.renameInput.setValue(selected.displayName());
            this.addRenderableWidget(this.renameInput);
            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.cartography.map_book.rename"),
                    button -> this.renameSelectedMap()
            ).bounds(left + 134, controlsTop, 62, 18).build());
            this.addRenderableWidget(Button.builder(
                    Component.translatable("gui.cartography.map_book.remove"),
                    button -> this.removeSelectedMap()
            ).bounds(left + 200, controlsTop, 86, 18).build());
        }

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

    private void sortInventory(boolean hotbarOnly) {
        if (!ClientPlayNetworking.canSend(SortInventoryPayload.TYPE)) return;
        ClientPlayNetworking.send(new SortInventoryPayload(hotbarOnly));
    }

    private void addOffhandMap() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return;
        ItemStack otherHand = this.bookInMainHand
                ? minecraft.player.getOffhandItem()
                : minecraft.player.getMainHandItem();
        if (!(otherHand.getItem() instanceof MapItem)) return;
        if (!ClientPlayNetworking.canSend(ImportMapPayload.TYPE)) return;
        ClientPlayNetworking.send(new ImportMapPayload(this.bookInMainHand));
        this.onClose();
    }

    private void selectMap(String mapId) {
        this.selectedMapId = mapId;
        this.refreshControls();
    }

    private void changePage(int delta) {
        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        int pageCount = Math.max(1, (contents.maps().size() + PAGE_SIZE - 1) / PAGE_SIZE);
        this.page = Math.max(0, Math.min(pageCount - 1, this.page + delta));
        this.refreshControls();
    }

    private void refreshControls() {
        this.clearWidgets();
        this.init();
    }

    private void renameSelectedMap() {
        if (this.selectedMapId == null || this.renameInput == null) return;
        String newName = this.renameInput.getValue().trim();
        if (newName.isEmpty()) return;
        if (!ClientPlayNetworking.canSend(ManageMapBookPayload.TYPE)) return;
        ClientPlayNetworking.send(new ManageMapBookPayload(
                this.bookInMainHand, "rename", this.selectedMapId, newName));
        this.onClose();
    }

    private void removeSelectedMap() {
        if (this.selectedMapId == null) return;
        if (!ClientPlayNetworking.canSend(ManageMapBookPayload.TYPE)) return;
        ClientPlayNetworking.send(new ManageMapBookPayload(
                this.bookInMainHand, "remove", this.selectedMapId, ""));
        this.onClose();
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        MapBookContents contents = MapBookItem.getContents(this.bookStack);
        BookTier tier = contents.tier();
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = Math.max(24, (this.height - 260) / 2);
        int right = left + PANEL_WIDTH;
        int footerTop = this.height - 58;
        int panelHeight = Math.max(120, footerTop - top);

        graphics.fill(left, top, right, footerTop, 0xE820252B);
        graphics.outline(left, top, PANEL_WIDTH, panelHeight, 0xFF777D83);
        graphics.centeredText(this.font, Component.translatable("gui.cartography.map_book.title"),
                this.width / 2, top + 12, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal(tier.modelKey().toUpperCase() + "  •  "
                        + contents.maps().size() + " / "
                        + (tier.isUnlimited() ? "∞" : tier.capacity()) + " maps"),
                this.width / 2, top + 28, 0xFFD6C7A1);

        List<MapBookContents.MapEntry> maps = contents.maps();
        int pageCount = Math.max(1, (maps.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        MapBookContents.MapEntry selectedPreview = selectedMap(contents);
        int previewLeft = left + 156;
        int previewTop = top + 50;
        graphics.fill(previewLeft, previewTop, right - 8, previewTop + 128, 0xFF171B20);
        graphics.outline(previewLeft, previewTop, right - 8 - previewLeft, 128, 0xFF777D83);
        if (selectedPreview != null) {
            MapRenderState mapState = createMapRenderState(selectedPreview);
            if (mapState != null) {
                graphics.pose().pushMatrix();
                graphics.pose().translate(previewLeft + 6, previewTop + 6);
                graphics.pose().scale(0.9F, 0.9F);
                graphics.map(mapState);
                graphics.pose().popMatrix();
            } else {
                graphics.centeredText(this.font,
                        Component.translatable("gui.cartography.map_book.preview_unavailable"),
                        previewLeft + 66, previewTop + 58, 0xFFB8C0C8);
            }
        } else {
            graphics.centeredText(this.font,
                    Component.translatable("gui.cartography.map_book.preview_empty"),
                    previewLeft + 66, previewTop + 58, 0xFFB8C0C8);
        }
        if (maps.isEmpty()) {
            graphics.centeredText(this.font, Component.translatable("gui.cartography.map_book.empty"),
                    this.width / 2, top + 76, 0xFFB8C0C8);
        }

        int detailTop = top + 52 + PAGE_SIZE * 20 + 8;
        MapBookContents.MapEntry selected = selectedMap(contents);
        if (selected != null) {
            String name = selected.displayName().isBlank()
                    ? "Map " + selected.mapId()
                    : selected.displayName();
            graphics.text(this.font, Component.literal(name), left + 14, detailTop, 0xFFFFFFFF);
            graphics.text(this.font, Component.translatable("gui.cartography.map_book.map_details",
                            selected.scale(), selected.waypoints().size()),
                    left + 14, detailTop + 14, 0xFFD6C7A1);

            int controlsTop = footerTop - 26;
            int availableWaypointRows = Math.max(0,
                    Math.min(3, (controlsTop - (detailTop + 24)) / 14));
            for (int index = 0; index < Math.min(availableWaypointRows, selected.waypoints().size()); index++) {
                MapBookContents.Waypoint waypoint = selected.waypoints().get(index);
                String waypointLabel = "• " + waypoint.name() + "  "
                        + waypoint.x() + ", " + waypoint.y() + ", " + waypoint.z();
                graphics.text(this.font, Component.literal(waypointLabel),
                        left + 14, detailTop + 28 + index * 14, 0xFFADB6BF);
            }
        } else if (!maps.isEmpty()) {
            graphics.text(this.font, Component.translatable("gui.cartography.map_book.select_hint"),
                    left + 14, detailTop, 0xFFADB6BF);
        }

        graphics.centeredText(this.font, Component.literal((this.page + 1) + " / " + pageCount),
                this.width / 2, this.height - 48, 0xFFB8C0C8);

        // Draw widgets last so the panel background never covers interactive controls.
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private MapRenderState createMapRenderState(MapBookContents.MapEntry entry) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !entry.mapId().startsWith("minecraft:map/")) return null;
        try {
            int numericId = Integer.parseInt(entry.mapId().substring("minecraft:map/".length()));
            MapId mapId = new MapId(numericId);
            MapItemSavedData data = minecraft.level.getMapData(mapId);
            if (data == null) return null;
            MapRenderState state = new MapRenderState();
            minecraft.getMapRenderer().extractRenderState(mapId, data, state);
            return state;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private MapBookContents.MapEntry selectedMap(MapBookContents contents) {
        if (this.selectedMapId == null) return null;
        return contents.find(this.selectedMapId).orElse(null);
    }

    @Override
    public void onClose() {
        super.onClose();
    }
}
