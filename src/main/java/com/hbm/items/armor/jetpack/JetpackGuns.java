package com.hbm.items.armor.jetpack;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryJetpack;
import com.hbm.items.weapon.sedna.impl.ItemGunStinger;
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
			EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(player.worldObj, cfg, XFactoryJetpack.JETPACK_LMG_DAMAGE.get(), 0.01F, (float) -Math.toRadians(playerYaw), (float) Math.toRadians(pitch));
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
		
		EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(player.worldObj, cfg, XFactoryJetpack.JETPACK_HMG_DAMAGE.get(), 0.005F, (float) -Math.toRadians(playerYaw), (float) Math.toRadians(pitch));
		proj.setPositionAndRotation(player.posX + vec.xCoord * i, player.posY + vec.yCoord * i + 0.75, player.posZ + vec.zCoord * i, proj.rotationYaw, proj.rotationPitch);
		player.worldObj.spawnEntityInWorld(proj);
		
		XFactoryJetpack.MAG_HMG.useUpAmmo(jetpack, player.inventory, 1);
		player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.JETPACK_GUN_HMG, 5F, 0.9F + player.getRNG().nextFloat() * 0.2F);
		JetpackModular.setCooldown(jetpack, 5);
		JetpackModular.setShotsFired(jetpack, shotsFired + 1);
	}

	public static void fireLaser(EntityPlayer player, ItemStack jetpack) {
		
		BulletConfig cfg = (BulletConfig) XFactoryJetpack.MAG_LASER.getType(jetpack, player.inventory);
		int amount = XFactoryJetpack.MAG_LASER.getAmount(jetpack, player.inventory);
		
		if(amount <= 0 || cfg == null) return;
		
		double pitch = getPitch(player);
		double playerYaw = -player.rotationYaw;
		
		Vec3NT vec = new Vec3NT(1, 0, 0);
		vec.rotateAroundYDeg(playerYaw);
		double inaccuracy = 1.5D;
		
		for(int i = -1; i <= 1; i += 2) {
			float beamYaw = (float) -(playerYaw + player.getRNG().nextGaussian() * inaccuracy);
			float beamPitch = (float) -(pitch + player.getRNG().nextGaussian() * inaccuracy);
			EntityBulletBeamBase proj = new EntityBulletBeamBase(player, cfg, XFactoryJetpack.JETPACK_LASER_DAMAGE.get());
			proj.setPositionAndRotation(player.posX + vec.xCoord * i, player.posY + vec.yCoord * i + 0.75, player.posZ + vec.zCoord * i, beamYaw, beamPitch);
			proj.setHeadingFromCurrentRotation();
			proj.performHitscanExternal(250);
			player.worldObj.spawnEntityInWorld(proj);
		}
		
		XFactoryJetpack.MAG_LASER.useUpAmmo(jetpack, player.inventory, 1);
		player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.GUN_LASER_PISTOL_FIRE, 5F, 0.9F + player.getRNG().nextFloat() * 0.2F);
		JetpackModular.setCooldown(jetpack, 3);
	}

	public static void fireRocket(EntityPlayer player, ItemStack jetpack) {
		
		BulletConfig cfg = (BulletConfig) XFactoryJetpack.MAG_ROCKET.getType(jetpack, player.inventory);
		int amount = XFactoryJetpack.MAG_ROCKET.getAmount(jetpack, player.inventory);
		
		if(amount <= 0 || cfg == null) return;
		
		double pitch = getPitch(player);
		double playerYaw = -player.rotationYaw;
		
		Vec3NT vec = new Vec3NT(1.5, 0, 0);
		vec.rotateAroundYDeg(playerYaw);
		
		int i = amount % 2 == 0 ? 1 : -1;

		int target = ItemGunStinger.getLockonTarget(player, 150D, 30D); // lol, lmao
		EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(player.worldObj, cfg, XFactoryJetpack.JETPACK_ROCKET_DAMAGE.get(), 0F, (float) -Math.toRadians(playerYaw), (float) Math.toRadians(pitch));
		proj.setPositionAndRotation(player.posX + vec.xCoord * i, player.posY + vec.yCoord * i + 0.75, player.posZ + vec.zCoord * i, proj.rotationYaw, proj.rotationPitch);
		proj.accel = 4;
		if(target != -1) proj.lockonTarget = player.worldObj.getEntityByID(target);
		player.worldObj.spawnEntityInWorld(proj);
		
		XFactoryJetpack.MAG_ROCKET.useUpAmmo(jetpack, player.inventory, 1);
		player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.GUN_ROCKET_FLAME, 5F, 0.9F + player.getRNG().nextFloat() * 0.2F);
		JetpackModular.setCooldown(jetpack, 10);
	}

	public static void fireBomb(EntityPlayer player, ItemStack jetpack) {
		
		BulletConfig cfg = (BulletConfig) XFactoryJetpack.MAG_BOMB.getType(jetpack, player.inventory);
		int amount = XFactoryJetpack.MAG_BOMB.getAmount(jetpack, player.inventory);
		
		if(amount <= 0 || cfg == null) return;
		
		double pitch = getPitch(player);
		double playerYaw = -player.rotationYaw;
		
		Vec3NT vec = new Vec3NT(1.5, 0, 0);
		vec.rotateAroundYDeg(playerYaw);
		
		int i = amount % 2 == 0 ? 1 : -1;
		double fow = 3D;
		double fuckwitCompensator = 0.6D;

		for(int j = 0; j < cfg.projectilesMin; j++) {
			EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(player.worldObj, cfg, XFactoryJetpack.JETPACK_NUKE_DAMAGE.get(), 0, (float) -Math.toRadians(playerYaw), (float) Math.toRadians(pitch));
			proj.motionX = player.motionX * fuckwitCompensator;
			proj.motionY = player.motionY * fuckwitCompensator - j * 0.075; // make hives spread out
			proj.motionZ = player.motionZ * fuckwitCompensator;
			proj.setPosition(player.posX + vec.xCoord * i + proj.motionX * fow, player.posY + vec.yCoord * i + 0.75 + proj.motionY * fow, player.posZ + vec.zCoord * i + proj.motionZ * fow);
			player.worldObj.spawnEntityInWorld(proj);
		}
		
		XFactoryJetpack.MAG_BOMB.useUpAmmo(jetpack, player.inventory, 1);
		player.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, NTMSounds.GUN_BOMB_WHISTLE, 15F, 0.9F + player.getRNG().nextFloat() * 0.2F);
		JetpackModular.setCooldown(jetpack, 20);
	}
}
