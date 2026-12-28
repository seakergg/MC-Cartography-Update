package gg.seakergg.cartography.entity;

import gg.seakergg.cartography.item.MapBookItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A quiet, map-loving woodland animal native to the SeakR Verdant Grove. */
public final class WayfinderEntity extends Animal {
    private static final String TRADE_COOLDOWN_KEY = "TrailTradeCooldown";
    private static final int TRADE_COOLDOWN_TICKS = 20 * 60 * 5;
    private int tradeCooldown;

    public WayfinderEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.35));
        this.goalSelector.addGoal(2, new TemptGoal(this, 1.1,
                Ingredient.of(Items.PAPER, Items.FILLED_MAP, MapBookItems.MAP_BOOK), false));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.tradeCooldown > 0) {
            this.tradeCooldown--;
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Items.PAPER) || this.isBaby()) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (this.tradeCooldown > 0) {
            player.displayClientMessage(Component.translatable(
                    "message.cartography.wayfinder.trade_cooldown"
            ), true);
            return InteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        // Each trade creates a filled map centred on a different nearby region.
        int mapX = this.blockPosition().getX() + this.random.nextInt(1025) - 512;
        int mapZ = this.blockPosition().getZ() + this.random.nextInt(1025) - 512;
        ItemStack map = MapItem.create((ServerLevel) this.level(), mapX, mapZ,
                (byte) 2, false, false);
        if (!player.getInventory().add(map)) {
            player.spawnAtLocation((ServerLevel) this.level(), map);
        }

        this.tradeCooldown = TRADE_COOLDOWN_TICKS;
        this.level().broadcastEntityEvent(this, (byte) 18);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.SWEET_BERRIES);
    }

    @Override
    public WayfinderEntity getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return CartographyEntities.WAYFINDER.create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(TRADE_COOLDOWN_KEY, this.tradeCooldown);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.tradeCooldown = Math.max(0, input.getIntOr(TRADE_COOLDOWN_KEY, 0));
    }
}
