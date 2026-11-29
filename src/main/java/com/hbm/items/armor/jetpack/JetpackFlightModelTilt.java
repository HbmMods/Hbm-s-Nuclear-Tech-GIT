package com.hbm.items.armor.jetpack;

import com.hbm.util.Vec3NT;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class JetpackFlightModelTilt extends JetpackFlightModelBase {
	
	public static final JetpackFlightModelTilt INSTANCE = new JetpackFlightModelTilt();

	@Override
	public boolean handleFlight(World world, EntityPlayer player, ItemStack stack, boolean hasFuel, boolean powered, double thrusterSpeed, double fuelSpeed) {
		if(!hasFuel || !powered) return false;
		
		Vec3NT moveVec = new Vec3NT(0, 1, 0).rotateAroundZDeg(-player.rotationPitch).rotateAroundYDeg(-player.rotationYaw + 90);

		player.motionX += moveVec.xCoord * thrusterSpeed * fuelSpeed;
		player.motionY += moveVec.yCoord * thrusterSpeed * fuelSpeed;
		player.motionZ += moveVec.zCoord * thrusterSpeed * fuelSpeed;
		
		return true;
	}
}
