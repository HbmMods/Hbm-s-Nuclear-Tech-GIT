package com.hbm.blocks.generic;

import java.util.function.Consumer;
import java.util.function.Function;

import com.hbm.blocks.generic.BlockPedestal.TileEntityPedestal;
import com.hbm.blocks.generic.BlockSkeletonHolder.TileEntitySkeletonHolder;
import com.hbm.entity.mob.EntityUndeadSoldier;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.items.ItemEnums.EnumSecretType;
import com.hbm.items.ModItems;
import com.hbm.util.EnumUtil;
import com.hbm.util.Vec3NT;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class DungeonSpawner extends BlockContainer {

	public DungeonSpawner() {
		super(Material.rock);
	}

	@Override
	public TileEntity createNewTileEntity(World world, int meta) {
		return new TileEntityDungeonSpawner();
	}
	
	public static class TileEntityDungeonSpawner extends TileEntity {
		
		public int phase = 0;
		public int timer = 0;
		public EnumSpawnerType type = EnumSpawnerType.SPIRE;
		
		@Override
		public void updateEntity() {
			
			if(!worldObj.isRemote) {
				type.phase.accept(this);
				if(type.phaseCondition.apply(this)) {
					phase++;
					timer = 0;
				} else {
					timer++;
				}
			}
		}

		@Override
		public void writeToNBT(NBTTagCompound nbt) {
			super.writeToNBT(nbt);
			nbt.setInteger("phase", phase);
			nbt.setByte("type", (byte) type.ordinal());
		}

		@Override
		public void readFromNBT(NBTTagCompound nbt) {
			super.readFromNBT(nbt);
			this.phase = nbt.getInteger("phase");
			this.type = EnumUtil.grabEnumSafely(EnumSpawnerType.class, nbt.getByte("type"));
		}
	}
	
	public static enum EnumSpawnerType {

		SPIRE(CON_ABERRATOR, PHASE_ABERRATOR),
		ALTAR(CON_ALTAR, PHASE_ALTAR);

		public Function<TileEntityDungeonSpawner, Boolean> phaseCondition;
		public Consumer<TileEntityDungeonSpawner> phase;
		
		private EnumSpawnerType(Function<TileEntityDungeonSpawner, Boolean> con, Consumer<TileEntityDungeonSpawner> ph) {
			this.phaseCondition = con;
			this.phase = ph;
		}
	}
	
	/// SPIRE ///
	
	public static Function<TileEntityDungeonSpawner, Boolean> CON_ABERRATOR = (tile) -> {
		World world = tile.getWorldObj();
		if(world.difficultySetting.ordinal() == 0) return false;
		int x = tile.xCoord;
		int y = tile.yCoord;
		int z = tile.zCoord;
		if(tile.phase == 0) {
			if(world.getTotalWorldTime() % 20 != 0) return false;
			return !world.getEntitiesWithinAABB(EntityPlayer.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y - 2, z + 1).expand(20, 10, 20)).isEmpty();
		}
		if(tile.phase < 3) {
			if(world.getTotalWorldTime() % 20 != 0 || tile.timer < 60) return false;
			return world.getEntitiesWithinAABB(EntityUndeadSoldier.class, AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y - 2, z + 1).expand(50, 20, 50)).isEmpty();
		}
		return false;
	};
	
	public static Consumer<TileEntityDungeonSpawner> PHASE_ABERRATOR = (tile) -> {
		World world = tile.getWorldObj();
		int x = tile.xCoord;
		int y = tile.yCoord;
		int z = tile.zCoord;
		if(tile.phase == 1 || tile.phase == 2) {
			if(tile.timer == 0) {
				Vec3NT vec = new Vec3NT(10, 0, 0);
				for(int i = 0; i < 10; i++) {
					EntityUndeadSoldier mob = new EntityUndeadSoldier(world);
					for(int j = 0; j < 7; j++) {
						mob.setPositionAndRotation(x + 0.5 + vec.xCoord, y - 3 + j, z + 0.5 + vec.zCoord, i * 36F, 0);
						if(mob.getCanSpawnHere()) {
							mob.onSpawnWithEgg(null);
							world.spawnEntityInWorld(mob);
							break;
						}
					}
					
					vec.rotateAroundYDeg(36D);
				}
			}
		}
		if(tile.phase > 2) {
			TileEntity te = world.getTileEntity(x, y + 18, z);
			if(te instanceof TileEntitySkeletonHolder) {
				TileEntitySkeletonHolder skeleton = (TileEntitySkeletonHolder) te;
				if(world.rand.nextInt(5) == 0) {
					skeleton.item = new ItemStack(ModItems.item_secret, 1, EnumSecretType.ABERRATOR.ordinal());
				} else {
					skeleton.item = new ItemStack(ModItems.clay_tablet, 1, 1);
				}
				skeleton.markDirty();
				world.markBlockForUpdate(x, y + 18, z);
			}
			world.setBlock(x, y, z, Blocks.obsidian);
		}
	};
	
	/// ALTAR ///
	
	public static Function<TileEntityDungeonSpawner, Boolean> CON_ALTAR = (tile) -> {
		
		World world = tile.getWorldObj();
		if(world.difficultySetting.ordinal() == 0) return false;
		int x = tile.xCoord;
		int y = tile.yCoord;
		int z = tile.zCoord;
		
		if(tile.phase == 0) {
			return !world.getEntitiesWithinAABB(EntityPlayer.class, AxisAlignedBB.getBoundingBox(x, y + 2, z, x + 1, y + 3, z + 1).expand(100, 20, 100)).isEmpty();
		}
		if(tile.phase == 2) {
			return !world.getEntitiesWithinAABB(EntityPlayer.class, AxisAlignedBB.getBoundingBox(x, y + 2, z, x + 1, y + 3, z + 1).expand(25, 15, 25)).isEmpty();
		}
		
		return false;
	};
	
	public static Consumer<TileEntityDungeonSpawner> PHASE_ALTAR = (tile) -> {
		
		World world = tile.getWorldObj();
		int x = tile.xCoord;
		int y = tile.yCoord;
		int z = tile.zCoord;
		
		if(tile.phase == 1) {
			TileEntity te = world.getTileEntity(x, y + 1, z);
			if(te instanceof TileEntityPedestal) {
				TileEntityPedestal pedestal = (TileEntityPedestal) te;
				pedestal.item = new ItemStack(ModItems.item_secret, 1, world.rand.nextBoolean() ? EnumSecretType.FOLLY.ordinal() : EnumSecretType.ABERRATOR.ordinal());
				pedestal.markDirty();
				world.markBlockForUpdate(x, y + 1, z);
				
				tile.phase++;
				tile.markDirty();
				return;
			}
		}
		
		if(tile.phase == 3) {
			
			TileEntity te = world.getTileEntity(x, y + 1, z);
			if(te instanceof TileEntityPedestal) {
				TileEntityPedestal pedestal = (TileEntityPedestal) te;
				pedestal.item = null;
				pedestal.markDirty();
				world.markBlockForUpdate(x, y + 1, z);
				
				ExplosionVNT vnt = new ExplosionVNT(world, x + 0.5, y + 2.5, z + 0.5, 3F);
				vnt.setSFX(new ExplosionEffectWeapon(5, 1F, 0.5F));
				vnt.explode();
				
				Vec3NT vec = new Vec3NT(5, 0, 0);
				for(int i = 0; i < 10; i++) {
					EntityUndeadSoldier mob = new EntityUndeadSoldier(world);
					for(int j = 0; j < 7; j++) {
						mob.setPositionAndRotation(x + 0.5 + vec.xCoord, y - 3 + j, z + 0.5 + vec.zCoord, i * 36F, 0);
						if(mob.getCanSpawnHere()) {
							mob.onSpawnWithEgg(null);
							world.spawnEntityInWorld(mob);
							break;
						}
					}
					
					vec.rotateAroundYDeg(36D);
				}
			}
			
			world.setBlock(x, y, z, Blocks.obsidian);
		}
	};
}
