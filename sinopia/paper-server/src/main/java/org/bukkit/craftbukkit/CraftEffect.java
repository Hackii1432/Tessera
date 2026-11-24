package org.bukkit.craftbukkit;

import com.google.common.base.Preconditions;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import org.bukkit.Axis;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.JukeboxSong;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.inventory.ItemType;

public class CraftEffect {

    // Preserve the three removed level-event sounds for existing Bukkit callers.
    @SuppressWarnings("removal")
    public static net.minecraft.network.protocol.Packet<?> createPacket(Effect effect, net.minecraft.core.BlockPos pos, int data) {
        net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound = switch (effect) {
            case DISPENSER_PROJECTILE_LAUNCH -> net.minecraft.sounds.SoundEvents.DISPENSER_LAUNCH;
            case FIREWORK_SHOOT -> net.minecraft.sounds.SoundEvents.FIREWORK_ROCKET_SHOOT;
            case WIND_CHARGE_SHOOT -> net.minecraft.sounds.SoundEvents.WIND_CHARGE_THROW;
            default -> null;
        };
        if (sound == null) return new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(effect.getId(), pos, data, false);
        var random = java.util.concurrent.ThreadLocalRandom.current();
        float volume = effect == Effect.WIND_CHARGE_SHOOT ? 0.5F : 1.0F;
        float pitch = effect == Effect.WIND_CHARGE_SHOOT ? random.nextFloat(1.0F / 3.0F, 0.5F) : 1.2F;
        return new net.minecraft.network.protocol.game.ClientboundSoundPacket(sound, net.minecraft.sounds.SoundSource.BLOCKS,
            pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, volume, pitch, random.nextLong());
    }

    public static <T> int getDataValue(Effect effect, T data, RegistryAccess registryAccess) {
        int dataValue;
        switch (effect) {
            case SCULK_CHARGE:
            case TRIAL_SPAWNER_DETECT_PLAYER:
            case BEE_GROWTH:
            case TURTLE_EGG_PLACEMENT:
            case SMASH_ATTACK:
            case TRIAL_SPAWNER_DETECT_PLAYER_OMINOUS:
            case BONE_MEAL_USE:
            case ENDER_DRAGON_EGG_TELEPORT:
            case SHULKER_TELEPORT:
            case CONSUME_EFFECT_TELEPORT:
            case ENDERMAN_TELEPORT:
                dataValue = (Integer) data;
                break;
            case POTION_BREAK:
            case INSTANT_POTION_BREAK:
                final Color color = (Color) data;
                Preconditions.checkArgument(color.getAlpha() == 255, "Alpha channel is not supported");
                dataValue = color.asRGB();
                break;
            case RECORD_PLAY:
                JukeboxSong song;
                if (data instanceof Material material) {
                    ItemType item = material.asItemType();
                    Preconditions.checkArgument(item != null && item.hasDefaultData(DataComponentTypes.JUKEBOX_PLAYABLE), "Material %s is not a music disc", data);
                    song = item.getDefaultData(DataComponentTypes.JUKEBOX_PLAYABLE).jukeboxSong();
                } else {
                    song = (JukeboxSong) data;
                }
                dataValue = registryAccess.lookupOrThrow(Registries.JUKEBOX_SONG).getId(CraftJukeboxSong.bukkitToMinecraftHolder(song).value());
                break;
            case WHITE_SMOKE_SHOOT:
            case DESTROY_PROGRESS:
            case DESTROY_PROGRESS_WITH_SOUND:
                final BlockFace face = (BlockFace) data;
                Preconditions.checkArgument(face.isCartesian(), face + " isn't cartesian");
                dataValue = org.bukkit.craftbukkit.block.CraftBlock.blockFaceToNotch(face).get3DDataValue();
                break;
            case SMOKE_SHOOT:
                switch ((BlockFace) data) {
                    case DOWN:
                        // SPIGOT-6318: Fallback value for the old directions
                    case NORTH_EAST:
                    case NORTH_WEST:
                    case SOUTH_EAST:
                    case SOUTH_WEST:
                    case SELF:
                        dataValue = 0;
                        break;
                    case UP:
                        dataValue = 1;
                        break;
                    case NORTH:
                        dataValue = 2;
                        break;
                    case SOUTH:
                        dataValue = 3;
                        break;
                    case WEST:
                        dataValue = 4;
                        break;
                    case EAST:
                        dataValue = 5;
                        break;
                    default:
                        throw new IllegalArgumentException("Bad smoke direction!");
                }
                break;
            case STEP_SOUND:
                if (data instanceof Material) {
                    Preconditions.checkArgument(((Material) data).isBlock(), "Material %s is not a block!", data);
                    dataValue = Block.getId(CraftBlockType.bukkitToMinecraft((Material) data).defaultBlockState());
                    break;
                }
                // use the blockdata otherwise
            case DESTROY_BLOCK:
            case DESTROY_BLOCK_WITH_SOUND:
            case BRUSH_BLOCK_COMPLETE:
                dataValue = Block.getId(((org.bukkit.craftbukkit.block.data.CraftBlockData) data).getState());
                break;
            case EXTINGUISH:
            case COMPOSTER_FILL_ATTEMPT:
            case TRIAL_SPAWNER_SPAWN:
            case TRIAL_SPAWNER_SPAWN_MOB_AT:
            case VAULT_ACTIVATE:
            case VAULT_DEACTIVATE:
            case TRIAL_SPAWNER_BECOME_OMINOUS:
            case TRIAL_SPAWNER_SPAWN_ITEM:
                dataValue = ((Boolean) data) ? 1 : 0;
                break;
            case ENDER_DRAGON_BREATH:
                dataValue = ((Boolean) data) ? -1 : 1;
                break;
            case ELECTRIC_SPARK:
                if (data == null) {
                    dataValue = -1;
                } else {
                    switch ((Axis) data) {
                        case X:
                            dataValue = 0;
                            break;
                        case Y:
                            dataValue = 1;
                            break;
                        case Z:
                            dataValue = 2;
                            break;
                        default:
                            throw new IllegalArgumentException("Bad electric spark axis!");
                    }
                }
                break;
            default:
                dataValue = 0;
        }
        return dataValue;
    }
}
