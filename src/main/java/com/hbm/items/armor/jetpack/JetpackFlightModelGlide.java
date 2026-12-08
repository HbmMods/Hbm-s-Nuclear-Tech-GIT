package com.hbm.items.armor.jetpack;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class JetpackFlightModelGlide extends JetpackFlightModelBase {
	
	public static final JetpackFlightModelGlide INSTANCE = new JetpackFlightModelGlide();

	@Override
	public boolean handleFlight(World world, EntityPlayer player, ItemStack stack, boolean hasFuel, boolean powered, double thrusterSpeed, double fuelSpeed) {
		this.wingedGlide(player);
		return false;
	}
	
	@Override
	public void handleRotationRendering(EntityPlayer player) {
		this.wingedGlideRendering(player);
	}
}
