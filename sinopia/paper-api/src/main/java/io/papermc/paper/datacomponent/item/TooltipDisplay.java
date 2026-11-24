package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.DataComponentType;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public interface TooltipDisplay {

    /**
     * Returns a new builder for creating a TooltipDisplay.
     *
     * @return a builder
     */
    @Contract(value = "-> new", pure = true)
    static Builder tooltipDisplay() {
        return ItemComponentTypesBridge.bridge().tooltipDisplay();
    }

    boolean hideTooltip();

    /**
     * Returns whether the client splits and wraps tooltip lines.
     *
     * @return whether line splitting is enabled
     */
    boolean splitLines();

    Set<DataComponentType> hiddenComponents();

    /**
     * Builder for {@link TooltipDisplay}.
     */
    @ApiStatus.NonExtendable
    interface Builder extends DataComponentBuilder<TooltipDisplay> {

        @Contract(value = "_ -> this", mutates = "this")
        Builder hideTooltip(boolean hide);

        /**
         * Controls line splitting and wrapping. New builders default to {@code true}.
         *
         * @param splitLines whether the client should split and wrap tooltip lines
         * @return this builder
         */
        @Contract(value = "_ -> this", mutates = "this")
        Builder splitLines(boolean splitLines);

        @Contract(value = "_ -> this", mutates = "this")
        Builder addHiddenComponents(DataComponentType... components);

        @Contract(value = "_ -> this", mutates = "this")
        Builder hiddenComponents(Set<DataComponentType> components);
    }
}
