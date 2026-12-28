package gg.seakergg.cartography.client.screen;

import gg.seakergg.cartography.book.MapBookContents;
import gg.seakergg.cartography.network.ShareWaypointPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Selects an exact waypoint and shares it with an online server player. */
public final class WaypointShareScreen extends Screen {
    private final boolean bookInMainHand;
    private final String mapId;
    private final List<MapBookContents.Waypoint> waypoints;
    private int selectedIndex;
    private EditBox recipientInput;
    private Button selectedWaypointButton;

    public WaypointShareScreen(boolean bookInMainHand, String mapId,
                               List<MapBookContents.Waypoint> waypoints) {
        super(Component.translatable("gui.cartography.waypoint.share_title"));
        if (waypoints == null || waypoints.isEmpty()) {
            throw new IllegalArgumentException("At least one waypoint is required");
        }
        this.bookInMainHand = bookInMainHand;
        this.mapId = mapId;
        this.waypoints = List.copyOf(waypoints);
    }

    @Override
    protected void init() {
        int left = (this.width - 252) / 2;
        int top = (this.height - 166) / 2;
        this.recipientInput = new EditBox(this.font, left + 12, top + 50, 228, 20,
                Component.translatable("gui.cartography.waypoint.recipient"));
        this.recipientInput.setMaxLength(16);
        this.recipientInput.setHint(Component.translatable("gui.cartography.waypoint.recipient_hint"));
        this.addRenderableWidget(this.recipientInput);

        this.addRenderableWidget(Button.builder(Component.literal("<"),
                button -> this.selectWaypoint(-1))
                .bounds(left + 12, top + 94, 24, 20).build());
        this.selectedWaypointButton = this.addRenderableWidget(Button.builder(
                this.waypointLabel(), button -> this.selectWaypoint(0))
                .bounds(left + 40, top + 94, 172, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"),
                button -> this.selectWaypoint(1))
                .bounds(left + 216, top + 94, 24, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.cartography.waypoint.share"),
                button -> this.share())
                .bounds(left + 12, top + 132, 110, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.cancel"),
                button -> this.onClose())
                .bounds(left + 130, top + 132, 110, 20).build());
    }

    private void selectWaypoint(int delta) {
        this.selectedIndex = Math.floorMod(this.selectedIndex + delta, this.waypoints.size());
        this.selectedWaypointButton.setMessage(this.waypointLabel());
    }

    private Component waypointLabel() {
        MapBookContents.Waypoint waypoint = this.waypoints.get(this.selectedIndex);
        return Component.literal(waypoint.name() + "  (" + waypoint.x() + ", " + waypoint.z() + ")");
    }

    private void share() {
        String target = this.recipientInput.getValue().trim();
        if (target.isEmpty() || !ClientPlayNetworking.canSend(ShareWaypointPayload.TYPE)) return;
        MapBookContents.Waypoint waypoint = this.waypoints.get(this.selectedIndex);
        ClientPlayNetworking.send(new ShareWaypointPayload(
                this.bookInMainHand, this.mapId, waypoint.name(), target));
        this.onClose();
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - 252) / 2;
        int top = (this.height - 166) / 2;
        graphics.fill(left, top, left + 252, top + 166, 0xE820252B);
        graphics.outline(left, top, 252, 166, 0xFF777D83);
        graphics.centeredText(this.font,
                Component.translatable("gui.cartography.waypoint.share_title"),
                this.width / 2, top + 14, 0xFFFFFFFF);
        graphics.text(this.font,
                Component.translatable("gui.cartography.waypoint.recipient"),
                left + 12, top + 36, 0xFFD6C7A1);
        graphics.text(this.font,
                Component.translatable("gui.cartography.waypoint.choose"),
                left + 12, top + 78, 0xFFD6C7A1);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
