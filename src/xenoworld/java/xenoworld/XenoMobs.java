package xenoworld;

import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/**
 * Alien twins of vanilla mobs: own entity types (xenoworld:zombie, xenoworld:cow, ...) built from the vanilla classes,
 * so they keep vanilla AI, drops and behaviour but get alien models (client) and alien sounds (remapped in EntityMixin).
 * Vanilla mobs stay vanilla everywhere; inside Xenoworld biomes any vanilla twin is swapped for its alien one.
 */
public final class XenoMobs {
    private XenoMobs() {}

    /** vanilla type -> alien type */
    public static final Map<EntityType<?>, EntityType<?>> ALIEN = new IdentityHashMap<>();

    static <T extends Mob> EntityType<T> alien(EntityType<T> v, EntityType.EntityFactory<T> f) {
        var d = v.getDimensions();
        var b = EntityType.Builder.of(f, v.getCategory()).sized(d.width(), d.height()).eyeHeight(d.eyeHeight()).clientTrackingRange(v.clientTrackingRange());
        if (v.fireImmune()) b.fireImmune();
        String n = BuiltInRegistries.ENTITY_TYPE.getKey(v).getPath();
        EntityType<T> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, Xeno.id(n), b.build(n));
        ALIEN.put(v, t);
        return t;
    }

    public static final EntityType<Zombie> ZOMBIE = alien(EntityType.ZOMBIE, Zombie::new);
    public static final EntityType<Husk> HUSK = alien(EntityType.HUSK, Husk::new);
    public static final EntityType<Drowned> DROWNED = alien(EntityType.DROWNED, Drowned::new);
    public static final EntityType<Skeleton> SKELETON = alien(EntityType.SKELETON, Skeleton::new);
    public static final EntityType<Stray> STRAY = alien(EntityType.STRAY, Stray::new);
    public static final EntityType<WitherSkeleton> WITHER_SKELETON = alien(EntityType.WITHER_SKELETON, WitherSkeleton::new);
    public static final EntityType<Creeper> CREEPER = alien(EntityType.CREEPER, Creeper::new);
    public static final EntityType<Spider> SPIDER = alien(EntityType.SPIDER, Spider::new);
    public static final EntityType<CaveSpider> CAVE_SPIDER = alien(EntityType.CAVE_SPIDER, CaveSpider::new);
    public static final EntityType<EnderMan> ENDERMAN = alien(EntityType.ENDERMAN, EnderMan::new);
    public static final EntityType<Bat> BAT = alien(EntityType.BAT, Bat::new);
    public static final EntityType<Cow> COW = alien(EntityType.COW, Cow::new);
    public static final EntityType<MushroomCow> MOOSHROOM = alien(EntityType.MOOSHROOM, MushroomCow::new);
    public static final EntityType<Pig> PIG = alien(EntityType.PIG, Pig::new);
    public static final EntityType<Sheep> SHEEP = alien(EntityType.SHEEP, Sheep::new);
    public static final EntityType<Chicken> CHICKEN = alien(EntityType.CHICKEN, Chicken::new);
    public static final EntityType<Wolf> WOLF = alien(EntityType.WOLF, Wolf::new);
    public static final EntityType<Squid> SQUID = alien(EntityType.SQUID, Squid::new);
    public static final EntityType<GlowSquid> GLOW_SQUID = alien(EntityType.GLOW_SQUID, GlowSquid::new);

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void init() {
        ALIEN.forEach((v, a) -> {
            EntityType<Mob> t = (EntityType<Mob>) a;
            FabricDefaultAttributeRegistry.register(t, DefaultAttributes.getSupplier((EntityType) v));
            SpawnPlacements.register(t, SpawnPlacements.getPlacementType(v), SpawnPlacements.getHeightmapType(v),
                    (et, l, why, p, r) -> SpawnPlacements.checkSpawnRules((EntityType) v, l, why, p, r));
            SpawnEggItem egg = SpawnEggItem.byId(v);
            Xeno.item(BuiltInRegistries.ENTITY_TYPE.getKey(a).getPath() + "_spawn_egg",
                    new SpawnEggItem(t, 0x4A3A5A, egg != null ? egg.getColor(1) : 0xD9C8FF, new Item.Properties()));
        });
        // swap vanilla twins that appear in Xenoworld biomes (natural spawns, babies, eggs, conversions) on the next tick
        ArrayDeque<Entity> todo = new ArrayDeque<>();
        ServerEntityEvents.ENTITY_LOAD.register((e, l) -> { if (ALIEN.containsKey(e.getType()) && XenoHostile.xeno(l, e.blockPosition())) todo.add(e); });
        ServerTickEvents.END_SERVER_TICK.register(s -> {
            for (Entity e; (e = todo.poll()) != null; ) {
                if (e.isRemoved() || !(e.level() instanceof ServerLevel l)) continue;
                Entity n = ALIEN.get(e.getType()).create(l);
                if (n == null) continue;
                CompoundTag tag = e.saveWithoutId(new CompoundTag()); // keeps owner, colour, age, health, equipment, name
                n.load(tag);
                n.setUUID(Mth.createInsecureUUID(l.random));
                e.discard();
                l.addFreshEntity(n);
            }
        });
    }

    static final Map<SoundEvent, SoundEvent> SOUNDS = new ConcurrentHashMap<>();

    /** minecraft:entity.* sounds made by alien mobs -> xenoworld:entity.* (alien versions, generated by tools/xeno_sounds.py). */
    public static SoundEvent sound(Entity e, SoundEvent s) {
        if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(Xeno.ID)) return s;
        var k = s.getLocation();
        if (!k.getNamespace().equals("minecraft") || !k.getPath().startsWith("entity.")) return s;
        return SOUNDS.computeIfAbsent(s, x -> SoundEvent.createVariableRangeEvent(Xeno.id(k.getPath())));
    }
}
