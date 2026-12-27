package gg.seakergg.cartography.network;

import gg.seakergg.cartography.CartographyMod;
import gg.seakergg.cartography.item.MapBookItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;

/** Server-authoritative request to add the map in the other hand to a held Map Book. */
public record ImportMapPayload(boolean bookInMainHand) implements CustomPacketPayload {
    public static final Type<ImportMapPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "import_map"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ImportMapPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, ImportMapPayload::bookInMainHand,
                    ImportMapPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
                importFromOtherHand(context.player(), payload.bookInMainHand()));
    }

    private static void importFromOtherHand(ServerPlayer player, boolean bookInMainHand) {
        InteractionHand bookHand = bookInMainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        InteractionHand mapHand = bookInMainHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack book = player.getItemInHand(bookHand);
        ItemStack map = player.getItemInHand(mapHand);

        if (!(book.getItem() instanceof MapBookItem) || !(map.getItem() instanceof MapItem)) {
            return;
        }

        try {
            MapBookItem.addFilledMap(book, map, player.level());
            player.displayClientMessage(
                    Component.translatable("message.cartography.map_book.imported"), true);
        } catch (IllegalArgumentException exception) {
            CartographyMod.LOGGER.debug("Map Book import rejected: {}", exception.getMessage());
            player.displayClientMessage(
                    Component.translatable("message.cartography.map_book.import_failed"), true);
        } catch (IllegalStateException exception) {
            CartographyMod.LOGGER.debug("Map Book import rejected: {}", exception.getMessage());
            player.displayClientMessage(
                    Component.translatable("message.cartography.map_book.full"), true);
        }
    }
}
