package com.hbm.items.armor.jetpack;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class JetpackFlightModelStabilizerHover extends JetpackFlightModelBase {
	
	public static final JetpackFlightModelStabilizerHover INSTANCE = new JetpackFlightModelStabilizerHover();

	@Override
	public boolean handleFlight(World world, EntityPlayer player, ItemStack stack, boolean hasFuel, boolean powered, double thrusterSpeed, double fuelSpeed) {
		if(!hasFuel || player.onGround) return false;
		
		if(powered) {
			player.motionY += thrusterSpeed * fuelSpeed;
		}
		
		this.hoverBrake(player);
		
		return true;
	}
}
