package data.scripts.ai;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.util.IntervalUtil;
import data.scripts.shipsystems.loa_fighter_loadout_swapper;
import data.scripts.shipsystems.loa_fighter_loadout_swapper.SystemMode;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Simple AI for the Fighter Loadout Swapper
 * @author Nicke535
 */
public class loa_fighter_loadout_swapper_ai implements ShipSystemAIScript {
    //Is our debug mode on?
    private static final boolean DEBUG_MODE = false;

    //The "scores" for different PD weapon sizes
    private static final Map<WeaponAPI.WeaponSize, Integer> PD_SCORE_TABLE = new HashMap<>();
    static {
        PD_SCORE_TABLE.put(WeaponAPI.WeaponSize.SMALL, 1);
        PD_SCORE_TABLE.put(WeaponAPI.WeaponSize.MEDIUM, 2);
        PD_SCORE_TABLE.put(WeaponAPI.WeaponSize.LARGE, 4);
    }

    //The threshold PD score before we swap to Defensive mode to keep our fighters alive
    private static final int PD_SCORE_THRESHOLD = 12;

    //How low our replacement rate must drop before we swap to defensive mode (0.4f = 40%)
    private static final float REPLACEMENT_RATE_ACTIVATE = 0.6f;

    //How high we must get our replacement rate after swapping to defensive mode before we go back to offensive mode
    private static final float REPLACEMENT_RATE_DEACTIVATE = 0.8f;

    //The interval tracker that determines how often the AI runs
    private final IntervalUtil tracker = new IntervalUtil(0.21f, 0.24f);


    //In-script variables
    private ShipSystemAPI system;
    private ShipAPI ship;
    private boolean replacementHasBeenLow = false;

    @Override
    public void init(ShipAPI ship, ShipSystemAPI system, ShipwideAIFlags flags, CombatEngineAPI engine) {
        this.ship = ship;
        this.system = system;
    }

    @Override
    public void advance(float amount, Vector2f missileDangerDir, Vector2f collisionDangerDir, ShipAPI target) {
        //Are we overloading or venting? Do nothing, we can't use the system
        if (ship.getFluxTracker().isOverloadedOrVenting()) {
            return;
        }

        //Also do nothing if we can't even activate the system (that is, it's not off cooldown)
        if (system.getState() != ShipSystemAPI.SystemState.IDLE) {
            return;
        }

        tracker.advance(amount);

        //Once the interval has elapsed...
        if (tracker.intervalElapsed()) {
            //We default to offensive mode
            SystemMode mode = SystemMode.OFFENSE;

            //If our fighter replacement rate is low, we want to be in defensive mode to hopefully restore it somewhat
            if (ship.getSharedFighterReplacementRate() < REPLACEMENT_RATE_ACTIVATE
                || ship.getSharedFighterReplacementRate() < REPLACEMENT_RATE_DEACTIVATE && replacementHasBeenLow) {
                replacementHasBeenLow = true;
                mode = SystemMode.DEFENSE;
                if (DEBUG_MODE) {
                    Global.getCombatEngine().addFloatingText(ship.getLocation(), "Defense Mode - Low Replacement Rate", 15f, Color.blue, ship, 0f, 2f);
                }
            } else {
                replacementHasBeenLow = false;
            }

            //If we still haven't decided to be defensive, check the current target and see if it has excessive PD
            if (mode == SystemMode.OFFENSE && target != null) {
                int pdScore = 0;
                for (WeaponAPI wep : target.getAllWeapons()) {
                    if (wep.hasAIHint(WeaponAPI.AIHints.ANTI_FTR) || wep.hasAIHint(WeaponAPI.AIHints.PD)) {
                        pdScore += PD_SCORE_TABLE.get(wep.getSize());
                    }
                }
                if (pdScore >= PD_SCORE_THRESHOLD) {
                    mode = SystemMode.DEFENSE;
                    if (DEBUG_MODE) {
                        Global.getCombatEngine().addFloatingText(ship.getLocation(), "Defense Mode - Excessive PD [Score +"+pdScore+"]", 15f, Color.blue, ship, 0f, 2f);
                    }
                }
            }

            //Actually swap to our desired mode
            setToMode(mode);
        }
    }

    private void activateSystem() {
        if (!system.isOn()) {
            ship.useSystem();
        }
    }

    private void setToMode(SystemMode mode) {
        if (loa_fighter_loadout_swapper.getCurrentSystemMode(ship) != mode) {
            activateSystem();
        }
    }
}
