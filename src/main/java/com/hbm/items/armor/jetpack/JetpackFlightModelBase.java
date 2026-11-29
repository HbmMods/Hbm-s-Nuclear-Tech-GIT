package com.hbm.items.armor.jetpack;

import com.hbm.util.Vec3NT;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class JetpackFlightModelBase {

	/**
	 * @param world
	 * @param player
	 * @param stack the jetpack in question
	 * @param hasFuel enables powered flight
	 * @param powered if the space bar is held, usually requesting the engine to turn on
	 * @return true if powered flight is used and fuel should be used up
	 */
	public abstract boolean handleFlight(World world, EntityPlayer player, ItemStack stack, boolean hasFuel, boolean powered, double thrusterSpeed, double fuelSpeed);
	
	public void hoverBrake(EntityPlayer player) {

		// this worked for the original hoverpack so let's just steal it
		if(!player.isSneaking() || player.motionY < -0.3) {
			if(player.motionY < -1)			player.motionY += 0.2D;
			else if(player.motionY < -0.1)	player.motionY += 0.1D;
			else if(player.motionY < 0)		player.motionY = 0;
			
			// more air mobility, hell yeah
			if(player.motionY == 0) {
				Vec3NT heading = new Vec3NT(-player.moveForward, 0, player.moveStrafing).rotateAroundYDeg(-player.rotationYaw + 90);
				player.motionX += heading.xCoord * 0.05;
				player.motionZ += heading.zCoord * 0.05;
			}
		}
	}
	
	public void wingedGlide(EntityPlayer player) {
		
		Vec3NT vel = new Vec3NT(player.motionX, player.motionY, player.motionZ);
		Vec3NT heading = new Vec3NT(0, 1, 0).rotateAroundZDeg(-player.rotationPitch - 90).rotateAroundYDeg(-player.rotationYaw + 90);
		
		double velocity = vel.lengthVector();
		double glide = MathHelper.clamp_double((velocity - 0.2D) / 2D, 0D, 1D);//0.8D;
		double speedLimit = Math.max(heading.yCoord, 0);
		
		player.motionX *= (1D - glide);
		player.motionY *= (1D - glide);
		player.motionZ *= (1D - glide);
		
		player.motionX += heading.xCoord * velocity * glide;
		player.motionY += heading.yCoord * velocity * glide;
		player.motionZ += heading.zCoord * velocity * glide;
		
		player.motionX /= 0.95D;
		player.motionY /= 0.95D + speedLimit * 0.15D;
		player.motionZ /= 0.95D;
	}
}
