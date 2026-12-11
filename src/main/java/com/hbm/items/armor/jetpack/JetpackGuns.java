package com.hbm.items.armor.jetpack;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryJetpack;
import com.hbm.main.ModEventHandlerClient;
import com.hbm.main.NTMSounds;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Vec3NT;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public class JetpackGuns {
	
	public static double getPitch(EntityPlayer player) {
		Vec3NT heading = new Vec3NT(0, 1, 0).rotateAroundZDeg(-player.rotationPitch - 90).rotateAroundYDeg(-player.rotationYaw + 90);
		Vec3NT vel = new Vec3NT(player.motionX, player.motionY, player.motionZ);
		double newVel = vel.lengthVector();
		
		// causes the tilt difference to lessen if the difference between velocity and heading is smaller
		double delta = BobMathUtil.getCrossAngle(heading, vel);
		double vMax = delta / 128D * 3D; // used to be static 1.5
		
		double prevVel = HbmPlayerProps.getData(player).prevVelocity;
		double velocity = prevVel + (newVel - prevVel) * ModEventHandlerClient.globalInterp;
		double vf = MathHelper.clamp_double(velocity, 0.01, vMax) / vMax;
		double pitch = (-player.rotationPitch - 90) * vf + 90;
		return pitch;
	}

	public static void fireLMG(EntityPlayer player, ItemStack jetpack) {
		
		BulletConfig cfg = (BulletConfig) XFactoryJetpack.MAG_LMG.getType(jetpack, player.inventory);
		int amount = XFactoryJetpack.MAG_LMG.getAmount(jetpack, player.inventory);
		
		if(amount <= 0 || cfg == null) return;
		if(amount > 2) amount = 2;
		
		double pitch = getPitch(player);
		double playerYaw = -player.rotationYaw;
		
		Vec3NT vec = new Vec3NT(1.5, 0, 0);
		vec.rotateAroundYDeg(playerYaw);
		
		for(int i = -1; i <= (amount == 2 ? 1 : -1); i += 2) {
			EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(player.worldObj, cfg, 5, 0.01F, (float) -Math.toRadians(playerYaw), (float) Math.toRadians(pitch));
			proj.setPositionAndRotation(player.posX + vec.xCoord * i, player.posY + vec.yCoord * i + 0.75, player.posZ + vec.zCoord * i, proj.rotationYaw, proj.rotationPitch);
			player.worldObj.spawnEntityInWorld(proj);
		}
		
		XFactoryJetpack.MAG_LMG.useUpAmmo(jetpack, player.inventory, amount);
		player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.JETPACK_GUN_LMG, 5F, 0.9F + player.getRNG().nextFloat() * 0.2F);
		JetpackModular.setCooldown(jetpack, 10);
	}

	public static void fireHMG(EntityPlayer player, ItemStack jetpack) {
		
		BulletConfig cfg = (BulletConfig) XFactoryJetpack.MAG_HMG.getType(jetpack, player.inventory);
		int amount = XFactoryJetpack.MAG_HMG.getAmount(jetpack, player.inventory);
		
		if(amount <= 0 || cfg == null) return;
		
		double pitch = getPitch(player);
		double playerYaw = -player.rotationYaw;
		
		Vec3NT vec = new Vec3NT(1.5, 0, 0);
		vec.rotateAroundYDeg(playerYaw);
		
		int shotsFired = JetpackModular.getShotsFired(jetpack);
		int i = shotsFired % 2 == 0 ? 1 : -1;
		
		EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(player.worldObj, cfg, 15, 0.005F, (float) -Math.toRadians(playerYaw), (float) Math.toRadians(pitch));
		proj.setPositionAndRotation(player.posX + vec.xCoord * i, player.posY + vec.yCoord * i + 0.75, player.posZ + vec.zCoord * i, proj.rotationYaw, proj.rotationPitch);
		player.worldObj.spawnEntityInWorld(proj);
		
		XFactoryJetpack.MAG_HMG.useUpAmmo(jetpack, player.inventory, amount);
		player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.JETPACK_GUN_HMG, 5F, 0.9F + player.getRNG().nextFloat() * 0.2F);
		JetpackModular.setCooldown(jetpack, 5);
		JetpackModular.setShotsFired(jetpack, shotsFired + 1);;
	}
}
