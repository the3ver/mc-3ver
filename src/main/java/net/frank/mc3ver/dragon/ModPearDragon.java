package net.frank.mc3ver.dragon;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.frank.mc3ver.Mc3verMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.phys.Vec3;

public class ModPearDragon {

    public static final ResourceKey<EntityType<?>> PEAR_DRAGON_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, Mc3verMod.id("pear_dragon"));

    public static final EntityType<PearDragon> PEAR_DRAGON = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            PEAR_DRAGON_KEY,
            EntityType.Builder.<PearDragon>of(PearDragon::new, MobCategory.CREATURE)
                    .noLootTable()
                    .sized(0.8f, 0.8f)
                    .eyeHeight(0.7f)
                    // Auf dem Sattel des Modells, etwas hinter der Mitte; wächst mit der Größe
                    .passengerAttachments(new Vec3(0.0, 0.7, -0.15))
                    .clientTrackingRange(10)
                    .build(PEAR_DRAGON_KEY));

    public static final ResourceKey<Item> SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, Mc3verMod.id("pear_dragon_spawn_egg"));

    public static final Item SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            SPAWN_EGG_KEY,
            new SpawnEggItem(new Item.Properties().setId(SPAWN_EGG_KEY).spawnEgg(PEAR_DRAGON)));

    // Klingen wie Vanilla-Töne (sounds.json), haben aber eigene Untertitel
    public static final SoundEvent AMBIENT_SOUND = sound("ambient");
    public static final SoundEvent HURT_SOUND = sound("hurt");
    public static final SoundEvent DEATH_SOUND = sound("death");
    public static final SoundEvent EAT_SOUND = sound("eat");

    // In CreativeModeTabs privat
    private static final ResourceKey<CreativeModeTab> SPAWN_EGGS_TAB =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("spawn_eggs"));

    private static SoundEvent sound(String name) {
        Identifier id = Mc3verMod.id("entity.pear_dragon." + name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(PEAR_DRAGON, PearDragon.createAttributes());
        CreativeModeTabEvents.modifyOutputEvent(SPAWN_EGGS_TAB).register(output -> output.accept(SPAWN_EGG));
    }
}
