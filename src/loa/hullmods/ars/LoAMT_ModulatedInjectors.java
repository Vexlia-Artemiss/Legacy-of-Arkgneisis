package loa.hullmods.ars;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;

public class LoAMT_ModulatedInjectors extends LoA_ArsHullmods {

    public static final float SPEED_BONUS = 10f;
    public static final float ZEROFLUX_BONUS = 20f;
    
    @Override
    public void applyEffectsBeforeShipCreation(HullSize hullSize, MutableShipStatsAPI stats, String id) {
        stats.getMaxSpeed().modifyFlat(id, SPEED_BONUS);
        stats.getZeroFluxSpeedBoost().modifyFlat(id, -1f * ZEROFLUX_BONUS);
    }

    @Override
    public String getDescriptionParam(int index, HullSize hullSize) {
        if (index == 0) {
            return "" + (int) SPEED_BONUS;
        }
        if (index == 1) {
            return "" + (int) ZEROFLUX_BONUS;
        }
        return null;
    }

}
