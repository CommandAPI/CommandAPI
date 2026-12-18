/*******************************************************************************
 * Copyright 2024 Jorel Ali (Skepter) - MIT License
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 * the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
 * IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
 * CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 *******************************************************************************/
package dev.jorel.commandapi.nms;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.jorel.commandapi.arguments.ArgumentSubType;
import dev.jorel.commandapi.preprocessor.Differs;
import dev.jorel.commandapi.preprocessor.NMSMeta;
import dev.jorel.commandapi.wrappers.DoubleRange;
import dev.jorel.commandapi.wrappers.IntegerRange;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.*;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.*;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import org.bukkit.block.data.BlockData;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * NMS implementation for Minecraft 26.4
 */
@NMSMeta(compatibleWith = {"26.4"})
public class NMS_26_4 extends NMS_Mojang_Common {

	@Differs(from = "26.3", by = "ResourceKeyArgument -> ResourceArgument")
	@Override
	public final ArgumentType<?> _ArgumentAdvancement() {
		return ResourceArgument.resource(Registries.ADVANCEMENT);
	}

	@Differs(from = "26.3", by = "AngleArgument angle() -> ArgumentType<SingleAngle> angle()")
	@Override
	public final ArgumentType<?> _ArgumentAngle() {
		return AngleArgument.angle();
	}

	@Differs(from = "26.3", by = "SwizzleArgument swizzle() -> ArgumentType<EnumSet<Axis>> swizzle()")
	@Override
	public final ArgumentType<?> _ArgumentAxis() {
		return SwizzleArgument.swizzle();
	}

	@Differs(from = "26.3", by = "BlockPredicateArgument blockPredicate(CommandBuildContext) -> ArgumentType<Result> blockPredicate()")
	@Override
	public final ArgumentType<?> _ArgumentBlockPredicate() {
		return BlockPredicateArgument.blockPredicate();
	}

	@Differs(from = "26.3", by = "BlockStateArgument block(CommandBuildContext) -> ArgumentType<BlockInput> block()")
	@Override
	public final ArgumentType<?> _ArgumentBlockState() {
		return BlockStateArgument.block();
	}

	@Differs(from = "26.3", by = "MessageArgument message() -> ArgumentType<Message> message()")
	@Override
	public final ArgumentType<?> _ArgumentChat() {
		return MessageArgument.message();
	}

	@Differs(from = "26.3", by = "ComponentArgument textComponent(CommandBuildContext) -> ArgumentType<Component> textComponent()")
	@Override
	public ArgumentType<?> _ArgumentChatComponent() {
		return ComponentArgument.textComponent();
	}

	@Differs(from = "26.3", by = "DimensionArgument dimension() -> ArgumentType<ResourceKey<Level>> dimension()")
	@Override
	public final ArgumentType<?> _ArgumentDimension() {
		return DimensionArgument.dimension();
	}

	@Differs(from = "26.3", by = "resource(CommandBuildContext, ResourceKey<Registry<T>>) -> resource(ResourceKey<Registry<T>>)")
	@Override
	public final ArgumentType<?> _ArgumentEnchantment() {
		return ResourceArgument.resource(Registries.ENCHANTMENT);
	}

	@Differs(from = "26.3", by = "Instead of returning EntityArgument, now return ArgumentType<T>")
	@Override
	public final ArgumentType<?> _ArgumentEntity(ArgumentSubType subType) {
		return switch (subType) {
			case ENTITYSELECTOR_MANY_ENTITIES -> EntityArgument.entities();
			case ENTITYSELECTOR_MANY_PLAYERS -> EntityArgument.players();
			case ENTITYSELECTOR_ONE_ENTITY -> EntityArgument.entity();
			case ENTITYSELECTOR_ONE_PLAYER -> EntityArgument.player();
			default -> throw new IllegalArgumentException("Unexpected value: " + subType);
		};
	}

	@Differs(from = "26.3", by = "resource(CommandBuildContext, ResourceKey<Registry<T>>) -> resource(ResourceKey<Registry<T>>)")
	@Override
	public ArgumentType<?> _ArgumentEntitySummon() {
		return ResourceArgument.resource(Registries.ENTITY_TYPE);
	}

	@Differs(from = "26.3", by = "RangeArgument.Floats floatRange() -> ArgumentType<Doubles> floatRange()")
	@Override
	public final ArgumentType<?> _ArgumentFloatRange() {
		return RangeArgument.floatRange();
	}

	@Differs(from = "26.3", by = "RangeArgument.Ints intRange() -> ArgumentType<Ints> intRange()")
	@Override
	public final ArgumentType<?> _ArgumentIntRange() {
		return RangeArgument.intRange();
	}

