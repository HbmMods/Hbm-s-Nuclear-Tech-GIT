package com.hbm.blocks.generic;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.hbm.blocks.ModBlocks;
import com.hbm.itempool.ItemPool;
import com.hbm.itempool.ItemPoolsCrate;
import com.hbm.items.ModItems;

import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BlockCrate extends BlockFalling {

	public BlockCrate(Material mat) {
		super(mat);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		
		if(player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.crowbar) {
			if(!world.isRemote) {
				dropItems(world, x, y, z);
				world.func_147480_a(x, y, z, false);
				world.playSoundEffect(x, y, z, "hbm:block.crateBreak", 0.5F, 1.0F);
			}
			return true;
		}
		return false;
	}

	public void dropItems(World world, int x, int y, int z) {
		
		List<ItemStack> list = new ArrayList();
		Random rand = world.rand;

		int num = rand.nextInt(3) + 3;

		if(this == ModBlocks.crate_weapon) {
			num = 1 + rand.nextInt(2);
			if(rand.nextInt(100) == 34) num = 25;
		}

		if(this == ModBlocks.crate_red) num = 3;
		
		String pool = null;
		
		// not the greatest but definitely better than before
		if(this == ModBlocks.crate) pool = ItemPoolsCrate.POOL_SUPPLY;
		if(this == ModBlocks.crate_weapon) pool = ItemPoolsCrate.POOL_WEAPON;
		if(this == ModBlocks.crate_lead) pool = ItemPoolsCrate.POOL_HAZARD;
		if(this == ModBlocks.crate_metal) pool = ItemPoolsCrate.POOL_MACHINE;
		if(this == ModBlocks.crate_red) pool = ItemPoolsCrate.POOL_RED;
		
		if(pool != null) for(int i = 0; i < num; i++) {
			list.add(ItemPool.getStack(pool, rand));
		}

		for(ItemStack item : list) {
			this.dropBlockAsItem(world, x, y, z, item);
		}
	}
}
