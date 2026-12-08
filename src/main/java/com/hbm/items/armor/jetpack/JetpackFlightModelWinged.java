package com.hbm.items.armor.jetpack;

import com.hbm.util.Vec3NT;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class JetpackFlightModelWinged extends JetpackFlightModelBase {
	
	public static final JetpackFlightModelWinged INSTANCE = new JetpackFlightModelWinged();

	@Override
	public boolean handleFlight(World world, EntityPlayer player, ItemStack stack, boolean hasFuel, boolean powered, double thrusterSpeed, double fuelSpeed) {
		
		if(!hasFuel || !powered) {
			this.wingedGlide(player);
			return false;
		}
		
		Vec3NT moveVec = new Vec3NT(0, 1, 0).rotateAroundZDeg(-player.rotationPitch - 90).rotateAroundYDeg(-player.rotationYaw + 90);

		player.motionX += moveVec.xCoord * thrusterSpeed * fuelSpeed;
		player.motionY += moveVec.yCoord * thrusterSpeed * fuelSpeed;
		player.motionZ += moveVec.zCoord * thrusterSpeed * fuelSpeed;
		
		this.wingedGlide(player);
		
		return true;
	}
	
	@Override
	public void handleRotationRendering(EntityPlayer player) {
		this.wingedGlideRendering(player);
	}
}
