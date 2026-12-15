package com.hbm.items.weapon.sedna.factory;

import static com.hbm.items.weapon.sedna.factory.XFactory556mm.*;
import static com.hbm.items.weapon.sedna.factory.XFactory50.*;
import static com.hbm.items.weapon.sedna.factory.XFactoryCatapult.*;
import static com.hbm.items.weapon.sedna.factory.XFactoryEnergy.*;
import static com.hbm.items.weapon.sedna.factory.XFactoryRocket.*;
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
}
