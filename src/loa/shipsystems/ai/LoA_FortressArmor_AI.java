package loa.shipsystems.ai;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.LinkedList;
import java.util.List;

/**
 * Let's see if this works out...
 * @author Nicke535
 */
public class LoA_FortressArmor_AI implements ShipSystemAIScript {
    //Is our debug mode on?
    private static final boolean DEBUG_MODE = false;

    //Once our hardflux reaches HARDFLUX_TURNOFF_LIMIT, we are not allowed to turn on the system until it reaches the HARDFLUX_TURNON_LIMIT...
    //...UNLESS we detect incoming high damage against our armor, that our shield is too slow to block. In that case, we're allowed to do it once it reaches HARDFLUX_TURNON_DANGER_LIMIT
    private static final float HARDFLUX_TURNOFF_LIMIT = 0.95f;
    private static final float HARDFLUX_TURNON_DANGER_LIMIT = 0.85f;
    private static final float HARDFLUX_TURNON_LIMIT = 0.6f;

    //The minimum incoming shield damage and maximum incoming armor damage we will accept for the system to activate
    //      Set the maximum incoming armor damage extremely high to ignore it (something like 999999999f)
    private static final float SHIELD_DAMAGE_THRESHOLD = 1500f;
    private static final float ARMOR_MAX_DAMAGE_THRESHOLD = 3000f;

    //How much "unblockable" armor damage do we need to have incoming before activating the system?
    //      "unblockable" damage is any damage which would miss our shield [and hit our armor] regardless of if our system is on or off
    private static final float UNBLOCKABLE_ARMOR_DAMAGE_THRESHOLD = 1500f;

    //The range at which we detect enemy incoming projectiles
    private static final float PROJECTILE_DETECTION_RANGE = 1000f;

    //How long into the "future" we look to determine if a projectile is on a collision course with us
    //  Keep relatively low, values above a couple of seconds will be wildly inaccurate since we will be moving around with the ship
    private static final float PROJECTILE_PREDICTION_TIME = 2f;

    //The interval tracker that determines how often the AI runs
    private final IntervalUtil tracker = new IntervalUtil(0.21f, 0.24f);

    //In-script variables
    private ShipSystemAPI system;
    private ShipAPI ship;
    private boolean hasBeenAtHighHardflux = false;
    private boolean preventedFromDangerActivation = false;

