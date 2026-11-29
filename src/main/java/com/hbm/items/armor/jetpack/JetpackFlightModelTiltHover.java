package com.hbm.items.armor.jetpack;

import com.hbm.util.Vec3NT;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class JetpackFlightModelTiltHover extends JetpackFlightModelBase {
	
	public static final JetpackFlightModelTiltHover INSTANCE = new JetpackFlightModelTiltHover();

	@Override
	public boolean handleFlight(World world, EntityPlayer player, ItemStack stack, boolean hasFuel, boolean powered, double thrusterSpeed, double fuelSpeed) {
		if(!hasFuel || player.onGround) return false;
		
		float pitchRange = 10F;
		Vec3NT moveVec = new Vec3NT(0, 1, 0).rotateAroundZDeg(MathHelper.clamp_float(-player.rotationPitch, -pitchRange, pitchRange)).rotateAroundYDeg(-player.rotationYaw + 90);

		player.motionX += moveVec.xCoord * thrusterSpeed * fuelSpeed;
		if(powered) player.motionY += moveVec.yCoord * thrusterSpeed * fuelSpeed;
		player.motionZ += moveVec.zCoord * thrusterSpeed * fuelSpeed;

		this.hoverBrake(player);
		
		return true;
	}
}
