package data.scripts.ai;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import com.fs.starfarer.api.util.Misc;
import data.scripts.shipsystems.loa_wing_mode_swap;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.AIUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

import java.util.List;

/**
 * Handles the AI for the loa_aoeSpewerStats script and its related system
 * @author Nicke535
 */
public class loa_wing_mode_swap_ai implements ShipSystemAIScript {
    //Memory note:
    // - Mode 0: Defense
    // - Mode 1: Range
    // - Mode 2: Speed

    //How often we check for AI conditions (min, max). Keep relatively low
    //  Note that the system WILL be used more rapidly than this, but only to swap to a mode that the AI has already decided to use
    private final IntervalUtil tracker = new IntervalUtil(0.3f, 0.45f);

    //How far away can we detect enemies, at most? Applies to both defensive mode and range mode
    //  Basically, this makes us treat all weapons with more range than this as having this range instead
    private static final float MAX_ENEMY_DETECT_RANGE = 3000f;

    //How high does our flux need to be to swap to defense mode?
    private static final float DANGEROUS_FLUX_LEVEL = 0.85f;

    //How low does our flux need to be to swap back out of defense mode, after reaching critical flux?
    private static final float SAFE_FLUX_LEVEL = 0.6f;

    //How long can we stay "panicked" from high flux before we decide to try running instead of defensive mode?
    //This is only on average: it may be shorter or longer between each time depending on how often we check AI conditions
    private static final float MAX_ALLOWED_FLUX_PANIC_TIME = 6f;

    //How far away will we look to detect incoming projectiles?
    //Remember that we assume guided missiles are capable of hitting us regardless of tracking, so if this is massive the damage detected will be very high
    private static final float MAX_PROJECTILE_DETECT_RANGE = 700f;

    //How many seconds ahead in time will we look for incoming projectiles? This only applies to unguided projectiles
    //  -- This is sorta tricky to configure:
    //   --- If this is too low, we don't see projectiles until it's too late to swap mode
    //   --- If this is too high, the collision prediction starts being incorrect and detect things we could easily dodge
    private static final float PROJECTILE_PREDICTION_TIME = 1.2f;


    //Internal variables
    private ShipSystemAPI system;
    private ShipAPI ship;
    private int desiredMode = 2;
    private float fluxPanicTime = 0f;

