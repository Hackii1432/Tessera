package net.minecraft.world.entity;

import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.bukkit.support.environment.AllFeatures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@AllFeatures
class Snapshot7MovementTest {
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void onlyTheMovementCenterInsideAResettingBlockClearsFallDistance(boolean centerInside) {
        Entity entity = mock(Entity.class);
        entity.fallDistance = 12;
        doCallRealMethod().when(entity).resetFallDistance();
        doCallRealMethod().when(entity).onInsideBlock(any(), any());
        entity.onInsideBlock(Blocks.COBWEB.defaultBlockState(), () -> centerInside);
        assertEquals(centerInside ? 0 : 12, entity.fallDistance);
        BooleanSupplier unused = mock(BooleanSupplier.class);
        entity.onInsideBlock(Blocks.STONE.defaultBlockState(), unused);
        verifyNoInteractions(unused);
    }

    @Test
    void clientMovementUsesItsVectorAndRetainsFluidFallDistanceRules() throws Exception {
        Entity entity = mock(Entity.class);
        ServerLevel level = mock(ServerLevel.class);
        when(entity.level()).thenReturn(level);
        when(entity.getOnPosLegacy()).thenReturn(BlockPos.ZERO);
        when(level.getBlockState(BlockPos.ZERO)).thenReturn(Blocks.STONE.defaultBlockState());
        EntityFluidInteraction fluids = new EntityFluidInteraction();
        var field = Entity.class.getDeclaredField("fluidInteraction");
        field.setAccessible(true);
        field.set(entity, fluids);
        doCallRealMethod().when(entity).updateFallDistanceAndCheckFallDamageForClientControlledEntity(any(), anyBoolean());
        // Snapshot 8 delegates the unchanged fall calculation to this protected helper.
        doCallRealMethod().when(entity).updateFallDistanceAndCheckFallDamage(anyDouble(), anyBoolean(), any(), any());
        Vec3 movement = new Vec3(1, -3, 2);
        entity.updateFallDistanceAndCheckFallDamageForClientControlledEntity(movement, false);
        assertEquals(3, entity.fallDistance);
        verify(entity).checkSupportingBlock(false, movement);
        verify(entity).checkFallDamage(false, Blocks.STONE.defaultBlockState(), BlockPos.ZERO);
        fluids.visitedFluidDuringMovement(Fluids.WATER);
        entity.updateFallDistanceAndCheckFallDamageForClientControlledEntity(new Vec3(0, -4, 0), true);
        assertEquals(0, entity.fallDistance, "Water visited during this movement resets the accumulated fall");
        verify(entity).checkFallDamage(true, Blocks.STONE.defaultBlockState(), BlockPos.ZERO);
    }

    @Test
    void clientMovementDoesNotReadAnUnloadedSupportingChunk() {
        Entity entity = mock(Entity.class);
        when(entity.touchingUnloadedChunk()).thenReturn(true);
        doCallRealMethod().when(entity).updateFallDistanceAndCheckFallDamageForClientControlledEntity(any(), anyBoolean());
        entity.updateFallDistanceAndCheckFallDamageForClientControlledEntity(new Vec3(0, -4, 0), true);
        verify(entity, never()).checkSupportingBlock(anyBoolean(), any());
        verify(entity, never()).level();
    }
}
