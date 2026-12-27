package gg.seakergg.cartography.network;

import gg.seakergg.cartography.CartographyMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Server-authoritative inventory sorting request. The hotbar is intentionally untouched. */
public record SortInventoryPayload(boolean includeHotbar) implements CustomPacketPayload {
    public static final Type<SortInventoryPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(CartographyMod.MOD_ID, "sort_inventory"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SortInventoryPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, SortInventoryPayload::includeHotbar,
                    SortInventoryPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
                sort(context.player(), payload.includeHotbar()));
    }

    private static void sort(ServerPlayer player, boolean includeHotbar) {
        Inventory inventory = player.getInventory();
        int start = includeHotbar ? 0 : 9;
        int end = 36;
        List<ItemStack> stacks = new ArrayList<>();

        for (int slot = start; slot < end; slot++) {
            ItemStack stack = inventory.items.get(slot);
            if (!stack.isEmpty()) stacks.add(stack.copy());
        }

        // Merge only stacks with identical item components before ordering.
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack target = stacks.get(i);
            if (!target.isStackable() || target.getCount() >= target.getMaxStackSize()) continue;
            for (int j = i + 1; j < stacks.size() && target.getCount() < target.getMaxStackSize(); j++) {
                ItemStack source = stacks.get(j);
                if (source.isEmpty() || !ItemStack.isSameItemSameComponents(target, source)) continue;
                int moved = Math.min(target.getMaxStackSize() - target.getCount(), source.getCount());
                target.grow(moved);
                source.shrink(moved);
            }
        }
        stacks.removeIf(ItemStack::isEmpty);
        stacks.sort(Comparator
                .comparing((ItemStack stack) -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
                .thenComparing(stack -> stack.getHoverName().getString()));

        for (int slot = start; slot < end; slot++) {
            inventory.items.set(slot, slot - start < stacks.size()
                    ? stacks.get(slot - start) : ItemStack.EMPTY);
        }
        inventory.setChanged();
        player.sendSystemMessage(Component.translatable(
                includeHotbar ? "message.cartography.inventory.sorted_all"
                        : "message.cartography.inventory.sorted_main"));
    }
}
