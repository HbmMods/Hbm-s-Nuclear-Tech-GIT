package com.hbm.items.armor.jetpack;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class JetpackFlightModelStabilizer extends JetpackFlightModelBase {
	
	public static final JetpackFlightModelStabilizer INSTANCE = new JetpackFlightModelStabilizer();

	@Override
	public boolean handleFlight(World world, EntityPlayer player, ItemStack stack, boolean hasFuel, boolean powered, double thrusterSpeed, double fuelSpeed) {
		if(!powered) return false;
		
		if(powered) {
			player.motionY += thrusterSpeed * fuelSpeed;
		}
		
		return true;
	}
}
