package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.core.registries.BuiltInRegistries;

/** Keeps the public Brigadier primitives while using the current vanilla wire types. */
public final class PaperArgumentTypes {
    private PaperArgumentTypes() {
    }

    @SuppressWarnings("unchecked")
    public static <T> SerializableArgument.BrigadierWrapper<T> serializable(final ArgumentType<T> type) {
        if (type instanceof SerializableArgument.BrigadierWrapper<T> wrapper) {
            return wrapper;
        }
        final ArgumentType<?> converted = switch (type) {
            case BoolArgumentType ignored -> BooleanArgument.bool();
            case IntegerArgumentType value -> IntegerArgument.integer(value.getMinimum(), value.getMaximum());
            case LongArgumentType value -> LongArgument.longArg(value.getMinimum(), value.getMaximum());
            case FloatArgumentType value -> FloatArgument.floatArg(value.getMinimum(), value.getMaximum());
            case DoubleArgumentType value -> DoubleArgument.doubleArg(value.getMinimum(), value.getMaximum());
            case StringArgumentType value -> switch (value.getType()) {
                case SINGLE_WORD -> StringArgument.word();
                case QUOTABLE_PHRASE -> StringArgument.string();
                case GREEDY_PHRASE -> StringArgument.greedyString();
            };
            default -> throw new IllegalArgumentException("Argument type has no vanilla serialization: " + type);
        };
        return (SerializableArgument.BrigadierWrapper<T>) converted;
    }

    public static boolean isRecognized(final ArgumentType<?> type) {
        try {
            return BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getKey(serializable(type).argument().type()) != null;
        } catch (final IllegalArgumentException exception) {
            return false;
        }
    }
}