    @Override
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
    }

    @Override
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        tracker.advance(amount);

        //Even without our interval elapsing, we can still check whether we need to use the system to change mode (we might have toggled once when we wanted to move 2 modes forward)
        Object key = Global.getCombatEngine().getCustomData().get(loa_wing_mode_swap.AI_KEY + ship.getId());
        if (!(key instanceof Integer)) {
            return; // Should only happen if the shipsystem has not run for some reason: we can't do anything without this info, so just return
        }
        int currentMode = (Integer)key;
        if (currentMode != desiredMode
                && system.getState() == ShipSystemAPI.SystemState.IDLE) {
            ship.useSystem();
        }

        //Also check animation state: this is important for determining if we have our range bonus yet or not
        Object animkey = Global.getCombatEngine().getCustomData().get(loa_wing_mode_swap.ANIM_KEY + ship.getId());
        if (!(animkey instanceof Float)) {
            return; // Should only happen if the shipsystem has not run for some reason: we should not run in this case, so just return
        }
        boolean hasFullySwapped = (currentMode == (float)animkey);

        //Wait for interval elapse before doing a condition check
        if (tracker.intervalElapsed()) {
            //Do we have an enemy target? If we do, double-check our shortest ranges and see if we can be classified as "in brawling range"
            boolean inBrawlRange = false;
            if (target != null
                && target.getOwner() != ship.getOwner()) {
                //We have to adjust for the range bonus we may already have when determining brawl mode
                float existingRangeBonus = 0f;
                if (currentMode == 1 && hasFullySwapped) {
                    existingRangeBonus = loa_wing_mode_swap.GUN_RANGE_PERCENT_INCREASE;
                }
                float minimumWepRange = getShortestWeaponRange(ship, -existingRangeBonus);
                if (MathUtils.getDistance(target, ship) <= minimumWepRange) {
                    inBrawlRange = true;
                }
            }

            //Are we backing off? If we are, then we know we won't be in range mode
            boolean backingOff = false;
            if (ship.getAIFlags().hasFlag(ShipwideAIFlags.AIFlags.RUN_QUICKLY)) {
                backingOff = true;
            }

            //Gets all enemies nearby, and see if they can reach us. If any can, we are in enemy range
            boolean inEnemyRange = false;
            List<ShipAPI> allEnemiesInRange = AIUtils.getNearbyEnemies(ship, MAX_ENEMY_DETECT_RANGE);
            for (ShipAPI enemy : allEnemiesInRange) {
                //Ignore enemies that are at extreme flux or overloaded
                if (enemy.getFluxTracker().isOverloaded() || enemy.getFluxTracker().getFluxLevel() > DANGEROUS_FLUX_LEVEL) {
                    continue;
                }
                if (MathUtils.getDistance(enemy, ship) <= getLongestWeaponRange(enemy, 1f)) {
                    inEnemyRange = true;
                    break;
                }
            }

            //If we aren't backing off, we can check if we can get more weapons in range of an enemy by activating range mode (if backing off, range mode is blocked)
            boolean canIncreaseDamageWithMoreRange = false;
            if (!backingOff) {
                //If we are currently active with the range increase, we'll have to invert the range modification (reduce when de-activating, instead of increase when activating)
                float rangeModActive = loa_wing_mode_swap.GUN_RANGE_PERCENT_INCREASE;
                float rangeModInactive = 0;
                if (currentMode == 1 && hasFullySwapped) {
                    rangeModActive = 0;
                    rangeModInactive = -loa_wing_mode_swap.GUN_RANGE_PERCENT_INCREASE;
                }

                float maxRangeActive = getLongestWeaponRange(ship, rangeModActive);
                for (ShipAPI enemy : allEnemiesInRange) {
                    //Ignore all fighters: we don't swap systems to deal with them at range
                    if (enemy.getHullSize() == ShipAPI.HullSize.FIGHTER) {
                        continue;
                    }

                    //Ignore ships outside our longest possible weapon range: those just cost us extra calculations
                    if (MathUtils.getDistance(ship, enemy) < maxRangeActive) {
                        //Check: do we get more weapons in range by activating the system? In that case, register that fact, and end the checking
                        if (getWeaponsInRange(ship, enemy, rangeModActive) > getWeaponsInRange(ship, enemy, rangeModInactive)) {
                            canIncreaseDamageWithMoreRange = true;
                            break;
                        }
                    }
                }
            }

            // --- Checks our various conditions to see which mode fits best
            //High flux and in danger: defense mode
            if (inEnemyRange &&
                    ((ship.getFluxLevel() >= DANGEROUS_FLUX_LEVEL) || (fluxPanicTime > 0f && ship.getFluxLevel() >= SAFE_FLUX_LEVEL))) {
                fluxPanicTime += Misc.interpolate(tracker.getMinInterval(), tracker.getMaxInterval(), 0.5f);

                //If we've been panicking for a long time, we should most likely run: speed mode
                if (fluxPanicTime > MAX_ALLOWED_FLUX_PANIC_TIME) {
                    desiredMode = 2;
                    return;
                } else {
                    //Otherwise, we go defensive
                    desiredMode = 0;
                    return;
                }
            } else {
                fluxPanicTime = 0f;
            }

            //Very dangerous amount of shield damage incoming: defense mode
            float incomingShieldDamage = getIncomingShieldDamage(MAX_PROJECTILE_DETECT_RANGE, PROJECTILE_PREDICTION_TIME);
            if (incomingShieldDamage > 0f && incomingShieldDamage * ship.getShield().getFluxPerPointOfDamage() >= (ship.getMaxFlux()-ship.getCurrFlux())) {
                desiredMode = 0;
                return;
            }

            //Brawling mode: defense mode
            if (inBrawlRange) {
                desiredMode = 0;
                return;
            }

            //Backing off, and not in defense mode: change to speed mode
            if (backingOff) {
                desiredMode = 2;
                return;
            }

            //We can get more weapons in range by swapping to range mode: swap to range mode
            if (canIncreaseDamageWithMoreRange) {
                desiredMode = 1;
                return;
            }

            //Fallback: speed mode
            desiredMode = 2;
        }
    }

    //Shorthand for getting the longest (non-missile, non-PD) weapon range on a ship. Takes an additional modifier for an extra range percentage increase for the range mode calculation
    private float getLongestWeaponRange(ShipAPI source, float percentageRangeIncrease) {
        String tempId = Misc.genUID();

        //For checking with a longer/shorter range
        if (percentageRangeIncrease != 1f) {
            source.getMutableStats().getBallisticWeaponRangeBonus().modifyPercent(tempId, percentageRangeIncrease);
            source.getMutableStats().getEnergyWeaponRangeBonus().modifyPercent(tempId, percentageRangeIncrease);
        }

        //Go through all weapons, discard missiles and PD weapons, and return the highest range
        float maxRange = 0f;
        for (WeaponAPI wep : source.getAllWeapons()) {
            if (wep.getType() == WeaponAPI.WeaponType.MISSILE) {
                continue;
            }
            if (wep.hasAIHint(WeaponAPI.AIHints.PD) && !wep.hasAIHint(WeaponAPI.AIHints.PD_ALSO)) {
                continue; //PD_ALSO weapons are not JUST PD weapons, meaning it's probably best to care about them
            }

            if (maxRange < wep.getRange()) {
                maxRange = wep.getRange();
            }
        }

        //We need to reset our increased range directly after checking!
        if (percentageRangeIncrease != 1f) {
            source.getMutableStats().getBallisticWeaponRangeBonus().unmodify(tempId);
            source.getMutableStats().getEnergyWeaponRangeBonus().unmodify(tempId);
        }

        return maxRange;
    }

    //Shorthand for getting the shortest (non-missile, non-PD) weapon range on a ship. Takes an additional modifier for an extra range percentage increase for the range mode calculation
    private float getShortestWeaponRange(ShipAPI source, float percentageRangeIncrease) {
        String tempId = Misc.genUID();

        //For checking with a longer/shorter range
        if (percentageRangeIncrease != 1f) {
            source.getMutableStats().getBallisticWeaponRangeBonus().modifyPercent(tempId, percentageRangeIncrease);
            source.getMutableStats().getEnergyWeaponRangeBonus().modifyPercent(tempId, percentageRangeIncrease);
        }

        //Go through all weapons, discard missiles and PD weapons, and return the highest range
        float minRange = Float.MAX_VALUE;
        for (WeaponAPI wep : source.getAllWeapons()) {
            if (wep.getType() == WeaponAPI.WeaponType.MISSILE) {
                continue;
            }
            if (wep.hasAIHint(WeaponAPI.AIHints.PD) && !wep.hasAIHint(WeaponAPI.AIHints.PD_ALSO)) {
                continue; //PD_ALSO weapons are not JUST PD weapons, meaning it's probably best to care about them
            }

            if (minRange > wep.getRange()) {
                minRange = wep.getRange();
            }
        }

        //We need to reset our increased range directly after checking!
        if (percentageRangeIncrease != 1f) {
            source.getMutableStats().getBallisticWeaponRangeBonus().unmodify(tempId);
            source.getMutableStats().getEnergyWeaponRangeBonus().unmodify(tempId);
        }

        return minRange;
    }

    //Shorthand for getting the amount of (non-missile, non-PD) weapons in range of a target, on a ship.
    //Takes an additional modifier for an extra range percentage increase for the range mode calculation
    private int getWeaponsInRange(ShipAPI source, ShipAPI target, float percentageRangeIncrease) {
        String tempId = Misc.genUID();

        //For checking with a longer/shorter range
        if (percentageRangeIncrease != 1f) {
            source.getMutableStats().getBallisticWeaponRangeBonus().modifyPercent(tempId, percentageRangeIncrease);
            source.getMutableStats().getEnergyWeaponRangeBonus().modifyPercent(tempId, percentageRangeIncrease);
        }

        //Go through all weapons, discard missiles and PD weapons, and return how many are in range
        int counter = 0;
        for (WeaponAPI wep : source.getAllWeapons()) {
            if (wep.getType() == WeaponAPI.WeaponType.MISSILE) {
                continue;
            }
            if (wep.hasAIHint(WeaponAPI.AIHints.PD) && !wep.hasAIHint(WeaponAPI.AIHints.PD_ALSO)) {
                continue; //PD_ALSO weapons are not JUST PD weapons, meaning it's probably best to care about them
            }

            if (MathUtils.getDistance(target, wep.getLocation()) < wep.getRange()) {
                counter++;
            }
        }

        //We need to reset our increased range directly after checking!
        if (percentageRangeIncrease != 1f) {
            source.getMutableStats().getBallisticWeaponRangeBonus().unmodify(tempId);
            source.getMutableStats().getEnergyWeaponRangeBonus().unmodify(tempId);
        }

        return counter;
    }


    //Utility function for getting how much shield damage is about to hit us
    private float getIncomingShieldDamage (float radiusToCheck, float durationToCheck) {
        //If we don't have a shield, always return nothing
        if (ship.getShield() == null || ship.getShield().getType().equals(ShieldAPI.ShieldType.NONE)) {
            return 0f;
        }

        //First check all "dumb" projectiles...
        float totalDamage = 0f;
        for (DamagingProjectileAPI proj : CombatUtils.getProjectilesWithinRange(ship.getLocation(), radiusToCheck)) {
            //Ignore friendlies
            if (proj.getOwner() == ship.getOwner()) {
                continue;
            }

            //Calculate the velocity vector of the projectile some time in the future, and check if this projectile would feasibly collide with us at that point
            Vector2f projDest = Vector2f.add((Vector2f)(new Vector2f(proj.getVelocity()).scale(durationToCheck)), proj.getLocation(), new Vector2f(0f, 0f));
            if (!CollisionUtils.getCollides(proj.getLocation(), projDest, ship.getShield().getLocation(), ship.getShield().getRadius())) {
                //If it doesn't collide, ignore it
                continue;
            }

            //If it's passed all checks, we add its damage (with consideration for damage type) to our counter
            totalDamage += proj.getDamageAmount() * proj.getDamageType().getShieldMult();
        }

        //...then check missiles
        for (MissileAPI msl : CombatUtils.getMissilesWithinRange(ship.getLocation(), radiusToCheck)) {
            //Ignore friendlies
            if (msl.getOwner() == ship.getOwner()) {
                continue;
            }

            //Non-guided missiles use the same threat calculation vector as projectiles, while guided ones are assumed to
            //always be capable of hitting. They *might* miss, but this is a risky assumption
            if (!msl.isGuided()) {
                Vector2f projDest = Vector2f.add((Vector2f)(new Vector2f(msl.getVelocity()).scale(durationToCheck)), msl.getLocation(), new Vector2f(0f, 0f));
                if (CollisionUtils.getCollides(msl.getLocation(), projDest, ship.getShield().getLocation(), ship.getShield().getRadius())) {
                    //If it doesn't collide, ignore it
                    continue;
                }
            }

            //If it's passed all checks, we add its damage (with consideration for damage type) to our counter
            totalDamage += msl.getDamageAmount() * msl.getDamageType().getShieldMult();
        }

        //If our total incoming damage is higher than our threshhold, we return true. Otherwise, we return false
        return totalDamage;
    }
}
