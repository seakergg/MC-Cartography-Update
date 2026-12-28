package gg.seakergg.cartography.network;

import gg.seakergg.cartography.CartographyMod;
import gg.seakergg.cartography.book.MapBookContents;
import gg.seakergg.cartography.item.MapBookItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** Shares one waypoint into an online player's matching Map Book, entirely on the server. */
public record ShareWaypointPayload(boolean bookInMainHand, String mapId,
                                   String waypointName, String recipientName)
        implements CustomPacketPayload {
    public static final Type<ShareWaypointPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "share_waypoint"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShareWaypointPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, ShareWaypointPayload::bookInMainHand,
                    ByteBufCodecs.STRING_UTF8, ShareWaypointPayload::mapId,
                    ByteBufCodecs.STRING_UTF8, ShareWaypointPayload::waypointName,
                    ByteBufCodecs.STRING_UTF8, ShareWaypointPayload::recipientName,
                    ShareWaypointPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
                share(context.player(), context.server(), payload));
    }

    private static void share(ServerPlayer sender, MinecraftServer server, ShareWaypointPayload payload) {
        if (payload.mapId() == null || payload.mapId().isBlank() || payload.mapId().length() > 256
                || payload.waypointName() == null || payload.waypointName().isBlank()
                || payload.waypointName().length() > 48
                || payload.recipientName() == null || payload.recipientName().isBlank()
                || payload.recipientName().length() > 16) {
            sender.sendSystemMessage(Component.translatable("message.cartography.waypoint.share_invalid"));
            return;
        }

        InteractionHand senderHand = payload.bookInMainHand()
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack senderBook = sender.getItemInHand(senderHand);
        if (!(senderBook.getItem() instanceof MapBookItem)) {
            sender.sendSystemMessage(Component.translatable("message.cartography.waypoint.share_book_required"));
            return;
        }

        final MapBookContents.Waypoint waypoint;
        try {
            Optional<MapBookContents.MapEntry> map = MapBookItem.getContents(senderBook).find(payload.mapId());
            if (map.isEmpty()) {
                sender.sendSystemMessage(Component.translatable("message.cartography.waypoint.share_map_missing"));
                return;
            }
            waypoint = map.get().waypoints().stream()
                    .filter(point -> point.name().equalsIgnoreCase(payload.waypointName()))
                    .findFirst().orElse(null);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            sender.sendSystemMessage(Component.translatable("message.cartography.waypoint.share_failed"));
            return;
        }
        if (waypoint == null) {
            sender.sendSystemMessage(Component.translatable("message.cartography.waypoint.share_missing"));
            return;
        }

        ServerPlayer recipient = server.getPlayerList().getPlayers().stream()
                .filter(player -> player.getGameProfile().name()
                        .equalsIgnoreCase(payload.recipientName()))
                .findFirst().orElse(null);
        if (recipient == null || recipient == sender) {
            sender.sendSystemMessage(Component.translatable("message.cartography.waypoint.share_player_unavailable"));
            return;
        }

        ItemStack recipientBook = findMatchingBook(recipient, payload.mapId());
        if (recipientBook == null) {
            sender.sendSystemMessage(Component.translatable(
                    "message.cartography.waypoint.share_recipient_needs_map",
                    recipient.getGameProfile().getName()));
            return;
        }

        try {
            MapBookItem.addWaypoint(recipientBook, payload.mapId(), waypoint);
            recipient.getInventory().setChanged();
            recipient.containerMenu.broadcastChanges();
            sender.sendSystemMessage(Component.translatable(
                    "message.cartography.waypoint.shared", waypoint.name(),
                    recipient.getGameProfile().getName()));
            recipient.sendSystemMessage(Component.translatable(
                    "message.cartography.waypoint.received", waypoint.name(),
                    sender.getGameProfile().getName()));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            sender.sendSystemMessage(Component.translatable(
                    "message.cartography.waypoint.share_duplicate",
                    recipient.getGameProfile().getName()));
        }
    }

    private static ItemStack findMatchingBook(ServerPlayer player, String mapId) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack candidate = player.getItemInHand(hand);
            if (!(candidate.getItem() instanceof MapBookItem)) continue;
            try {
                if (MapBookItem.getContents(candidate).find(mapId).isPresent()) return candidate;
            } catch (IllegalArgumentException | IllegalStateException ignored) {
                // A malformed book is not a valid share destination.
            }
        }
        return null;
    }
}
