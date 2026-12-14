package com.hbm.blocks.generic;

import java.util.ArrayList;

import com.hbm.itempool.ItemPool;
import com.hbm.itempool.ItemPoolsCrate;
import com.hbm.items.ModItems;
import com.hbm.lib.RefStrings;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockAmmoCrate extends Block {

	@SideOnly(Side.CLIENT) private IIcon iconTop;
	@SideOnly(Side.CLIENT) private IIcon iconBottom;

	public BlockAmmoCrate(Material mat) {
		super(mat);
	}
	
	@Override
	@SideOnly(Side.CLIENT)
	public void registerBlockIcons(IIconRegister iconRegister) {
		this.iconTop = iconRegister.registerIcon(RefStrings.MODID + ":crate_ammo_top");
		this.iconBottom = iconRegister.registerIcon(RefStrings.MODID + ":crate_ammo_bottom");
		this.blockIcon = iconRegister.registerIcon(RefStrings.MODID + ":crate_ammo_side");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIcon(int side, int metadata) {
		return side == 0 ? this.iconBottom : (side == 1 ? this.iconTop : this.blockIcon);
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if(player.getHeldItem() != null && player.getHeldItem().getItem().equals(ModItems.crowbar)) {
			if(!world.isRemote) {
				dropContents(world, x, y, z);
				world.func_147480_a(x, y, z, false);
				world.playSoundEffect(x, y, z, "hbm:block.crateBreak", 0.5F, 1.0F);
			}
			return true;
		}
		return false;
	}
	
	public void dropContents(World world, int x, int y, int z) {
		ArrayList<ItemStack> items = getContents(world, x, y, z);

		for(ItemStack item : items) {
			this.dropBlockAsItem(world, x, y, z, item);
		}
	}
	
	public ArrayList<ItemStack> getContents(World world, int x, int y, int z) {
	
		ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
		int num = 4 + world.rand.nextInt(3);
		
		for(int i = 0; i < num; i++) {
			ret.add(ItemPool.getStack(ItemPoolsCrate.POOL_AMMO, world.rand));
		}
		return ret;
	}
}
