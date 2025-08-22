package net.mcreator.surviemain.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.CommandSourceStack;

import net.mcreator.surviemain.network.SurvieMainModVariables;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;

public class SetvarProcedure {
	public static void execute(LevelAccessor world, CommandContext<CommandSourceStack> arguments) {
		SurvieMainModVariables.WorldVariables.get(world).current_tick = 0;
		SurvieMainModVariables.WorldVariables.get(world).syncData(world);
		SurvieMainModVariables.WorldVariables.get(world).small_x = new Object() {
			public double getX() {
				try {
					return BlockPosArgument.getLoadedBlockPos(arguments, "small").getX();
				} catch (CommandSyntaxException e) {
					e.printStackTrace();
					return 0;
				}
			}
		}.getX();
		SurvieMainModVariables.WorldVariables.get(world).syncData(world);
		SurvieMainModVariables.WorldVariables.get(world).small_z = new Object() {
			public double getZ() {
				try {
					return BlockPosArgument.getLoadedBlockPos(arguments, "small").getZ();
				} catch (CommandSyntaxException e) {
					e.printStackTrace();
					return 0;
				}
			}
		}.getZ();
		SurvieMainModVariables.WorldVariables.get(world).syncData(world);
		SurvieMainModVariables.WorldVariables.get(world).big_x = new Object() {
			public double getX() {
				try {
					return BlockPosArgument.getLoadedBlockPos(arguments, "big").getX();
				} catch (CommandSyntaxException e) {
					e.printStackTrace();
					return 0;
				}
			}
		}.getX();
		SurvieMainModVariables.WorldVariables.get(world).syncData(world);
		SurvieMainModVariables.WorldVariables.get(world).big_z = new Object() {
			public double getZ() {
				try {
					return BlockPosArgument.getLoadedBlockPos(arguments, "big").getZ();
				} catch (CommandSyntaxException e) {
					e.printStackTrace();
					return 0;
				}
			}
		}.getZ();
		SurvieMainModVariables.WorldVariables.get(world).syncData(world);
		if (!world.isClientSide() && world.getServer() != null)
			world.getServer().getPlayerList().broadcastSystemMessage(Component.literal("Data airdrop sauvegardees"), false);
	}
}
