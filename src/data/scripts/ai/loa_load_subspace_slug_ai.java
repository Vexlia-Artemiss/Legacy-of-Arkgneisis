package data.scripts.ai;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import data.scripts.shipsystems.loa_load_subspace_slug;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles the AI for the subspace slug loader system
 * @author Nicke535
 */
public class loa_load_subspace_slug_ai implements ShipSystemAIScript {
    //How close we need to be to the target, relative to our weapon range
    //      200f would mean "within (weapon range + 200)", while -100f means "within (weapon range - 100)"
    private static final float WEAPON_RANGE_MARGIN = -100f;

    //How much flux do we need our target to have before activating (as a fraction of full flux: 0.8 means 80%)?
    //      This check is skipped if the target is overloaded or lacks a shield
    private static final float FLUX_LEVEL_REQUIRED = 0.85f;

    //Internal variables
    private ShipSystemAPI system;
    private ShipAPI ship;

    //How often we check for AI conditions (min, max). Keep relatively low
    private final IntervalUtil tracker = new IntervalUtil(0.2f, 0.35f);

    @Override
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
    }

    @Override
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        //Don't run any logic when not idle (that is, off cooldown yet inactive)
        if (!system.getState().equals(ShipSystemAPI.SystemState.IDLE)) {
            return;
        }

        tracker.advance(amount);

        //Only run when our tracker is done
        if (tracker.intervalElapsed()) {
            //Basic data useful for several checks
            float ourWeaponRange = getMainGunRange();
            ShipAPI currentTarget = target;
            if (currentTarget == null) {
                if (ship.getAIFlags().getCustom(ShipwideAIFlags.AIFlags.MANEUVER_TARGET) instanceof ShipAPI) {
                    currentTarget = (ShipAPI) ship.getAIFlags().getCustom(ShipwideAIFlags.AIFlags.MANEUVER_TARGET);
                }
                if (currentTarget == null) {
                    return; //We don't run if we have truly no target
                }
            }

            //Check if we're too far away from our current target
            if (MathUtils.getDistance(currentTarget, ship) > ourWeaponRange+WEAPON_RANGE_MARGIN) {
                return;
            }

            //Check if the target has a shield we need to worry about
            boolean hasShield = true;
            if (currentTarget.getShield() == null
                || (currentTarget.getShield().getType() != ShieldAPI.ShieldType.OMNI && currentTarget.getShield().getType() != ShieldAPI.ShieldType.FRONT)
                || currentTarget.getFluxTracker().isOverloadedOrVenting()) {
                hasShield = false;
            }

            //Worry about flux only if the target has a shield
            if (currentTarget.getFluxLevel() < FLUX_LEVEL_REQUIRED
                && hasShield) {
                return;
            }

            //Our target is valid for everything except size, so we run a size check and activate if it goes through
            if (targetIsValidForSize(currentTarget)) {
                activateSystem();
            }
        }
    }

    //Gets the range of our main gun
    private float getMainGunRange() {
        for (WeaponAPI wep : ship.getAllWeapons()) {
            if (wep.getSlot().getId().equals(loa_load_subspace_slug.WEAPON_SLOT_ID)) {
                return wep.getRange();
            }
        }
        return 0f;
    }

    //Gets the largest size of enemy ship in combat (as a number between 1-4, 4 being capital)
    private static final Map<Integer, ShipAPI.HullSize> HULL_SIZE_MAP = new HashMap<>();
    static {
        HULL_SIZE_MAP.put(1, ShipAPI.HullSize.FRIGATE);
        HULL_SIZE_MAP.put(2, ShipAPI.HullSize.DESTROYER);
        HULL_SIZE_MAP.put(3, ShipAPI.HullSize.CRUISER);
        HULL_SIZE_MAP.put(4, ShipAPI.HullSize.CAPITAL_SHIP);
    }
    private int getBiggestEnemySize() {
        int biggest = 1;
        for (ShipAPI otherShip : Global.getCombatEngine().getShips()) {
            if (otherShip.getOwner() == ship.getOwner()) {
                continue;
            }

            //Scuffed, but works
            if (HULL_SIZE_MAP.get(biggest+1) == otherShip.getHullSize()) {
                biggest = biggest+1;
            }
            if (HULL_SIZE_MAP.get(biggest+2) == otherShip.getHullSize()) {
                biggest = biggest+2;
            }
            if (HULL_SIZE_MAP.get(biggest+3) == otherShip.getHullSize()) {
                biggest = biggest+3;
            }

            if (biggest == 4) {
                return biggest; //No reason to keep looking, we've found a Capital Ship
            }
        }
        return biggest;
    }

    //Checks if a target is valid with its current size
    private boolean targetIsValidForSize(ShipAPI target) {
        int biggestEnemySize = getBiggestEnemySize();
        if (target.getHullSize() == HULL_SIZE_MAP.get(biggestEnemySize)) {
            return true;
        }

        //Not biggest size: if any other such large ships are anywhere near us, don't trigger
        List<ShipAPI> otherPotentialTargets = CombatUtils.getShipsWithinRange(ship.getLocation(), 15000f);
        for (ShipAPI otherTarget : otherPotentialTargets) {
            if (otherTarget.getOwner() != target.getOwner()) {
                continue;
            }
            if (otherTarget.getHullSize() == HULL_SIZE_MAP.get(biggestEnemySize)) {
                return false;
            }
        }

        //Even without such a target, we are only allowed to trigger on ships one size down
        if (target.getHullSize() == HULL_SIZE_MAP.get(biggestEnemySize-1)) {
            return true;
        } else {
            return false;
        }
    }

    private void activateSystem() {
        if (!system.isOn()) {
            ship.useSystem();
        }
    }
}
