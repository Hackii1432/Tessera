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
class Sinopia264MigrationTest {
    @ParameterizedTest
    @ValueSource(strings = {"biomes", "terrain", "full"})
    void releaseChunksRetainNoiseBiomesAndScheduleOnlyRequiredRetrogen(String status) throws Exception {
        CompoundTag input = TagParser.parseCompoundFully("{Status:'minecraft:" + status
            + "',xPos:-1,zPos:2,sections:[{Y:-1b,block_states:{palette:[{id:'minecraft:stone'}]},"
            + "biomes:{palette:['minecraft:desert']}}],plugin_data:{marker:42}}");
        int current = SharedConstants.getCurrentVersion().dataVersion().version();
        CompoundTag vanilla = (CompoundTag) DataFixers.getDataFixer().update(References.CHUNK,
            new Dynamic<>(NbtOps.INSTANCE, input.copy()), 5023, current).getValue();
        CompoundTag actual = MCDataConverter.convertTag(MCTypeRegistry.CHUNK, input.copy(), 5023, current);
        assertEquals(vanilla, actual);
        assertFalse(actual.contains("Status"));
        assertEquals("minecraft:noise_biomes", actual.getStringOr("status", ""));
        CompoundTag section = actual.getListOrEmpty("sections").getCompoundOrEmpty(0);
        assertEquals(input.getListOrEmpty("sections").getCompoundOrEmpty(0).getCompoundOrEmpty("biomes"),
            section.getCompoundOrEmpty("noise_biomes"));
        assertFalse(section.contains("biomes"), "Do not misread a 64-entry noise palette as 4096 block biomes");
        assertTrue(section.contains("block_states"));
        assertEquals(input.getCompoundOrEmpty("plugin_data"), actual.getCompoundOrEmpty("plugin_data"));
        if (status.equals("biomes")) {
            assertFalse(actual.contains("retrogen"));
        } else {
            CompoundTag retrogen = actual.getCompoundOrEmpty("retrogen");
            assertEquals("minecraft:" + status, retrogen.getStringOr("target_status", ""));
            assertEquals(TagParser.parseCompoundFully("{stages:['minecraft:biomes']}").get("stages"), retrogen.get("statuses_to_rerun"));
        }
    }

    @Test
    void scheduledFlowingFluidTicksUseTheNewFluidRegistryNames() throws Exception {
        CompoundTag input = TagParser.parseCompoundFully("{Status:'minecraft:full',sections:[],"
            + "fluid_ticks:[{i:'minecraft:flowing_water',x:1,y:2,z:3,t:4,p:0},{i:'minecraft:flowing_lava',x:5,y:6,z:7,t:8,p:1}]}");
        CompoundTag actual = MCDataConverter.convertTag(MCTypeRegistry.CHUNK, input, 5023,
            SharedConstants.getCurrentVersion().dataVersion().version());
        var ticks = actual.getListOrEmpty("fluid_ticks");
        assertEquals("minecraft:water", ticks.getCompoundOrEmpty(0).getStringOr("i", ""));
        assertEquals("minecraft:lava", ticks.getCompoundOrEmpty(1).getStringOr("i", ""));
        assertEquals(4, ticks.getCompoundOrEmpty(0).getIntOr("t", -1));
        assertEquals(8, ticks.getCompoundOrEmpty(1).getIntOr("t", -1));
    }
}
