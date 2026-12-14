package com.hbm.blocks.generic;

import java.util.ArrayList;

import com.hbm.itempool.ItemPool;
import com.hbm.itempool.ItemPoolsCrate;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BlockJungleCrate extends Block {

	public BlockJungleCrate(Material material) {
		super(material);
	}

	public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {

		ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
		int num = 2 + world.rand.nextInt(3 + fortune);
		
		for(int i = 0; i < num; i++) {
			ret.add(ItemPool.getStack(ItemPoolsCrate.POOL_JUNGLE, world.rand));
		}
		return ret;
	}
}
