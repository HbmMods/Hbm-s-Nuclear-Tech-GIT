package com.hbm.items.special;

import java.util.List;

import com.hbm.config.WeaponConfig;
import com.hbm.entity.effect.EntityBlackHole;
import com.hbm.entity.effect.EntityRagingVortex;
import com.hbm.entity.effect.EntityVortex;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.items.ItemEnumMulti;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

public class ItemSingularity extends ItemEnumMulti {

	public ItemSingularity() {
		super(EnumSingularityType.class, true, true);
		this.setMaxStackSize(1);
	}
	
	public static enum EnumSingularityType {
		PROTO, STANDARD, BHOLE, SPARK
	}

	@Override
	public boolean onEntityItemUpdate(EntityItem entity) {
		
		if(!entity.worldObj.isRemote && entity != null && entity.onGround && WeaponConfig.dropSing) {
			ItemStack stack = entity.getEntityItem();
			World world = entity.worldObj;
			EnumSingularityType type = EnumUtil.grabEnumSafely(EnumSingularityType.class, stack.getItemDamage());
			
			EntityBlackHole bhole = null;
			
			switch(type) {
				case PROTO: {
					ExplosionVNT vnt = new ExplosionVNT(world, entity.posX, entity.posY, entity.posZ, 5F);
					vnt.setEntityProcessor(new EntityProcessorCrossSmooth(0.5, 250).setupPiercing(15F, 0.5F));
					vnt.setPlayerProcessor(new PlayerProcessorStandard());
					vnt.setSFX(new ExplosionEffectWeapon(5, 1F, 0.5F));
					vnt.explode();
				} break;
				case STANDARD: bhole = new EntityVortex(world, 1.5F); break;
				case BHOLE: bhole = new EntityBlackHole(world, 1.5F); break;
				case SPARK: bhole = new EntityRagingVortex(world, 3.5F); break;
			}
			
			if(bhole != null) {
				bhole.setPosition(entity.posX, entity.posY, entity.posZ);
				world.spawnEntityInWorld(bhole);
			}
			
			entity.setDead();
		}

		return false;
	}
	
	@Override
	public void addInformation(ItemStack itemstack, EntityPlayer player, List list, boolean bool) {
		list.add(EnumChatFormatting.RED + "[" + I18nUtil.resolveKey("trait.drop") + "]");
	}
}
