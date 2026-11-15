package data.hullmods;

import com.fs.starfarer.api.combat.BaseHullMod;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class loamt_modulatedinjectors extends BaseHullMod {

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

    @Override
    public String getUnapplicableReason(ShipAPI ship) {
        return "Only compatible with Exodus Initiative hulls.";
    }

    @Override
    public boolean isApplicableToShip(ShipAPI ship) {
        // Allows any ship with a loamt hull id
        return ship.getHullSpec().getHullId().startsWith("loamt_");
    }
}
