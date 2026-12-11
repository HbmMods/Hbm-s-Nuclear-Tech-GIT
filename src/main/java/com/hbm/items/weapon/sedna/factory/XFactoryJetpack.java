package com.hbm.items.weapon.sedna.factory;

import static com.hbm.items.weapon.sedna.factory.XFactory556mm.*;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;

public class XFactoryJetpack {
	
	public static IMagazine MAG_LMG;

	public static void init() {
		
		MAG_LMG = new MagazineBelt().addConfigs(r556_sp, r556_fmj, r556_jhp, r556_ap);
	}
}
