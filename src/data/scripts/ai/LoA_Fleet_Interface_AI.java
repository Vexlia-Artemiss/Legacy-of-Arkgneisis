package data.scripts.ai;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import data.scripts.shipsystems.loa_fleet_interface;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * AI for the Fleet Interface system
 *
 * @author Nicke535
 */
public class LoA_Fleet_Interface_AI implements ShipSystemAIScript {
    //Debug mode : when turned on, will print extra info the AI is considering (if any)
    //Currently does nothing, due to simplicity
    private static final boolean DEBUG_MODE = false;

    //Whether we look at fighters when deciding to activate the AI. I recommend keeping this off, since it
    //increases memory use a lot and fighters don't tend to warrant a system activation anyhow
    private static final boolean CARES_ABOUT_FIGHTERS = false;

    //The furthest range we consider an enemy to have. If an enemy has longer range than this, we treat them as having this range
    //This helps make strange "strategic" weapons less likely to trigger our system constantly
    private static final float MAX_ENEMY_RANGE = 2500f;

    //How much "fuzziness" we add to range checking. At 1.1f, we check at 10% further than our actual range (110%) to check for engagement
    private static final float RANGE_FUZZY_FACTOR = 1.1f;

    //How often we check for AI conditions (min, max).
    private final IntervalUtil tracker = new IntervalUtil(0.55f, 1.05f);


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
        //Return if we're dead or paused
        if (!ship.isAlive() || engine.isPaused()) {
            return;
        }

        //If the system can't be used right now, don't run
        if (system.getState() != ShipSystemAPI.SystemState.IDLE
            || system.isOutOfAmmo()) {
            return;
        }

        //Only run on our interval
        tracker.advance(amount);
        if (tracker.intervalElapsed()) {
            //Get all friendlies within the system range, and check if they have enemies in range of their/their enemies weapons (or nearly in range)
            for (ShipAPI friendly : CombatUtils.getShipsWithinRange(ship.getLocation(), loa_fleet_interface.BUFF_RANGE)) {
                if (friendly == ship) {
                    continue; //Ignore ourselves
                }
                if (!CARES_ABOUT_FIGHTERS
                        && friendly.getHullSize().equals(ShipAPI.HullSize.FIGHTER)) {
                    continue; //Ignore fighters if that option is set
                }
                if (friendly.getOwner() != ship.getOwner()
                        || !friendly.isAlive()) {
                    continue; //Dead ships and enemies don't count
                }
                if ((friendly.isAlly() && !ship.isAlly())
                        || (!friendly.isAlly() && ship.isAlly())) {
                    continue; //Only check our own fleet, not our ally's
                }

                //Check for enemies in weapon range
                for (ShipAPI potEnemy : CombatUtils.getShipsWithinRange(friendly.getLocation(), getLongestWeaponRange(friendly)*RANGE_FUZZY_FACTOR)) {
                    if (!CARES_ABOUT_FIGHTERS
                            && potEnemy.getHullSize().equals(ShipAPI.HullSize.FIGHTER)) {
                        continue;
                    }

                    if (potEnemy.getOwner() != friendly.getOwner()
                            && potEnemy.isAlive()) {
                        //We've found a target! Enable system and stop checking
                        ship.useSystem();
                        return;
                    }
                }

                //Check for enemies that WE are in the weapon range of
                for (ShipAPI potEnemy : CombatUtils.getShipsWithinRange(friendly.getLocation(), MAX_ENEMY_RANGE)) {
                    if (!CARES_ABOUT_FIGHTERS
                            && potEnemy.getHullSize().equals(ShipAPI.HullSize.FIGHTER)) {
                        continue;
                    }

                    if (potEnemy.getOwner() != friendly.getOwner()
                            && potEnemy.isAlive()) {
                        //This could be a target: just check the distance, and if close enough, we trigger our system and end the checks
                        if (MathUtils.getDistance(friendly.getLocation(), potEnemy.getLocation()) < getLongestWeaponRange(potEnemy)*RANGE_FUZZY_FACTOR) {
                            ship.useSystem();
                            return;
                        }
                    }
                }
            }
        }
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
