package gg.seakergg.cartography.network;

import gg.seakergg.cartography.CartographyMod;
import gg.seakergg.cartography.item.MapBookItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Server-authoritative rename and removal operations for a held Map Book. */
public record ManageMapBookPayload(boolean bookInMainHand, String action,
                                   String mapId, String newName)
        implements CustomPacketPayload {
    public static final Type<ManageMapBookPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "manage_map_book"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ManageMapBookPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, ManageMapBookPayload::bookInMainHand,
                    ByteBufCodecs.STRING_UTF8, ManageMapBookPayload::action,
                    ByteBufCodecs.STRING_UTF8, ManageMapBookPayload::mapId,
                    ByteBufCodecs.STRING_UTF8, ManageMapBookPayload::newName,
                    ManageMapBookPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
                apply(context.player(), payload));
    }

    private static void apply(ServerPlayer player, ManageMapBookPayload payload) {
        if (payload.mapId() == null || payload.mapId().isBlank()
                || payload.mapId().length() > 256) return;
        InteractionHand hand = payload.bookInMainHand()
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack book = player.getItemInHand(hand);
        if (!(book.getItem() instanceof MapBookItem)) return;

        try {
            switch (payload.action()) {
                case "rename" -> {
                    String name = payload.newName() == null ? "" : payload.newName().trim();
                    if (name.isEmpty() || name.length() > 48) return;
                    MapBookItem.renameMap(book, payload.mapId(), name);
                    player.sendSystemMessage(Component.translatable(
                            "message.cartography.map_book.renamed", name), true);
                }
                case "remove" -> {
                    MapBookItem.removeMap(book, payload.mapId());
                    player.sendSystemMessage(Component.translatable(
                            "message.cartography.map_book.removed"), true);
                }
                default -> { return; }
            }
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            player.sendSystemMessage(Component.translatable(
                    "message.cartography.map_book.edit_failed"), true);
        }
    }
}
