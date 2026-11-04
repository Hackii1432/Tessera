package io.papermc.paper.porting;

import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import org.bukkit.support.environment.Normal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@Normal
class Snapshot7SoundMigrationTest {
    private static CompoundTag migrate(CompoundTag input, int from) {
        int target = SharedConstants.getCurrentVersion().dataVersion().version();
        CompoundTag expected = (CompoundTag) DataFixers.getDataFixer().update(References.ITEM_STACK,
            new Dynamic<>(NbtOps.INSTANCE, input.copy()), from, target).getValue();
        CompoundTag actual = MCDataConverter.convertTag(MCTypeRegistry.ITEM_STACK, input.copy(), from, target);
        assertEquals(expected, actual, "New Vanilla fixes must run through the DataConverter bridge");
        assertEquals(input.getCompoundOrEmpty("plugin_data"), actual.getCompoundOrEmpty("plugin_data"));
        return actual.getCompoundOrEmpty("components");
    }

    @ParameterizedTest
    @ValueSource(ints = {5023, 5124})
    void olderImplicitSoundsAreRestoredWithoutLosingOtherComponents(int from) throws Exception {
        CompoundTag input = TagParser.parseCompoundFully("{id:'minecraft:stone',count:3,plugin_data:{marker:42},components:{"
            + "'minecraft:consumable':{consume_seconds:2.5},'minecraft:equippable':{slot:'head'}}}");
        CompoundTag components = migrate(input, from);
        assertEquals("minecraft:entity.generic.eat", components.getCompoundOrEmpty("minecraft:consumable").getStringOr("sound", ""));
        assertEquals("minecraft:item.armor.equip_generic", components.getCompoundOrEmpty("minecraft:equippable").getStringOr("equip_sound", ""));
        assertEquals("minecraft:item.shears.snip", components.getCompoundOrEmpty("minecraft:equippable").getStringOr("shearing_sound", ""));
        assertEquals(2.5f, components.getCompoundOrEmpty("minecraft:consumable").getFloatOr("consume_seconds", 0));
    }

    @Test
    void explicitCustomSoundsSurviveTheRemainderFix() throws Exception {
        CompoundTag input = TagParser.parseCompoundFully("{id:'minecraft:stone',count:1,components:{"
            + "'minecraft:consumable':{sound:'test:eat'},'minecraft:equippable':{slot:'head',equip_sound:'test:equip',shearing_sound:'test:shear'}}}");
        CompoundTag components = migrate(input, 5023);
        assertEquals(input.getCompoundOrEmpty("components"), components);
    }

    @Test
    void snapshot5OptionalSilenceIsNotReplacedByAnOlderDefault() throws Exception {
        // Vanilla installs this correction at schema 5125, so current snapshot data
        // already uses the optional-sound contract and must not gain old defaults.
        CompoundTag input = TagParser.parseCompoundFully("{id:'minecraft:stone',count:1,components:{"
            + "'minecraft:consumable':{},'minecraft:equippable':{slot:'head'}}}");
        CompoundTag components = migrate(input, 5125);
        assertFalse(components.getCompoundOrEmpty("minecraft:consumable").contains("sound"));
        assertFalse(components.getCompoundOrEmpty("minecraft:equippable").contains("equip_sound"));
        assertFalse(components.getCompoundOrEmpty("minecraft:equippable").contains("shearing_sound"));
    }
}
