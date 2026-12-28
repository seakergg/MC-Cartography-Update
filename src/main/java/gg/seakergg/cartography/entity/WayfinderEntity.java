package gg.seakergg.cartography.entity;

import gg.seakergg.cartography.item.MapBookItems;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.server.level.ServerLevel;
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
    private static final int STRUCTURE_MAP_SEARCH_RADIUS = 128;
    private static final int ORDINARY_MAP_OFFSET = 512;
    private static final int MIN_MAP_SCALE = 1;
    private static final int MAP_SCALE_VARIANTS = 3;
    private int tradeCooldown;

    private static final List<StructureMapTarget> STRUCTURE_MAP_TARGETS = List.of(
            new StructureMapTarget(StructureTags.ON_BURIED_TRIAL_CHAMBERS_MAPS, MapDecorationTypes.TRIAL_CHAMBERS),
            new StructureMapTarget(StructureTags.ON_ANCIENT_CITY_MAPS, MapDecorationTypes.ANCIENT_CITY),
            new StructureMapTarget(StructureTags.ON_MINESHAFT_MAPS, MapDecorationTypes.MINESHAFT),
            new StructureMapTarget(StructureTags.ON_DESERT_PYRAMID_MAPS, MapDecorationTypes.DESERT_PYRAMID),
            new StructureMapTarget(StructureTags.ON_JUNGLE_PYRAMID_MAPS, MapDecorationTypes.JUNGLE_TEMPLE),
            new StructureMapTarget(StructureTags.ON_OCEAN_RUIN_WARM_MAPS, MapDecorationTypes.OCEAN_RUIN_WARM),
            new StructureMapTarget(StructureTags.ON_OCEAN_MONUMENT_MAPS, MapDecorationTypes.OCEAN_MONUMENT),
            new StructureMapTarget(StructureTags.ON_TREASURE_MAPS, MapDecorationTypes.RED_X),
            new StructureMapTarget(StructureTags.ON_WOODLAND_MANSION_MAPS, MapDecorationTypes.WOODLAND_MANSION)
    );

    private record StructureMapTarget(TagKey<Structure> structureTag, Holder<MapDecorationType> decorationType) {}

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
            return InteractionResult.CONSUME;
        }

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        ServerLevel serverLevel = (ServerLevel) this.level();
        ItemStack map = this.createTradeMap(serverLevel);
        if (!player.getInventory().add(map)) {
            player.spawnAtLocation((ServerLevel) this.level(), map);
        }

        this.tradeCooldown = TRADE_COOLDOWN_TICKS;
        this.level().broadcastEntityEvent(this, (byte) 18);
        return InteractionResult.SUCCESS;
    }

    private ItemStack createTradeMap(ServerLevel serverLevel) {
        // Exactly half of successful trades roll for a structure map.
        // Randomize the search start so structure types are not preferred in fixed list order.
        if (this.random.nextBoolean()) {
            int startIndex = this.random.nextInt(STRUCTURE_MAP_TARGETS.size());
            for (int offset = 0; offset < STRUCTURE_MAP_TARGETS.size(); offset++) {
                StructureMapTarget target = STRUCTURE_MAP_TARGETS.get(
                        (startIndex + offset) % STRUCTURE_MAP_TARGETS.size());
                BlockPos structurePos = serverLevel.findNearestMapStructure(
                        target.structureTag(), this.blockPosition(), STRUCTURE_MAP_SEARCH_RADIUS, true);
                if (structurePos == null) {
                    continue;
                }

                ItemStack structureMap = MapItem.create(serverLevel,
                        structurePos.getX(), structurePos.getZ(), (byte) (MIN_MAP_SCALE + this.random.nextInt(MAP_SCALE_VARIANTS)), true, true);
                MapItemSavedData.addTargetDecoration(
                        structureMap, structurePos, "wayfinder_structure", target.decorationType());
                return structureMap;
            }
        }

        // Ordinary rolls, or worlds with no supported structure in range, retain the randomized-area map.
        int mapX = this.blockPosition().getX() + this.random.nextInt(ORDINARY_MAP_OFFSET * 2 + 1) - ORDINARY_MAP_OFFSET;
        int mapZ = this.blockPosition().getZ() + this.random.nextInt(ORDINARY_MAP_OFFSET * 2 + 1) - ORDINARY_MAP_OFFSET;
        byte mapScale = (byte) (MIN_MAP_SCALE + this.random.nextInt(MAP_SCALE_VARIANTS));
        return MapItem.create(serverLevel, mapX, mapZ, mapScale, false, false);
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