    @Override
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
    }

    @Override
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        if (Global.getCombatEngine().isPaused()) {
            return;
        }

        //We don't check AI in the cooldown stage, since we can't activate it!
        if (system.getState().equals(ShipSystemAPI.SystemState.COOLDOWN)) {
            return;
        }
        tracker.advance(amount);

        if (tracker.intervalElapsed()) {
            //Check the flux situation first: if we're too high, we can't activate at all
            if ((hasBeenAtHighHardflux && ship.getFluxTracker().getHardFlux()/ship.getFluxTracker().getMaxFlux() > HARDFLUX_TURNON_LIMIT)
                || ship.getFluxTracker().getHardFlux()/ship.getFluxTracker().getMaxFlux() > HARDFLUX_TURNOFF_LIMIT) {
                hasBeenAtHighHardflux = true;
                if (ship.getFluxTracker().getHardFlux()/ship.getFluxTracker().getMaxFlux() > HARDFLUX_TURNON_DANGER_LIMIT) {
                    preventedFromDangerActivation = true;
                } else {
                    preventedFromDangerActivation = false;
                }
            } else {
                hasBeenAtHighHardflux = false;
                preventedFromDangerActivation = false;
            }

            if (hasBeenAtHighHardflux && preventedFromDangerActivation) {
                deactivateSystem();
                if (DEBUG_MODE) {
                    Global.getCombatEngine().addFloatingText(ship.getLocation(), "Flux situation too risky: deactivate", 25f, Color.MAGENTA, ship, 0f, 0.2f);
                }
                return;
            }

            //Quickly determine if our shield could even theoretically block anything, and some of its properties
            float extraBlockDistance = 0f; //For omni shields, we count the shield as having a slightly larger angle since it can turn
            float lowestShieldAngle = 0f; //To simplify "within arc" logic later
            float highestShieldAngle = 0f;
            boolean shieldCouldBlock = true;
            if (ship.getShield() == null || ship.getShield().getType().equals(ShieldAPI.ShieldType.NONE) || ship.getShield().getType().equals(ShieldAPI.ShieldType.PHASE)
                || ship.getShield().isOff()) {
                shieldCouldBlock = false;
            } else if (ship.getShield().getType().equals(ShieldAPI.ShieldType.OMNI)) {
                extraBlockDistance += 10f;
            }
            if (shieldCouldBlock) {
                lowestShieldAngle = ship.getShield().getFacing() - (ship.getShield().getActiveArc()/2f) - extraBlockDistance;
                highestShieldAngle = ship.getShield().getFacing() + (ship.getShield().getActiveArc()/2f) + extraBlockDistance;
            }

            //Calculate incoming armor and shield damage
            List<DamagingProjectileAPI> incomingProjs = getIncomingProjectiles();
            float totalIncomingShieldDamage = 0f;
            float totalIncomingArmorDamage = 0f;
            float unblockableIncomingArmorDamage = 0f;
            for (DamagingProjectileAPI incomingProj : incomingProjs) {
                float shieldDamageThisProj = incomingProj.getDamageAmount()*incomingProj.getDamageType().getShieldMult();
                totalIncomingShieldDamage += shieldDamageThisProj;
                float armorDamageThisProj = incomingProj.getDamageAmount()*incomingProj.getDamageType().getArmorMult();
                totalIncomingArmorDamage += armorDamageThisProj;

                //Check: does this projectile impact the shield or not? If not, we count it as unblockable armor damage
                if (!shieldCouldBlock) {
                    unblockableIncomingArmorDamage += armorDamageThisProj;
                } else {
                    //Check if the projectile is within the arc of our shield (plus bonus arc)
                    //This is meant to be a cheap check, so we predict based on incoming direction rather than "true" directionality. It's correct like 95% of the time anyhow
                    float incomingAngle = VectorUtils.getAngle(ship.getShield().getLocation(), incomingProj.getLocation());
                    while (incomingAngle < lowestShieldAngle) {
                        incomingAngle += 360f;
                    }
                    while (incomingAngle > highestShieldAngle) {
                        incomingAngle -= 360f;
                    }
                    if (incomingAngle < lowestShieldAngle || incomingAngle > highestShieldAngle) {
                        unblockableIncomingArmorDamage += armorDamageThisProj;
                    }
                }
            }
            //For handling beams: here, we count "hitting" beams, rather than incoming ones, but otherwise use the same logic
            for (BeamAPI beam : Global.getCombatEngine().getBeams()) {
                if (beam.getDamageTarget() == ship) {
                    float dps = beam.getWeapon().getDamage().computeDamageDealt(1f);
                    float shieldDamageThisBeam = dps*beam.getDamage().getType().getShieldMult();
                    totalIncomingShieldDamage += shieldDamageThisBeam;
                    float armorDamageThisBeam = dps*beam.getDamage().getType().getArmorMult();
                    totalIncomingArmorDamage += armorDamageThisBeam;

                    Vector2f hitLoc = beam.getTo();
                    float incomingAngle = VectorUtils.getAngle(ship.getShield().getLocation(), hitLoc);
                    while (incomingAngle < lowestShieldAngle) {
                        incomingAngle += 360f;
                    }
                    while (incomingAngle > highestShieldAngle) {
                        incomingAngle -= 360f;
                    }
                    if (incomingAngle < lowestShieldAngle || incomingAngle > highestShieldAngle) {
                        unblockableIncomingArmorDamage += armorDamageThisBeam;
                        if (DEBUG_MODE) {
                            Global.getCombatEngine().addFloatingText(ship.getLocation(), "Beam hitting armor for "+armorDamageThisBeam+" DPS", 25f, Color.RED, ship, 0f, 0.2f);
                        }
                    } else if (DEBUG_MODE) {
                        Global.getCombatEngine().addFloatingText(ship.getLocation(), "Beam hitting shield for "+shieldDamageThisBeam+" DPS", 25f, Color.BLUE, ship, 0f, 0.2f);
                    }
                }
            }

            if (!hasBeenAtHighHardflux
                    && (totalIncomingShieldDamage >= SHIELD_DAMAGE_THRESHOLD && totalIncomingArmorDamage < ARMOR_MAX_DAMAGE_THRESHOLD)) {
                if (DEBUG_MODE) {
                    Global.getCombatEngine().addFloatingText(ship.getLocation(), "High incoming shield damage; trigger system", 25f, Color.BLUE, ship, 0f, 0.2f);
                }
                activateSystem();
            } else if (!preventedFromDangerActivation && unblockableIncomingArmorDamage >= UNBLOCKABLE_ARMOR_DAMAGE_THRESHOLD) {
                if (DEBUG_MODE) {
                    Global.getCombatEngine().addFloatingText(ship.getLocation(), "High incoming unblockable armor damage; trigger system", 25f, Color.RED, ship, 0f, 0.2f);
                }
                activateSystem();
            } else {
                deactivateSystem();
            }
        }
    }

    //Gets all the incoming projectiles against the ship
    private List<DamagingProjectileAPI> getIncomingProjectiles() {
        List<DamagingProjectileAPI> initialList = CombatUtils.getProjectilesWithinRange(ship.getLocation(), PROJECTILE_DETECTION_RANGE);
        initialList.addAll(CombatUtils.getMissilesWithinRange(ship.getLocation(), PROJECTILE_DETECTION_RANGE));
        List<DamagingProjectileAPI> returnList = new LinkedList<>();
        for (DamagingProjectileAPI proj : initialList) {
            //Ignore non-colliding projectiles
            if (proj.getCollisionClass().equals(CollisionClass.NONE)) {
                continue;
            }

            //And our own projectiles
            if (proj.getSource() == ship) {
                continue;
            }

            //And any allied projectiles with no FF
            if (proj.getOwner() == ship.getOwner() &&
                    (proj.getCollisionClass().equals(CollisionClass.MISSILE_NO_FF)
                    || proj.getCollisionClass().equals(CollisionClass.PROJECTILE_NO_FF)
                    || proj.getCollisionClass().equals(CollisionClass.HITS_SHIPS_ONLY_NO_FF)
                    || proj.getCollisionClass().equals(CollisionClass.PROJECTILE_FIGHTER)
                    || proj.getCollisionClass().equals(CollisionClass.RAY_FIGHTER))) {
                continue;
            }

            //Lastly, predict the projectile's collision: if it would hit us (or at least our collision circle, no need to be more precise), add it
            Vector2f projDestination = MathUtils.getPoint(proj.getLocation(),
                                                    proj.getVelocity().length()*PROJECTILE_PREDICTION_TIME,
                                                            VectorUtils.getAngle(new Vector2f(0f, 0f), proj.getVelocity()));
            if (CollisionUtils.getCollides(proj.getLocation(), projDestination, ship.getLocation(), ship.getCollisionRadius())) {
                returnList.add(proj);
            }
        }

        return returnList;
    }

    //Shorthand for getting the longest weapon range on a ship
    //  Ignores missiles, since LRMs are a thing
    private float getLongestWeaponRange (ShipAPI source) {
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

    private void activateSystem() {
        if (!system.isOn()) {
            ship.useSystem();
        }
    }

    private void deactivateSystem() {
        if (system.isOn()) {
            ship.useSystem();
        }
    }
}
