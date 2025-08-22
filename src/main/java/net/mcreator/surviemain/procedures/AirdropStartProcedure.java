package net.mcreator.surviemain.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandSource;

import net.mcreator.surviemain.network.SurvieMainModVariables;

import javax.annotation.Nullable;

import java.util.Comparator;

@Mod.EventBusSubscriber
public class AirdropStartProcedure {
	@SubscribeEvent
	public static void onWorldTick(TickEvent.LevelTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			execute(event, event.level);
		}
	}

	public static void execute(LevelAccessor world) {
		execute(null, world);
	}

	private static void execute(@Nullable Event event, LevelAccessor world) {
		Entity armor_stand = null;
		if (SurvieMainModVariables.WorldVariables.get(world).big_x != 0 && SurvieMainModVariables.WorldVariables.get(world).big_z != 0) {
			SurvieMainModVariables.WorldVariables.get(world).current_tick = SurvieMainModVariables.WorldVariables.get(world).current_tick + 1;
			SurvieMainModVariables.WorldVariables.get(world).syncData(world);
			if (SurvieMainModVariables.WorldVariables.get(world).current_tick == 6000) {
				SurvieMainModVariables.WorldVariables.get(world).airdrop_type = Mth.nextInt(RandomSource.create(), 1, 10);
				SurvieMainModVariables.WorldVariables.get(world).syncData(world);
				if (world instanceof ServerLevel _level) {
					Entity entityToSpawn = EntityType.ARMOR_STAND.spawn(_level, BlockPos.containing(SurvieMainModVariables.WorldVariables.get(world).small_x, 200, SurvieMainModVariables.WorldVariables.get(world).small_z), MobSpawnType.MOB_SUMMONED);
					if (entityToSpawn != null) {
						entityToSpawn.setDeltaMovement(0, 0, 0);
					}
				}
				armor_stand = (Entity) world.getEntitiesOfClass(ArmorStand.class, AABB.ofSize(new Vec3(SurvieMainModVariables.WorldVariables.get(world).small_x, 200, SurvieMainModVariables.WorldVariables.get(world).small_z), 10, 10, 10), e -> true)
						.stream().sorted(new Object() {
							Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
								return Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_x, _y, _z));
							}
						}.compareDistOf(SurvieMainModVariables.WorldVariables.get(world).small_x, 200, SurvieMainModVariables.WorldVariables.get(world).small_z)).findFirst().orElse(null);
				if (armor_stand instanceof ArmorStand) {
					armor_stand.setInvisible(true);
					armor_stand.setNoGravity(true);
					if (world instanceof ServerLevel _level)
						_level.getServer().getCommands().performPrefixedCommand(
								new CommandSourceStack(CommandSource.NULL, new Vec3(SurvieMainModVariables.WorldVariables.get(world).small_x, 200, SurvieMainModVariables.WorldVariables.get(world).small_z), Vec2.ZERO, _level, 4, "",
										Component.literal(""), _level.getServer(), null).withSuppressedOutput(),
								("spreadplayers " + SurvieMainModVariables.WorldVariables.get(world).small_x + " " + SurvieMainModVariables.WorldVariables.get(world).small_z + " " + SurvieMainModVariables.WorldVariables.get(world).big_x + " "
										+ SurvieMainModVariables.WorldVariables.get(world).big_z + " false @e[type=armor_stand,limit=1,sort=nearest]"));
					SurvieMainModVariables.WorldVariables.get(world).armor_x = armor_stand.getX();
					SurvieMainModVariables.WorldVariables.get(world).syncData(world);
					SurvieMainModVariables.WorldVariables.get(world).armor_y = armor_stand.getY();
					SurvieMainModVariables.WorldVariables.get(world).syncData(world);
					SurvieMainModVariables.WorldVariables.get(world).armor_z = armor_stand.getZ();
					SurvieMainModVariables.WorldVariables.get(world).syncData(world);
					if (!armor_stand.level().isClientSide())
						armor_stand.discard();
					if (!world.isClientSide() && world.getServer() != null)
						world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(("Airdrop dans 5 minutes: " + "x:" + SurvieMainModVariables.WorldVariables.get(world).armor_x + "y:"
								+ SurvieMainModVariables.WorldVariables.get(world).armor_y + "z:" + SurvieMainModVariables.WorldVariables.get(world).armor_z)), false);
				} else {
					if (!world.isClientSide() && world.getServer() != null)
						world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(("Pas de armor_stand: " + SurvieMainModVariables.WorldVariables.get(world).current_tick + " x: "
								+ SurvieMainModVariables.WorldVariables.get(world).small_x + " z: " + SurvieMainModVariables.WorldVariables.get(world).small_z)), false);
				}
			}
			if (SurvieMainModVariables.WorldVariables.get(world).current_tick == 12000) {
				if (!world.isClientSide() && world.getServer() != null)
					world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(
							("AIRDROP A SPAWN: " + "x:" + SurvieMainModVariables.WorldVariables.get(world).armor_x + "y:" + SurvieMainModVariables.WorldVariables.get(world).armor_y + "z:" + SurvieMainModVariables.WorldVariables.get(world).armor_z)),
							false);
				world.setBlock(BlockPos.containing(SurvieMainModVariables.WorldVariables.get(world).armor_x, SurvieMainModVariables.WorldVariables.get(world).armor_y, SurvieMainModVariables.WorldVariables.get(world).armor_z),
						Blocks.CHEST.defaultBlockState(), 3);
				if (SurvieMainModVariables.WorldVariables.get(world).airdrop_type >= 1 && SurvieMainModVariables.WorldVariables.get(world).airdrop_type <= 3) {
					if (world instanceof ServerLevel _level)
						_level.getServer().getCommands()
								.performPrefixedCommand(new CommandSourceStack(CommandSource.NULL,
										new Vec3(SurvieMainModVariables.WorldVariables.get(world).armor_x, SurvieMainModVariables.WorldVariables.get(world).armor_y, SurvieMainModVariables.WorldVariables.get(world).armor_z), Vec2.ZERO, _level, 4, "",
										Component.literal(""), _level.getServer(), null).withSuppressedOutput(), "data merge block ~ ~ ~ {LootTable:\"survie_main:chests/coffreressource\"}");
				} else if (SurvieMainModVariables.WorldVariables.get(world).airdrop_type >= 4 && SurvieMainModVariables.WorldVariables.get(world).airdrop_type <= 7) {
					if (world instanceof ServerLevel _level)
						_level.getServer().getCommands()
								.performPrefixedCommand(new CommandSourceStack(CommandSource.NULL,
										new Vec3(SurvieMainModVariables.WorldVariables.get(world).armor_x, SurvieMainModVariables.WorldVariables.get(world).armor_y, SurvieMainModVariables.WorldVariables.get(world).armor_z), Vec2.ZERO, _level, 4, "",
										Component.literal(""), _level.getServer(), null).withSuppressedOutput(), "data merge block ~ ~ ~ {LootTable:\"survie_main:chests/coffrebase\"}");
				} else if (SurvieMainModVariables.WorldVariables.get(world).airdrop_type >= 8 && SurvieMainModVariables.WorldVariables.get(world).airdrop_type <= 10) {
					if (world instanceof ServerLevel _level)
						_level.getServer().getCommands()
								.performPrefixedCommand(new CommandSourceStack(CommandSource.NULL,
										new Vec3(SurvieMainModVariables.WorldVariables.get(world).armor_x, SurvieMainModVariables.WorldVariables.get(world).armor_y, SurvieMainModVariables.WorldVariables.get(world).armor_z), Vec2.ZERO, _level, 4, "",
										Component.literal(""), _level.getServer(), null).withSuppressedOutput(), "data merge block ~ ~ ~ {LootTable:\"survie_main:chests/coffreraid\"}");
				} else {
					if (!world.isClientSide() && world.getServer() != null)
						world.getServer().getPlayerList().broadcastSystemMessage(Component.literal(("PAS AIRDROP TYPE" + SurvieMainModVariables.WorldVariables.get(world).airdrop_type)), false);
				}
			}
			if (SurvieMainModVariables.WorldVariables.get(world).current_tick == 12001) {
				SurvieMainModVariables.WorldVariables.get(world).current_tick = 0;
				SurvieMainModVariables.WorldVariables.get(world).syncData(world);
				SurvieMainModVariables.WorldVariables.get(world).armor_x = 0;
				SurvieMainModVariables.WorldVariables.get(world).syncData(world);
				SurvieMainModVariables.WorldVariables.get(world).armor_y = 0;
				SurvieMainModVariables.WorldVariables.get(world).syncData(world);
				SurvieMainModVariables.WorldVariables.get(world).armor_z = 0;
				SurvieMainModVariables.WorldVariables.get(world).syncData(world);
			}
		}
	}
}
