package com.hbm.itempool;

import static com.hbm.lib.HbmChestContents.weighted;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.items.ModItems;
import com.hbm.items.ItemEnums.EnumSecretType;
import com.hbm.items.machine.ItemBatteryPack.EnumBatteryPack;
import com.hbm.items.machine.ItemCircuit.EnumCircuitType;
import com.hbm.items.weapon.grenade.ItemGrenadeUniversal;
import com.hbm.items.weapon.grenade.ItemGrenadeExtra.EnumGrenadeExtra;
import com.hbm.items.weapon.grenade.ItemGrenadeFilling.EnumGrenadeFilling;
import com.hbm.items.weapon.grenade.ItemGrenadeFuze.EnumGrenadeFuze;
import com.hbm.items.weapon.grenade.ItemGrenadeShell.EnumGrenadeShell;
import com.hbm.items.weapon.sedna.factory.GunFactory.EnumAmmo;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemPoolsCrate {
	
	public static final String POOL_SUPPLY = "POOL_CRATE_SUPPLY";
	public static final String POOL_WEAPON = "POOL_CRATE_WEAPON";
	public static final String POOL_HAZARD = "POOL_CRATE_HAZARD";
	public static final String POOL_MACHINE = "POOL_CRATE_MACHINE";
	public static final String POOL_RED = "POOL_CRATE_RED";
	public static final String POOL_JUNGLE = "POOL_CRATE_JUNGLE";
	public static final String POOL_AMMO = "POOL_CRATE_AMMO";
	
	public static void init() {

		// standard wooden spply crates
		new ItemPool(POOL_SUPPLY) {{
			this.pool = new WeightedRandomChestContent[] {
					weighted(ModItems.syringe_metal_stimpak, 0, 1, 1, 10),
					weighted(ModItems.syringe_antidote, 0, 1, 1, 5),
					weighted(ItemGrenadeUniversal.make(EnumGrenadeShell.FRAG, EnumGrenadeFilling.HE, EnumGrenadeFuze.S3, EnumGrenadeExtra.FRAG_SLEEVE), 1, 1, 8),
					weighted(ItemGrenadeUniversal.make(EnumGrenadeShell.STICK, EnumGrenadeFilling.HE, EnumGrenadeFuze.IMPACT), 1, 1, 6),
					weighted(ItemGrenadeUniversal.make(EnumGrenadeShell.FRAG, EnumGrenadeFilling.INC, EnumGrenadeFuze.S7), 1, 1, 4),
					weighted(ModItems.ammo_container, 0, 1, 1, 2),
			};
		}};

		// green weapon crates
		new ItemPool(POOL_WEAPON) {{
			this.pool = new WeightedRandomChestContent[] {
					weighted(ModItems.gun_light_revolver, 0, 1, 1, 10),
					weighted(ModItems.gun_maresleg, 0, 1, 1, 7),
					weighted(ModItems.gun_heavy_revolver, 0, 1, 1, 5),
					weighted(ModItems.gun_greasegun, 0, 1, 1, 5),
					weighted(ModItems.gun_liberator, 0, 1, 1, 2),
					weighted(ModItems.gun_flaregun, 0, 1, 1, 8),
					weighted(ModItems.gun_panzerschreck, 0, 1, 1, 1),
					weighted(ModItems.gun_fliegerfaust, 0, 1, 1, 2),
			};
		}};

		// lead hazard crates
		new ItemPool(POOL_HAZARD) {{
			this.pool = new WeightedRandomChestContent[] {
					weighted(ModItems.ingot_uranium, 0, 1, 4, 8),
					weighted(ModItems.ingot_neptunium, 0, 1, 1, 2),
					weighted(ModItems.ingot_uranium_fuel, 0, 1, 4, 5),
					weighted(ModItems.billet_uzh, 0, 8, 8, 5),
					weighted(ModItems.cell_deuterium, 0, 1, 4, 10),
					weighted(ModItems.cell_tritium, 0, 1, 4, 10),
					weighted(ModItems.pellet_rtg, 0, 1, 1, 8),
					weighted(ModItems.powder_yellowcake, 0, 4, 16, 10),
			};
		}};

		// metal machine crates
		new ItemPool(POOL_MACHINE) {{
			this.pool = new WeightedRandomChestContent[] {
					weighted(ModBlocks.machine_press, 0, 1, 1, 10),
					weighted(ModBlocks.anvil_steel, 0, 1, 1, 10),
					weighted(ModBlocks.machine_electric_furnace_off, 0, 1, 1, 10),
					weighted(ModBlocks.machine_soldering_station, 0, 1, 1, 3),
					weighted(ModBlocks.machine_diesel, 0, 1, 1, 5),
					weighted(ModItems.motor, 0, 1, 8, 5),
					weighted(ModItems.coil_copper, 0, 4, 16, 10),
					weighted(DictFrame.fromOne(ModItems.circuit, EnumCircuitType.ANALOG), 1, 4, 10),
					weighted(new ItemStack(ModItems.battery_pack, 1, EnumBatteryPack.BATTERY_LEAD.ordinal()), 1, 1, 10),
			};
		}};

		// red crate
		new ItemPool(POOL_RED) {{
			this.pool = new WeightedRandomChestContent[] {
					weighted(ModItems.mysteryshovel, 0, 1, 1, 10),
					weighted(ModItems.gun_heavy_revolver_lilmac, 0, 1, 1, 5),
					weighted(ModItems.gun_autoshotgun_sexy, 0, 1, 1, 5),
					weighted(ModItems.gun_maresleg_broken, 0, 1, 1, 5),
					weighted(DictFrame.fromOne(ModItems.item_secret, EnumSecretType.SELENIUM_STEEL), 1, 1, 20),
					weighted(ModItems.battery_spark, 0, 1, 1, 10),
					weighted(ModItems.bottle_sparkle, 0, 1, 1, 5),
					weighted(ModItems.bottle_rad, 0, 1, 1, 5),
					weighted(ModItems.ring_starmetal, 0, 1, 1, 5),
			};
		}};

		// enargite jungle temple crate
		new ItemPool(POOL_JUNGLE) {{
			this.pool = new WeightedRandomChestContent[] {
					weighted(Items.gold_ingot, 0, 1, 1, 25),
					weighted(ModItems.crystal_gold, 0, 1, 1, 25),
					weighted(ModItems.coin_token, 0, 1, 1, 20),
					weighted(ModItems.key_red_cracked, 0, 1, 1, 10),
					weighted(ModItems.gem_alexandrite, 0, 1, 1, 2),
					weighted(DictFrame.fromOne(ModItems.item_secret, EnumSecretType.SELENIUM_STEEL), 1, 1, 1),
					weighted(DictFrame.fromOne(ModItems.item_secret, EnumSecretType.ABERRATOR), 1, 1, 1),
			};
		}};

		// starmetal ammo crate
		new ItemPool(POOL_AMMO) {{
			this.pool = new WeightedRandomChestContent[] {
					weighted(ModItems.cap_nuka, 0, 1, 4, 25),
					weighted(ModItems.syringe_metal_stimpak, 0, 1, 1, 25),
					weighted(ModItems.syringe_metal_super, 0, 1, 1, 5),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.P9_SP), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.P9_FMJ), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.M357_SP), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.M357_FMJ), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.M44_SP), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.M44_FMJ), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.R556_SP), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.R556_FMJ), 8, 12, 10),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.R762_SP), 8, 12, 7),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.R762_FMJ), 8, 12, 7),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.G12), 6, 12, 15),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.G12_SLUG), 6, 12, 15),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.G40_HE), 8, 12, 5),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.ROCKET_HE), 8, 12, 5),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.ROCKET_MICRO), 8, 12, 5),
					weighted(DictFrame.fromOne(ModItems.ammo_standard, EnumAmmo.NUKE_STANDARD), 1, 1, 1),
			};
		}};
	}
}
