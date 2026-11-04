package org.bukkit.block.data.type;

import org.bukkit.block.data.BlockData;

/**
 * 'has_record' is a quick flag to check whether this jukebox has a record
 * inside it.
 */
public interface Jukebox extends BlockData {

    /**
     * Gets the value of the 'has_record' property.
     *
     * @return the 'has_record' value
     */
    boolean hasRecord();

    /**
     * Sets the value of the 'has_record' property.
     *
     * @param hasRecord the new 'has_record' value
     */
    void setHasRecord(boolean hasRecord);

    /**
     * Gets whether the jukebox uses the container above it as a playlist.
     * @return the playlist mode
     */
    boolean isPlaylistMode();

    /**
     * Sets the playlist flag on these block data. This does not create a container.
     * @param playlistMode the new playlist mode
     */
    void setPlaylistMode(boolean playlistMode);
}
