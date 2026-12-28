package loa.hullmods.ars;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

public class LoAMT_SuspendedMounts extends LoA_ArsHullmods {

    public static final float RECOIL_BONUS = 40f;
    public static final float SMOD_WEAPON_HP_BONUS = 50f;
    public static final float SMOD_WEAPON_TURN_RATE_BONUS = 30f;
    
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        stats.getMaxRecoilMult().modifyMult(id, 1f - RECOIL_BONUS * 0.01f);
        stats.getRecoilPerShotMult().modifyMult(id, 1f - RECOIL_BONUS * 0.01f);
        stats.getRecoilDecayMult().modifyMult(id, 1f - (0.01f * RECOIL_BONUS));

        boolean sMod = isSMod(stats);
        if(sMod){
            stats.getWeaponHealthBonus().modifyPercent(id, SMOD_WEAPON_HP_BONUS);
            stats.getWeaponTurnRateBonus().modifyPercent(id, SMOD_WEAPON_TURN_RATE_BONUS);
        }
    }

    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) {
            return "" + (int) RECOIL_BONUS + "%";
        }
        return null;
    }

    @Override
    public String getSModDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) {
            return "" + (int) SMOD_WEAPON_HP_BONUS + "%";
        }
        if (index == 1) {
            return "" + (int) SMOD_WEAPON_TURN_RATE_BONUS + "%";
        }
        return null;
    }
}