	@Differs(from = "26.3", by = "ItemPredicateArgument itemPredicate(CommandBuildContext) -> ArgumentType<Result> itemPredicate()")
	@Override
	public final ArgumentType<?> _ArgumentItemPredicate() {
		return ItemPredicateArgument.itemPredicate();
	}

	@Differs(from = "26.3", by = "ItemArgument item(CommandBuildContext) -> ArgumentType<ItemInput> item()")
	@Override
	public final ArgumentType<?> _ArgumentItemStack() {
		return ItemArgument.item();
	}

	@Differs(from = "26.3", by = "OperationArgument operation() -> ArgumentType<Operation> operation()")
	@Override
	public final ArgumentType<?> _ArgumentMathOperation() {
		return OperationArgument.operation();
	}

	@Differs(from = "26.3", by = "IdentifierArgument id() -> ArgumentType<Identifier> id()")
	@Override
	public final ArgumentType<?> _ArgumentMinecraftKeyRegistered() {
		return IdentifierArgument.id();
	}

	@Differs(from = "26.3", by = "resource(CommandBuildContext, ResourceKey<Registry<T>>) -> resource(ResourceKey<Registry<T>>)")
	@Override
	public ArgumentType<?> _ArgumentMobEffect() {
		return ResourceArgument.resource(Registries.MOB_EFFECT);
	}

	@Differs(from = "26.3", by = "CompoundTagArgument compoundTag() -> ArgumentType<CompoundTag> compoundTag()")
	@Override
	public final ArgumentType<?> _ArgumentNBTCompound() {
		return CompoundTagArgument.compoundTag();
	}

	@Differs(from = "26.3", by = "ParticleArgument particle(CommandBuildContext) -> ArgumentType<ParticleOptions> particle()")
	@Override
	public final ArgumentType<?> _ArgumentParticle() {
		return ParticleArgument.particle();
	}

	@Differs(from = "26.3", by = "BlockPosArgument blockPos() -> ArgumentType<Coordinates> blockPos()")
	@Override
	public final ArgumentType<?> _ArgumentPosition() {
		return BlockPosArgument.blockPos();
	}

	@Differs(from = "26.3", by = "ColumnPosArgument columnPos() -> ArgumentType<Coordinates> columnPos()")
	@Override
	public final ArgumentType<?> _ArgumentPosition2D() {
		return ColumnPosArgument.columnPos();
	}

	@Differs(from = "26.3", by = "GameProfileArgument gameProfile() -> ArgumentType<Result> gameProfile()")
	@Override
	public final ArgumentType<?> _ArgumentProfile() {
		return GameProfileArgument.gameProfile();
	}

	@Differs(from = "26.3", by = "ResourceKeyArgument -> ResourceArgument")
	@Override
	public final ArgumentType<?> _ArgumentRecipe() {
		return ResourceArgument.resource(Registries.RECIPE);
	}

	@Differs(from = "26.3", by = "RotationArgument rotation() -> ArgumentType<Coordinates> rotation()")
	@Override
	public final ArgumentType<?> _ArgumentRotation() {
		return RotationArgument.rotation();
	}

	@Differs(from = "26.3", by = "ObjectiveCriteriaArgument criteria() -> ArgumentType<ObjectiveCriteria> criteria()")
	@Override
	public final ArgumentType<?> _ArgumentScoreboardCriteria() {
		return ObjectiveCriteriaArgument.criteria();
	}

	@Differs(from = "26.3", by = "ObjectiveArgument objective() -> ArgumentType<String> objective()")
	@Override
	public final ArgumentType<?> _ArgumentScoreboardObjective() {
		return ObjectiveArgument.objective();
	}

	@Differs(from = "26.3", by = "ScoreboardSlotArgument displaySlot() -> ArgumentType<DisplaySlot> displaySlot()")
	@Override
	public final ArgumentType<?> _ArgumentScoreboardSlot() {
		return ScoreboardSlotArgument.displaySlot();
	}

	@Differs(from = "26.3", by = "TeamArgument team() -> ArgumentType<String> team()")
	@Override
	public final ArgumentType<?> _ArgumentScoreboardTeam() {
		return TeamArgument.team();
	}

	@Differs(from = "26.3", by = "Instead of returning ScoreHolderArgument, now return ArgumentType<Result>")
	@Override
	public final ArgumentType<?> _ArgumentScoreholder(ArgumentSubType subType) {
		return switch(subType) {
			case SCOREHOLDER_SINGLE -> ScoreHolderArgument.scoreHolder();
			case SCOREHOLDER_MULTIPLE -> ScoreHolderArgument.scoreHolders();
			default -> throw new IllegalArgumentException("Unexpected value: " + subType);
		};
	}

