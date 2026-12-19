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

import com.google.common.io.Files;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.jorel.commandapi.arguments.ArgumentSubType;
import dev.jorel.commandapi.arguments.SuggestionProviders;
import dev.jorel.commandapi.preprocessor.Differs;
import dev.jorel.commandapi.preprocessor.NMSMeta;
import dev.jorel.commandapi.wrappers.DoubleRange;
import dev.jorel.commandapi.wrappers.IntegerRange;
import dev.jorel.commandapi.wrappers.SimpleFunctionWrapper;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.*;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.*;
import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.scores.ScoreHolder;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.Recipe;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * NMS implementation for Minecraft 26.4
 */
@NMSMeta(compatibleWith = {"26.4"})
public class NMS_26_4 extends NMS_Mojang_Common {
	public NMS_26_4(
		Function<net.minecraft.world.item.ItemStack, org.bukkit.inventory.ItemStack> itemStackToBukkit,
		Function<net.minecraft.world.level.block.state.BlockState, BlockData> blockStateToBukkit
	) {
		super(itemStackToBukkit, blockStateToBukkit);
	}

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

	@Differs(from = "26.1", by = "ColorArgument -> TeamColorArgument")
	@Override
	public final ArgumentType<?> _ArgumentChatFormat() {
		return TeamColorArgument.teamColor();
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
		// NOTE: The vanilla effect command uses ResourceOrTagArgument.resourceOrTag(Registries.MOB_EFFECT).
		//  This seems to allow specifying only a single effect like we currently support, or a tag which
		//  somehow maps to multiple effects (https://minecraft.wiki/w/Commands/effect#History:~:text=now%20accepts%20mob%20effect%20tags).
		//  We could add that capability to the API, though PotionEffectArgument would need to be capable of returning
		//  multiple arguments.
		//  I'm not sure if the mob effect registry has tags in versions prior to 26.4, but ResourceOrTagArgument
		//  seems to exist in earlier versions, so maybe this would also apply to them?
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
		// NOTE: The TimeArgument now supports a minimum and maximum time value.
		//  We could expose this in the API.
		//  It also looks like the TimeArgument has supported a minimum time for a while now,
		//  but our API only lets you get the default minimum of 0.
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

	@Differs(from = "26.3", by = "ResourceKeyArgument -> ResourceArgument")
	@Override
	public Advancement getAdvancement(CommandContext<CommandSourceStack> cmdCtx, String key)
		throws CommandSyntaxException {
		return AdvancementHolder.wrap(ResourceArgument.getAdvancement(cmdCtx, key)).toBukkit();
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

	@Differs(from = "26.3", by = "CommandFunction#instatiate(CompoundTag, CommandDispatcher) -> CommandFunction#instatiate(CompoundTag)")
	@Override
	protected InstantiatedFunction<CommandSourceStack> instantiateCommandFunction(
		CommandFunction<CommandSourceStack> commandFunction
	) throws FunctionInstantiationException {
		return commandFunction.instantiate(null);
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

	@Differs(from = "26.3", by = "ResourceKeyArgument#getRecipe -> ResourceArgument#getLearnableRecipe")
	@Override
	public final <T extends Recipe> T getRecipe(CommandContext<CommandSourceStack> cmdCtx, String key, BiFunction<NamespacedKey, Recipe, T> result) throws CommandSyntaxException {
		RecipeHolder<?> recipe = ResourceArgument.getLearnableRecipe(cmdCtx, key);
		return result.apply(fromResourceLocation(recipe.id().identifier()), recipe.toBukkitRecipe());
	}

	@Differs(from = "26.3", by = "ScoreHolderArgument#getNames now accepts WildcardSupplier as 3rd argument")
	@Override
	public final Collection<String> getScoreHolderMultiple(CommandContext<CommandSourceStack> cmdCtx, String key) throws CommandSyntaxException {
		// In the vanilla scoreboard command, TRACKED_PLAYERS_WILDCARD is always used for multiple score holders.
		//  It looks like this makes it so that giving a wildcard ("*") successfully selects all players
		final Collection<? extends ScoreHolder> scoreHolders = ScoreHolderArgument.getNames(cmdCtx, key, ScoreHolderArgument.TRACKED_PLAYERS_WILDCARD);
		Set<String> scoreHolderNames = new HashSet<>();
		for (ScoreHolder scoreHolder : scoreHolders) {
			scoreHolderNames.add(scoreHolder.getScoreboardName());
		}
		return scoreHolderNames;
	}

	@Differs(from = "26.3", by = "ScoreHolderArgument#getNames now accepts WildcardSupplier as 3rd argument")
	@Override
	public final String getScoreHolderSingle(CommandContext<CommandSourceStack> cmdCtx, String key) throws CommandSyntaxException {
		// In the vanilla scoreboard command, EMPTY_WILDCARD is always used for single score holders.
		//  It looks like this makes it so that giving a wildcard ("*" = all players) to a single
		//  score holder argument makes it fail with "no target given" rather than the "first" player.
		return ScoreHolderArgument.getName(cmdCtx, key, ScoreHolderArgument.EMPTY_WILDCARD).getScoreboardName();
	}

	@Differs(from = "26.3", by = "SharedSuggestionProvider -> SuggestionContext")
	@Differs(from = "26.3", by = "CommandSourceStack#getAvailableSounds removed")
	@Override
	public final SuggestionProvider<CommandSourceStack> getSuggestionProvider(SuggestionProviders provider) {
		return switch (provider) {
			case FUNCTION -> (context, builder) -> {
				ServerFunctionManager functionData = this.<MinecraftServer>getMinecraftServer().getFunctions();
				SuggestionContext.suggestResource(functionData.getTagNames(), builder, "#");
				return SuggestionContext.suggestResource(functionData.getFunctionNames(), builder);
			};
			case RECIPES -> (cmdCtx, builder) -> SuggestionContext.suggestResource(this.<MinecraftServer>getMinecraftServer().getRecipeManager()
				.getRecipes().stream().map(holder -> holder.id().identifier()), builder);
			case SOUNDS ->
				(cmdCtx, builder) -> {
					// NOTE: net.minecraft.commands.suggestions.SuggestAvailableSounds still somehow calls
					//  context.getSource().availableSounds(). Somehow, it is working with a
					//  CommandContext<? extends SuggestionContext> instead of CommandContext<CommandSourceStack>,
					//  so the `availableSounds` method is available. Should we have a SuggestionContext here?
					//  Either way, in previous versions and this version, the following line of code is
					//  what ends up being called anyway.
					Stream<Identifier> availableSounds = BuiltInRegistries.SOUND_EVENT.stream().map(SoundEvent::location);
					return SuggestionContext.suggestResource(availableSounds, builder);
				};
			case ADVANCEMENTS -> (cmdCtx, builder) -> SuggestionContext.suggestResource(this.<MinecraftServer>getMinecraftServer().getAdvancements()
				.getAllAdvancements().stream().map(AdvancementHolder::id), builder);
			case LOOT_TABLES ->
				(cmdCtx, builder) -> {
					// TODO: Test this actually works
					final List<Identifier> LootTableKeys = this.<MinecraftServer>getMinecraftServer().reloadableRegistries().lookup().lookupOrThrow(Registries.LOOT_TABLE).listElementIds().map(ResourceKey::identifier).toList();
					return SuggestionContext.suggestResource(LootTableKeys, builder);
				};
			case BIOMES -> _ArgumentSyntheticBiome()::listSuggestions;
			case ENTITIES -> (cmdCtx, builder) -> SuggestionContext.suggestResource(
				BuiltInRegistries.ENTITY_TYPE
					.stream()
					.filter(type -> type.isEnabled(cmdCtx.getSource().enabledFeatures()) && type.canSummon()),
				builder, EntityType::getKey, EntityType::getDescription
			);
			case POTION_EFFECTS ->
				(context, builder) -> SuggestionContext.suggestResource(BuiltInRegistries.MOB_EFFECT.keySet(), builder);
		};
	}

	@Differs(from = "26.3", by = "ServerFunctionManager#getTag wraps a null result in an optional, instead of returning an empty List")
	@Override
	public final SimpleFunctionWrapper[] getTag(NamespacedKey key) {
		Collection<CommandFunction<CommandSourceStack>> customFunctions = this.<MinecraftServer>getMinecraftServer().getFunctions()
			.getTag(Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey()))
			.orElse(List.of());
		SimpleFunctionWrapper[] convertedCustomFunctions = new SimpleFunctionWrapper[customFunctions.size()];
		int index = 0;
		for (CommandFunction<CommandSourceStack> customFunction : customFunctions) {
			convertedCustomFunctions[index++] = convertFunction(customFunction);
		}
		return convertedCustomFunctions;
	}

	@Differs(from = "26.3", by = "net.minecraft.commands.synchronization.ArgumentUtils -> net.minecraft.commands.ArgumentUtils")
	@Override
	public final void createDispatcherFile(File file, CommandDispatcher<CommandSourceStack> dispatcher) throws IOException {
		Files.asCharSink(file, StandardCharsets.UTF_8).write(new GsonBuilder().setPrettyPrinting().create()
			.toJson(ArgumentUtils.serializeNodeToJson(dispatcher, dispatcher.getRoot())));
	}
}
