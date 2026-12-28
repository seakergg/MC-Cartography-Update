package gg.seakergg.cartography.client.screen;

import gg.seakergg.cartography.network.ShareWaypointPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Small form for sharing a selected waypoint with an online server player. */
public final class WaypointShareScreen extends Screen {
    private final boolean bookInMainHand;
    private final String mapId;
    private final String initialWaypointName;

    public WaypointShareScreen(boolean bookInMainHand, String mapId, String waypointName) {
        super(Component.translatable("gui.cartography.waypoint.share_title"));
        this.bookInMainHand = bookInMainHand;
        this.mapId = mapId;
        this.initialWaypointName = waypointName;
    }

    @Override
    protected void init() {
        int left = (this.width - 240) / 2;
        int top = (this.height - 150) / 2;
        EditBox recipient = new EditBox(this.font, left + 12, top + 48, 216, 20,
                Component.translatable("gui.cartography.waypoint.recipient"));
        recipient.setMaxLength(16);
        recipient.setHint(Component.translatable("gui.cartography.waypoint.recipient_hint"));
        this.addRenderableWidget(recipient);

        EditBox waypoint = new EditBox(this.font, left + 12, top + 92, 216, 20,
                Component.translatable("gui.cartography.waypoint.name"));
        waypoint.setMaxLength(48);
        waypoint.setValue(this.initialWaypointName);
        this.addRenderableWidget(waypoint);

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.cartography.waypoint.share"),
                button -> {
                    String target = recipient.getValue().trim();
                    String name = waypoint.getValue().trim();
                    if (target.isEmpty() || name.isEmpty()
                            || !ClientPlayNetworking.canSend(ShareWaypointPayload.TYPE)) return;
                    ClientPlayNetworking.send(new ShareWaypointPayload(
                            this.bookInMainHand, this.mapId, name, target));
                    this.onClose();
                }).bounds(left + 12, top + 120, 104, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.cancel"),
                button -> this.onClose()
        ).bounds(left + 124, top + 120, 104, 20).build());
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int left = (this.width - 240) / 2;
        int top = (this.height - 150) / 2;
        graphics.fill(left, top, left + 240, top + 150, 0xE820252B);
        graphics.outline(left, top, 240, 150, 0xFF777D83);
        graphics.centeredText(this.font,
                Component.translatable("gui.cartography.waypoint.share_title"),
                this.width / 2, top + 12, 0xFFFFFFFF);
        graphics.text(this.font,
                Component.translatable("gui.cartography.waypoint.recipient"),
                left + 12, top + 34, 0xFFD6C7A1);
        graphics.text(this.font,
                Component.translatable("gui.cartography.waypoint.name"),
                left + 12, top + 78, 0xFFD6C7A1);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
}