	@Differs(from = "26.3", by = "resource(CommandBuildContext, ResourceKey<Registry<T>>) -> resource(ResourceKey<Registry<T>>)")
	@Override
	public final ArgumentType<?> _ArgumentSyntheticBiome() {
		return ResourceArgument.resource(Registries.BIOME);
	}

	@Differs(from = "26.3", by = "FunctionArgument functions() -> ArgumentType<Result> functions()")
	@Override
	public final ArgumentType<?> _ArgumentTag() {
		return FunctionArgument.functions();
	}

	@Differs(from = "26.3", by = "TimeArgument time() -> ArgumentType<Integer> unboundedTime()")
	@Override
	public final ArgumentType<?> _ArgumentTime() {
		// TODO: The TimeArgument now supports a minnimum and maximum time value.
		//  We could expose this in the API.
		//  It also looks like the TimeArgument has supported a minnimum time for a while now,
		//  but our API only lets you get the default minnimum of 0.
		return TimeArgument.time(0);
	}

	@Differs(from = "26.3", by = "UuidArgument uuid() -> ArgumentType<UUID> uuid()")
	@Override
	public final ArgumentType<?> _ArgumentUUID() {
		return UuidArgument.uuid();
	}

	@Differs(from = "26.3", by = "Vec2Argument vec2(boolean) -> ArgumentType<Coordinates> vec2(boolean)")
	@Override
	public final ArgumentType<?> _ArgumentVec2(boolean centerPosition) {
		return Vec2Argument.vec2(centerPosition);
	}

	@Differs(from = "26.3", by = "Vec3Argument vec3(boolean) -> ArgumentType<Coordinates> vec3(boolean)")
	@Override
	public final ArgumentType<?> _ArgumentVec3(boolean centerPosition) {
		return Vec3Argument.vec3(centerPosition);
	}

	@Override
	public String[] compatibleVersions() {
		return new String[]{"26.4"};
	}

	// TODO: Need these?
	private final BiFunction<ItemInput, HolderLookup.Provider, String> serializeComponents;

	public NMS_26_4(Supplier<CommandBuildContext> commandBuildContext, BiFunction<ItemInput, HolderLookup.Provider, String> serializeComponents,
		Function<net.minecraft.world.item.ItemStack, org.bukkit.inventory.ItemStack> itemStackToBukkit,
		Function<net.minecraft.world.level.block.state.BlockState, BlockData> blockStateToBukkit) {
		super(commandBuildContext, itemStackToBukkit, blockStateToBukkit);
		this.serializeComponents = serializeComponents;
	}

	String serializeComponents(ItemInput itemInput, HolderLookup.Provider provider) {
		return this.serializeComponents.apply(itemInput, provider);
	}

	// It looks like there is now also a "HexColorArgument"
	@Differs(from = "26.1", by = "ColorArgument -> TeamColorArgument")
	@Override
	public final ArgumentType<?> _ArgumentChatFormat() {
		return TeamColorArgument.teamColor();
	}

	@Differs(from = "26.1", by = "net.minecraft.advancements.criterion.MinMaxBounds -> net.minecraft.advancements.predicates.MinMaxBounds")
	@Override
	public DoubleRange getDoubleRange(CommandContext<CommandSourceStack> cmdCtx, String key) {
		MinMaxBounds.Doubles range = RangeArgument.Floats.getRange(cmdCtx, key);
		final Double lowBoxed = range.min().orElse(null);
		final Double highBoxed = range.max().orElse(null);
		final double low = lowBoxed == null ? -Double.MAX_VALUE : lowBoxed;
		final double high = highBoxed == null ? Double.MAX_VALUE : highBoxed;
		return new DoubleRange(low, high);
	}

	@Differs(from = "26.1", by = "net.minecraft.advancements.criterion.MinMaxBounds -> net.minecraft.advancements.predicates.MinMaxBounds")
	@Override
	public IntegerRange getIntRange(CommandContext<CommandSourceStack> cmdCtx, String key) {
		MinMaxBounds.Ints range = RangeArgument.Ints.getRange(cmdCtx, key);
		final Integer lowBoxed = range.min().orElse(null);
		final Integer highBoxed = range.max().orElse(null);
		final int low = lowBoxed == null ? Integer.MIN_VALUE : lowBoxed;
		final int high = highBoxed == null ? Integer.MAX_VALUE : highBoxed;
		return new IntegerRange(low, high);
	}
}
