package com.pla.annoyingvillagers.init;

import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.entity.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber
public class AnnoyingVillagersModEntities {

    public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, AnnoyingVillagers.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<BlueDemonEntity>> BLUE_DEMON = register("blue_demon", Builder.<BlueDemonEntity>of(BlueDemonEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).clientTrackingRange(126).updateInterval(3).fireImmune().sized(0.6F, 1.8F));

    public static final DeferredHolder<EntityType<?>, EntityType<VillagerScoutCaptainEntity>> VILLAGER_SCOUT_CAPTAIN = register("villager_scout_captain", Builder.<VillagerScoutCaptainEntity>of(VillagerScoutCaptainEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<VillagerScoutEntity>> VILLAGER_SCOUT = register("villager_scout", Builder.<VillagerScoutEntity>of(VillagerScoutEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<BlueVillagerKnightEntity>> BLUE_VILLAGER_KNIGHT = register("blue_villager_knight", Builder.<BlueVillagerKnightEntity>of(BlueVillagerKnightEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<GreenVillagerKnightEntity>> GREEN_VILLAGER_KNIGHT = register("green_villager_knight", Builder.<GreenVillagerKnightEntity>of(GreenVillagerKnightEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<RedVillagerKnightEntity>> RED_VILLAGER_KNIGHT = register("red_villager_knight", Builder.<RedVillagerKnightEntity>of(RedVillagerKnightEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<PurpleVillagerKnightEntity>> PURPLE_VILLAGER_KNIGHT = register("purple_villager_knight", Builder.<PurpleVillagerKnightEntity>of(PurpleVillagerKnightEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).sized(0.6F, 1.8F));

    public static final DeferredHolder<EntityType<?>, EntityType<AlexEntity>> ALEX = register("alex", Builder.<AlexEntity>of(AlexEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(256).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<JevEntity>> JEV = register("jev", Builder.<JevEntity>of(JevEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(256).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<BbqEntity>> BBQ = register("bbq", Builder.<BbqEntity>of(BbqEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).sized(0.4F, 0.7F));
    public static final DeferredHolder<EntityType<?>, EntityType<ChrisEntity>> CHRIS = register("chris", Builder.<ChrisEntity>of(ChrisEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(128).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<SteveEntity>> STEVE = register("steve", Builder.<SteveEntity>of(SteveEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(256).updateInterval(3).sized(0.6F, 1.8F));
    public static final DeferredHolder<EntityType<?>, EntityType<AngrySteveEntity>> ANGRY_STEVE = register("angry_steve", Builder.<AngrySteveEntity>of(AngrySteveEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).clientTrackingRange(256).updateInterval(3).sized(0.6F, 1.8F));

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownPoisonEggEntity>> THROWN_POISON_EGG = register("thrown_poison_egg", Builder.<ThrownPoisonEggEntity>of(ThrownPoisonEggEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).clientTrackingRange(64).updateInterval(1).sized(0.5F, 0.5F));
    public static final DeferredHolder<EntityType<?>, EntityType<HookGunHookEntity>> HOOK_GUN_HOOK = register("hook_gun_hook", Builder.<HookGunHookEntity>of(HookGunHookEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).clientTrackingRange(96).updateInterval(1).sized(0.25F, 0.25F));

    public static final DeferredHolder<EntityType<?>, EntityType<IronGolemWarrior>> IRON_GOLEM_WARRIOR = register("iron_golem_warrior", EntityType.Builder.<IronGolemWarrior>of(IronGolemWarrior::new, MobCategory.CREATURE).sized(1.4F, 2.7F).clientTrackingRange(16));
    public static final DeferredHolder<EntityType<?>, EntityType<GolemArms>> GOLEM_ARMS = register("golem_arms", EntityType.Builder.<GolemArms>of(GolemArms::new, MobCategory.MISC).sized(1.0F, 2.3F).clientTrackingRange(16).updateInterval(1).noSave());

    public static final DeferredHolder<EntityType<?>, EntityType<BlueDemonThunderBeamEntity>> BLUE_DEMON_THUNDER_BEAM = register("blue_demon_thunder_beam", Builder.<BlueDemonThunderBeamEntity>of(BlueDemonThunderBeamEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));
    public static final DeferredHolder<EntityType<?>, EntityType<TridentLightningBolt>> TRIDENT_LIGHTNING_BOLT = register("trident_lightning_bolt", Builder.<TridentLightningBolt>of(TridentLightningBolt::new, MobCategory.MISC).noSave().sized(0.0F, 0.0F).clientTrackingRange(16).updateInterval(Integer.MAX_VALUE));
    public static final DeferredHolder<EntityType<?>, EntityType<BlueDemonThrownTridentEntity>> BLUE_DEMON_THROWN_TRIDENT = register("blue_demon_thrown_trident", Builder.<BlueDemonThrownTridentEntity>of(BlueDemonThrownTridentEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));
    public static final DeferredHolder<EntityType<?>, EntityType<DiamondBoltProjectileEntity>> DIAMOND_BOLT_PROJECTILE = register("diamond_bolt_projectile", Builder.<DiamondBoltProjectileEntity>of(DiamondBoltProjectileEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20));
    public static final DeferredHolder<EntityType<?>, EntityType<ElectricAreaEntity>> ELECTRIC_AREA = REGISTRY.register("electric_area", () -> EntityType.Builder.<ElectricAreaEntity>of(ElectricAreaEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).clientTrackingRange(8).updateInterval(10).build("blue_demon_area_damage_zone"));
    public static final DeferredHolder<EntityType<?>, EntityType<BlackFireEntity>> BLACK_FIRE = REGISTRY.register("black_fire", () -> EntityType.Builder.<BlackFireEntity>of(BlackFireEntity::new, MobCategory.MISC).sized(0.2F, 0.2F).clientTrackingRange(64).updateInterval(1).build("black_fire"));
    public static final DeferredHolder<EntityType<?>, EntityType<FlyingShockwaveProjectile>> FLYING_SHOCKWAVE = register("flying_shockwave", Builder.of(FlyingShockwaveProjectile::new, MobCategory.MISC).sized(1.5f, 3f).clientTrackingRange(12));
    public static final DeferredHolder<EntityType<?>, EntityType<ElectricPhaseEntity>> ELECTRIC_PHASE = REGISTRY.register("electric_phase", () -> EntityType.Builder.<ElectricPhaseEntity>of(ElectricPhaseEntity::new, MobCategory.MISC).sized(0.8F, 0.8F).clientTrackingRange(64).updateInterval(1).fireImmune().build("electric_phase"));

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String s, Builder<T> builder) {
        return AnnoyingVillagersModEntities.REGISTRY.register(s, () -> {
            return builder.build(s);
        });
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {

        event.register(
                AnnoyingVillagersModEntities.BLUE_DEMON.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlueDemonEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.STEVE.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                SteveEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.ALEX.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                AlexEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.CHRIS.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ChrisEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.VILLAGER_SCOUT.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                VillagerScoutEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.VILLAGER_SCOUT_CAPTAIN.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                VillagerScoutCaptainEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.RED_VILLAGER_KNIGHT.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RedVillagerKnightEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.BLUE_VILLAGER_KNIGHT.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BlueVillagerKnightEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.PURPLE_VILLAGER_KNIGHT.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PurpleVillagerKnightEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
        event.register(
                AnnoyingVillagersModEntities.GREEN_VILLAGER_KNIGHT.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                GreenVillagerKnightEntity::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent entityAttributeCreationEvent) {

        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.BLUE_DEMON.get(), BlueDemonEntity.createAttributes().build());

        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.VILLAGER_SCOUT_CAPTAIN.get(), VillagerScoutCaptainEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.VILLAGER_SCOUT.get(), VillagerScoutEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.BLUE_VILLAGER_KNIGHT.get(), BlueVillagerKnightEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.GREEN_VILLAGER_KNIGHT.get(), GreenVillagerKnightEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.RED_VILLAGER_KNIGHT.get(), RedVillagerKnightEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.PURPLE_VILLAGER_KNIGHT.get(), PurpleVillagerKnightEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.ALEX.get(), AlexEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.JEV.get(), JevEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.BBQ.get(), BbqEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.CHRIS.get(), ChrisEntity.createAttributes().build());

        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.STEVE.get(), SteveEntity.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.ANGRY_STEVE.get(), AngrySteveEntity.createAttributes().build());

        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.IRON_GOLEM_WARRIOR.get(), IronGolemWarrior.createAttributes().build());
        entityAttributeCreationEvent.put(AnnoyingVillagersModEntities.GOLEM_ARMS.get(), GolemArms.createAttributes().build());

    }
}
