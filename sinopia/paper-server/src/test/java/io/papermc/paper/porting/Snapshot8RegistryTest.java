package io.papermc.paper.porting;

import io.papermc.paper.registry.data.PaperSulfurCubeArchetypeRegistryEntry;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SulfurCubeArchetype;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.support.RegistryHelper;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@AllFeatures
class Snapshot8RegistryTest {
    @Test
    void coldArchetypeKeepsItsNonFloatingVanillaPropertiesAfterApiModification() {
        SulfurCubeArchetype cold = RegistryHelper.registryAccess().lookupOrThrow(Registries.SULFUR_CUBE_ARCHETYPE)
            .getOrThrow(ResourceKey.create(Registries.SULFUR_CUBE_ARCHETYPE, Identifier.withDefaultNamespace("cold"))).value();
        assertFalse(cold.buoyant());
        assertFalse(cold.locationBasedEffects().isEmpty());
        var copy = new PaperSulfurCubeArchetypeRegistryEntry.PaperBuilder(Conversions.global(), cold).build();
        assertFalse(copy.buoyant());
        assertEquals(cold.knockbackModifiers(), copy.knockbackModifiers());
        assertEquals(cold.locationBasedEffects(), copy.locationBasedEffects());
    }

    @Test
    void everyUndeadTypeIsNowImmuneToFreezing() {
        var undead = BuiltInRegistries.ENTITY_TYPE.getOrThrow(EntityTypeTags.UNDEAD);
        assertTrue(undead.size() > 0);
        undead.forEach(type -> assertTrue(type.is(EntityTypeTags.IMMUNE_TO_FREEZING), type.toString()));
        assertTrue(EntityTypes.SKELETON.builtInRegistryHolder().is(EntityTypeTags.IMMUNE_TO_FREEZING));
        assertFalse(EntityTypes.COW.builtInRegistryHolder().is(EntityTypeTags.IMMUNE_TO_FREEZING));
    }

    @Test
    void newFrostbiteSoundAndAmbientIceTagsAreExposed() {
        assertEquals("minecraft:entity.frostbite.throw", Sound.ENTITY_FROSTBITE_THROW.key().asString());
        assertNotNull(Tag.TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS);
        assertNotNull(Tag.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS);
    }
}
