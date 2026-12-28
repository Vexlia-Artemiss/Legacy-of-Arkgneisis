package loa.hullmods.ars;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

public class LoAMT_ShieldCoreUpgrade extends LoA_ArsHullmods {

    public static final float EFFICIENCY_BONUS = -0.2f;
    public static final float UPKEEP = 0.25f;
    public static final float SMOD_ARC_BONUS = 30f;

    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        stats.getShieldDamageTakenMult().modifyFlat(id, EFFICIENCY_BONUS);
        stats.getShieldUpkeepMult().modifyFlat(id, UPKEEP);

        boolean sMod = isSMod(stats);
        if(sMod){
            stats.getShieldArcBonus().modifyFlat(id, SMOD_ARC_BONUS);
        }
    }

    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) {
            return "0.2";
        }
        if (index == 1) {
            return "25" + "%";
        }
        return null;
    }

    public String getSModDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) return "" + (int) Math.round(SMOD_ARC_BONUS) + "";
        return null;
    }
}
