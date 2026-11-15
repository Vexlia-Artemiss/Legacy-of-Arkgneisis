//By Nicke535
//Used in conjunction with the loa_awacs shipsystem script to give AWACS bonuses to ships
package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import data.scripts.shipsystems.loa_awacs;
import org.lazywizard.lazylib.combat.AIUtils;

import java.util.*;
import java.util.List;

public class loa_awacs_bonus_applier_plugin extends BaseEveryFrameCombatPlugin {

    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        // Check if any AWACS has ever existed this combat: if not, we can just not run the script
        Object awacsObj = Global.getCombatEngine().getCustomData().get(loa_awacs.SET_ID);
        if (awacsObj == null) {
            return;
        }

        // Check if any AWACS are currently running. If not, we only need to run the unapplying part, and nothing else in the script
        Set<String> awacsSet = (Set<String>)awacsObj;
        int awacsCount = awacsSet.size();
        if (awacsCount == 0) {
            //No AWACS exist: only unapply existing buffs, don't check for nearby AWACS
            for (ShipAPI ship : Global.getCombatEngine().getShips()) {
                //We don't care about this ship if it's a hulk
                if (!ship.isHulk()) {
                    ship.getMutableStats().getBallisticWeaponRangeBonus().unmodify(loa_awacs.BONUS_ID);
                    ship.getMutableStats().getEnergyWeaponRangeBonus().unmodify(loa_awacs.BONUS_ID);
                }
            }
        } else {
            //Iterates through all ships on the map
            for (ShipAPI ship : Global.getCombatEngine().getShips()) {
                //We don't care about this ship if it's disabled
                if (ship.isHulk()) {
                    continue;
                }

                //Check all nearby friendly ships and see if they are an AWACS provider
                int highestBonusFound = 0;
                List<ShipAPI> allies = AIUtils.getNearbyAllies(ship, loa_awacs.ACTIVE_RANGE);
                allies.add(ship);
                for (ShipAPI ally : allies) {
                    //If they're dead, they don't count
                    if (!ally.isAlive()) {
                        continue;
                    }

                    //Most common case: no awacs tracker stat. Disregard this ally
                    if (ally.getMutableStats().getDynamic().getStat(loa_awacs.TRACKER_STAT_ID + "_1").getModifiedValue() <= 1f) {
                        continue;
                    }

                    //Check which level of bonus the ally is providing
                    if (ally.getMutableStats().getDynamic().getStat(loa_awacs.TRACKER_STAT_ID + "_3").getModifiedValue() > 1f) {
                        highestBonusFound = 3;
                        break; //If we find a lvl 3 bonus, we don't care about the rest of the allies: we're maxed
                    } else if (ally.getMutableStats().getDynamic().getStat(loa_awacs.TRACKER_STAT_ID + "_2").getModifiedValue() > 1f) {
                        highestBonusFound = 2;
                    } else {
                        highestBonusFound = 1;
                    }
                }

                //Applies (or removes) our range bonus depending on highest bonus found
                float targetMult = 1f;
                if (highestBonusFound >= 3) {
                    targetMult = loa_awacs.STAGE_3_RANGE_MULTS.get(ship.getHullSize());
                } else if (highestBonusFound >= 2) {
                    targetMult = loa_awacs.STAGE_2_RANGE_MULTS.get(ship.getHullSize());
                } else if (highestBonusFound >= 1) {
                    targetMult = loa_awacs.STAGE_1_RANGE_MULTS.get(ship.getHullSize());
                }
                if (targetMult > 1f) {
                    ship.getMutableStats().getBallisticWeaponRangeBonus().modifyPercent(loa_awacs.BONUS_ID, (targetMult-1f)*100f);
                    ship.getMutableStats().getEnergyWeaponRangeBonus().modifyPercent(loa_awacs.BONUS_ID, (targetMult-1f)*100f);
                } else {
                    ship.getMutableStats().getBallisticWeaponRangeBonus().unmodify(loa_awacs.BONUS_ID);
                    ship.getMutableStats().getEnergyWeaponRangeBonus().unmodify(loa_awacs.BONUS_ID);
                }
            }
        }
    }
}