package loa.hullmods.ars;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

//Slightly improves the live-time of missiles to compensate for the ARS tendency to mount them sideways.
//Hidden everywhere!
public class LoA_MT_MissileFix extends BaseHullMod {

    public static final float RANGE_BONUS = 1.05f;
    
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        stats.getMissileWeaponRangeBonus().modifyMult(id, RANGE_BONUS);
    }
}
