package com.hbm.items.weapon.sedna.factory;

import static com.hbm.items.weapon.sedna.factory.XFactory556mm.*;
import static com.hbm.items.weapon.sedna.factory.XFactory50.*;
import static com.hbm.items.weapon.sedna.factory.XFactoryCatapult.*;
import static com.hbm.items.weapon.sedna.factory.XFactoryEnergy.*;
import static com.hbm.items.weapon.sedna.factory.XFactoryRocket.*;

import com.hbm.config.ServerConfig;
import com.hbm.config.RunningConfig.ConfigWrapper;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;

public class XFactoryJetpack {

	public static IMagazine MAG_LMG;
	public static IMagazine MAG_HMG;
	public static IMagazine MAG_LASER;
	public static IMagazine MAG_ROCKET;
	public static IMagazine MAG_BOMB;

	public static void init() {

		MAG_LMG = new MagazineBelt().addConfigs(r556_sp, r556_fmj, r556_jhp, r556_ap);
		MAG_HMG = new MagazineBelt().addConfigs(bmg50_sp, bmg50_fmj, bmg50_jhp, bmg50_ap, bmg50_du, bmg50_he);
		MAG_LASER = new MagazineBelt().addConfigs(energy_las, energy_las_overcharge, energy_las_ir);
		MAG_ROCKET = new MagazineFullReload(0, 24).addConfigs(rocket_ml);
		MAG_BOMB = new MagazineFullReload(1, 2).addConfigs(nuke_standard, nuke_demo, nuke_high, nuke_tots, nuke_hive, nuke_balefire);
	}

	public static ConfigWrapper<Float> JETPACK_LMG_DAMAGE =		new ConfigWrapper(5F);
	public static ConfigWrapper<Float> JETPACK_HMG_DAMAGE =		new ConfigWrapper(15F);
	public static ConfigWrapper<Float> JETPACK_LASER_DAMAGE =	new ConfigWrapper(25F);
	public static ConfigWrapper<Float> JETPACK_ROCKET_DAMAGE =	new ConfigWrapper(30F);
	public static ConfigWrapper<Float> JETPACK_NUKE_DAMAGE =	new ConfigWrapper(250F);

	public static void initConfig() {
		ServerConfig.configMap.put("JETPACK_LMG_DAMAGE", JETPACK_LMG_DAMAGE);
		ServerConfig.configMap.put("JETPACK_HMG_DAMAGE", JETPACK_HMG_DAMAGE);
		ServerConfig.configMap.put("JETPACK_LASER_DAMAGE", JETPACK_LASER_DAMAGE);
		ServerConfig.configMap.put("JETPACK_ROCKET_DAMAGE", JETPACK_ROCKET_DAMAGE);
		ServerConfig.configMap.put("JETPACK_NUKE_DAMAGE", JETPACK_NUKE_DAMAGE);
	}
}
