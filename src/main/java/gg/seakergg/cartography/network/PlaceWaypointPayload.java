package gg.seakergg.cartography.network;

import gg.seakergg.cartography.CartographyMod;
import gg.seakergg.cartography.book.MapBookContents;
import gg.seakergg.cartography.item.MapBookItem;
import gg.seakergg.cartography.item.MapPinItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

/** Server-authoritative waypoint placement for a user-selected Map Book entry. */
public record PlaceWaypointPayload(boolean bookInMainHand, String mapId)
        implements CustomPacketPayload {
    public static final Type<PlaceWaypointPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "place_waypoint"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlaceWaypointPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, PlaceWaypointPayload::bookInMainHand,
                    ByteBufCodecs.STRING_UTF8, PlaceWaypointPayload::mapId,
                    PlaceWaypointPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
                place(context.player(), payload));
    }

    private static void place(ServerPlayer player, PlaceWaypointPayload payload) {
        InteractionHand bookHand = payload.bookInMainHand()
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        InteractionHand pinHand = payload.bookInMainHand()
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack book = player.getItemInHand(bookHand);
        ItemStack pin = player.getItemInHand(pinHand);
        if (!(book.getItem() instanceof MapBookItem)
                || !(pin.getItem() instanceof MapPinItem)) return;

        MapBookContents contents;
        try {
            contents = MapBookItem.getContents(book);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return;
        }
        if (contents.find(payload.mapId()).isEmpty()) return;

        BlockPos position = player.blockPosition();
        String name = pin.has(DataComponents.CUSTOM_NAME)
                ? pin.getHoverName().getString()
                : "Waypoint " + position.getX() + ", " + position.getZ();
        int color = DyedItemColor.getOrDefault(pin, 0xD94B45);
        MapBookContents.Waypoint waypoint = new MapBookContents.Waypoint(
                name, player.level().dimension().identifier().toString(),
                position.getX(), position.getY(), position.getZ(), color);
        try {
            MapBookItem.addWaypoint(book, payload.mapId(), waypoint);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
            player.sendSystemMessage(Component.translatable(
                    "message.cartography.map_pin.placed", name));
        } catch (IllegalArgumentException exception) {
            player.sendSystemMessage(Component.translatable(
                    "message.cartography.map_pin.duplicate", name));
        }
    }
}
