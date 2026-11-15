package data.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;

/**
 * Author: SafariJohn
 */
public class LoA_XenoEnvironment extends BaseHullMod {
    public static final float MAX_PERCENT_OF_BASE = 2.5f;

    @Override
    public void applyEffectsBeforeShipCreation(ShipAPI.HullSize hullSize, MutableShipStatsAPI stats, String id) {
        float max = stats.getVariant().getHullSpec().getMaxCrew();
        float min = stats.getVariant().getHullSpec().getMinCrew();

        // Increase min crew required to match max
        float mod = max - min;
        if (mod < 0) mod = 0;
        if (mod + min > min * MAX_PERCENT_OF_BASE) mod = min * MAX_PERCENT_OF_BASE - min;

        stats.getMinCrewMod().modifyFlat(id, (int) mod);
    }

    @Override
    public String getDescriptionParam(int index, ShipAPI.HullSize hullSize, ShipAPI ship) {
        return ((int) (MAX_PERCENT_OF_BASE * 100f)) + "%";
    }

}
