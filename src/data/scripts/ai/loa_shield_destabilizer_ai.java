package data.scripts.ai;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import data.scripts.shipsystems.loa_shield_destabilizer_system;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * AI for the Shield Destabilizer system
 *
 * @author Nicke535
 */
public class loa_shield_destabilizer_ai implements ShipSystemAIScript {
    //Range of the system
    private static final float SYSTEM_RANGE = 3000f;

    //How often we check for AI conditions (min, max).
    private final IntervalUtil tracker = new IntervalUtil(0.25f, 0.35f);

    //Utility in-script variables
    private ShipAPI ship;
    private ShipSystemAPI system;
    private ShipwideAIFlags flags;
    private CombatEngineAPI engine;


    @Override
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
        this.flags = flags;
        this.engine = engine;
    }

    @Override
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        //Return if we're dead
        if (!ship.isAlive()) {
            return;
        }
        //Ignore paused time
        if (engine.isPaused()) {
            return;
        }

        //Only check intermittently for our detailed conditions
        tracker.advance(amount);
        if (tracker.intervalElapsed()) {
            //If the system has no ammo [or is not ready to use], don't even try
            if (system.isOutOfAmmo() || system.getState() != ShipSystemAPI.SystemState.IDLE) {
                return;
            }

            //If our current target cannot be affected by our system, don't trigger (includes if the enemy has no shield)
            if (!canBeUsedOnTarget(target)) {
                return;
            }

            //If our target is already affected by the system, don't trigger
            if (targetAlreadyAffected(target)) {
                return;
            }

            //Finally, only trigger if the target is in range (both of the system and of our weapons)
            if (MathUtils.getDistance(ship.getLocation(), target.getLocation()) <= getLongestWeaponRange(ship)
                && MathUtils.getDistance(ship.getLocation(), target.getLocation()) <= SYSTEM_RANGE) {
                ship.useSystem();
            }
        }
    }

    private boolean targetAlreadyAffected(ShipAPI target) {
        Object key = Global.getCombatEngine().getCustomData().get(loa_shield_destabilizer_system.AI_NOTE_STRING_KEY+target.getId());
        if (key instanceof Boolean && (boolean)key) {
            return true;
        } else {
            return false;
        }
    }

    //Checks if the system can be activated on the current target
    private boolean canBeUsedOnTarget(ShipAPI target) {
        return target != null && target != ship && target.getShield() != null && (target.getShield().getType().equals(ShieldAPI.ShieldType.OMNI) || target.getShield().getType().equals(ShieldAPI.ShieldType.FRONT));
    }

    //Shorthand for getting the longest (non-missile) weapon range on a ship
    private float getLongestWeaponRange(ShipAPI source) {
        //Go through all weapons, discard missiles, and return the highest range
        float maxRange = 0f;
        for (WeaponAPI wep : source.getAllWeapons()) {
            if (wep.getType() == WeaponAPI.WeaponType.MISSILE) {
                continue;
            }

            if (maxRange < wep.getRange()) {
                maxRange = wep.getRange();
            }
        }
        return maxRange;
    }
}
