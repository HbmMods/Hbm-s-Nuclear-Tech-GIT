package com.hbm.items.weapon.sedna.factory;

import static com.hbm.items.weapon.sedna.factory.XFactory556mm.*;
import static com.hbm.items.weapon.sedna.factory.XFactory50.*;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;

public class XFactoryJetpack {

	public static IMagazine MAG_LMG;
	public static IMagazine MAG_HMG;

	public static void init() {

		MAG_LMG = new MagazineBelt().addConfigs(r556_sp, r556_fmj, r556_jhp, r556_ap);
		MAG_HMG = new MagazineBelt().addConfigs(bmg50_sp, bmg50_fmj, bmg50_jhp, bmg50_ap, bmg50_du, bmg50_he);
	}
}
