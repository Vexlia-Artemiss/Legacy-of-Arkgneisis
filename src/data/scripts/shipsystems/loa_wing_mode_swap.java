package data.scripts.shipsystems;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;

import java.awt.*;

/**
 * Swaps between three "modes" for the ship, either defense, gunnery or speed
 * Animations are handled by a separate script on the deco weapon itself, but this script exposes variables for it to properly handle the animation
 *
 * Needs to run all the time, even when on cooldown (set "runScriptWhileIdle":true in system file)
 *
 * The system needs a token active time (or chargeup/chargedown time) which will be ignored for the purpose of stat changes
 *
 * @author Nicke535
 */
public class loa_wing_mode_swap extends BaseShipSystemScript {
    //Unique data key related to system animation: suffixed with ship ID when in use
    public static final String ANIM_KEY = "loa_wing_mode_swap_key";

    //Unique data key related to systems mode, for use by the AI: suffixed with ship ID when in use
    public static final String AI_KEY = "loa_wing_mode_swap_ai_key";

    //The sound that should be played when the shipsystem is activated
    public static final String ACTIVATION_SOUND = "loa_mode_switch";

    //The time it takes to complete "one transformation": at 2f, it takes 2 seconds to go from one mode to the next mode (animation-wise)
    //Note that the time might be slightly longer in total, since the player can swap modes "on the fly" while still animating, meaning it might play 1-1/2 animation or similar
    public static final float ANIMATION_TIME = 1f;


    //Stat changes when in defense mode
    public static final float DEF_ARMOR_DAMAGE_MULT = 0.25f;
    public static final float DEF_FLUX_DISSIPATION_MULT = 1.25f;

    //Visual jitter effect when in armor mode
    private static final float DEF_JITTER_INTENSITY = 0.2f; //This is usually simply 1f, not 100% sure about the details behind it
    private static final int DEF_JITTER_COPIES = 7;
    private static final float DEF_JITTER_RANGE = 30f;
    private static final Color DEF_JITTER_COLOR = new Color(255, 230, 125);


    //Stat changes when in gunnery mode
    public static final float GUN_RANGE_PERCENT_INCREASE = 100f;
    public static final float GUN_DAMAGE_PERCENT_INCREASE = 25f;


    //Stat changes when in speed mode
    public static final float SPE_MAX_SPEED_INCREASE = 65f; //Flat speed increase
    public static final float SPE_ACCEL_INCREASE_PERCENT = 200f; //Percentage acceleration increase
    public static final float SPE_DECEL_INCREASE_PERCENT = 200f; //Percentage deceleration increase

    //Visual engine changes when in speed mode
    public static final float SPE_ENGINE_WIDTH_MULT = 1.2f;
    public static final float SPE_ENGINE_LENGTH_MULT = 1.5f;


    //Internal variables
    private int currentMode = 0;
    private boolean runOnce = true;
    private float animationState = 0f; //For animations, this is the current "state" of the animation
    private boolean isAnimating = false;

    //Display which mode we are currently in on the info text bar
    @Override
    public String getInfoText(ShipSystemAPI system, ShipAPI ship) {
        if (!isAnimating) {
            if (currentMode == 0) {
                return "Defense Mode";
            } else if (currentMode == 1) {
                return "Gunnery Mode";
            } else {
                return "Speed Mode";
            }
        } else {
            return "Reconfiguring...";
        }
    }

    @Override
    public void apply(MutableShipStatsAPI stats, String id, State state, float effectLevel) {
        if (Global.getCombatEngine() == null) {
            return;
        }
        if (stats.getEntity() != null && stats.getEntity() instanceof ShipAPI) {
            ShipAPI ship = (ShipAPI)stats.getEntity();

            float amount = Global.getCombatEngine().getElapsedInLastFrame();
            if (Global.getCombatEngine().isPaused()) {
                amount = 0f;
            }

            //Determine if we are currently animating or not
            if (animationState > ((float)currentMode)
                || animationState < ((float)currentMode)) {
                isAnimating = true;
            } else {
                isAnimating = false;
            }

            //Check if we are swapping which mode we're currently using
            if (state != State.IDLE
                && state != State.COOLDOWN) {
                if (runOnce) {
                    runOnce = false;
                    if (currentMode >= 2) {
                        currentMode = 0;
                    } else {
                        currentMode++;
                    }

                    //When we activate the system from a "standby" position, we play our activation sound
                    if (!isAnimating) {
                        Global.getSoundPlayer().playSound(ACTIVATION_SOUND, 1f, 1f, ship.getLocation(), ship.getVelocity());
                    }
                }
            } else {
                runOnce = true;
            }

            //Animates the system towards the mode it is currently in
            //We can animate both forward and backwards, depending on what is closest
            float animationAmount = amount / ANIMATION_TIME;
            //Initial check: are we close enough to immediately jump to the right animation state?
            if (Math.abs(currentMode-animationState) < animationAmount
                    || Math.abs(currentMode-(animationState-3f)) < animationAmount
                    || Math.abs(currentMode-(animationState+3f)) < animationAmount) {
                animationState = currentMode;
            } else {
                if (currentMode == 0) {
                    //Animating towards 0 or 3
                    if (animationState <= 1.5f) {
                        animationState -= animationAmount;
                    } else {
                        animationState += animationAmount;
                    }
                    if (animationState <= 0f || animationState >= 3f) {
                        animationState = 0f;
                    }
                } else if (currentMode == 1) {
                    //Animating towards 1
                    if (animationState > 2.5f || animationState < 1f) {
                        animationState += animationAmount;
                        while (animationState > 3f) {
                            animationState -= 3f;
                        }
                    } else {
                        animationState -= Math.min(animationAmount, animationState-currentMode);
                    }
                } else if (currentMode == 2) {
                    //Animating towards 2
                    if (animationState < 0.5f || animationState > 2f) {
                        animationState -= animationAmount;
                        while (animationState < 0f) {
                            animationState += 3f;
                        }
                    } else {
                        animationState += Math.min(animationAmount, currentMode-animationState);
                    }
                }
            }

            //Don't apply any bonuses if we are animating
            if (isAnimating) {
                ship.getMutableStats().getArmorDamageTakenMult().unmodify(id);
                ship.getMutableStats().getHullDamageTakenMult().unmodify(id);
                ship.getMutableStats().getEmpDamageTakenMult().unmodify(id);
                ship.getMutableStats().getFluxDissipation().unmodify(id);
                ship.getMutableStats().getBallisticWeaponRangeBonus().unmodify(id);
                ship.getMutableStats().getEnergyWeaponRangeBonus().unmodify(id);
                ship.getMutableStats().getBallisticWeaponDamageMult().unmodify(id);
                ship.getMutableStats().getEnergyWeaponDamageMult().unmodify(id);
                ship.getMutableStats().getMissileWeaponDamageMult().unmodify(id);
                ship.getMutableStats().getMaxSpeed().unmodify(id);
                ship.getMutableStats().getAcceleration().unmodify(id);
                ship.getMutableStats().getDeceleration().unmodify(id);

                //This part should technically be self-cleaning, but I manually clean it anyhow: reverse the defense mode jitter
                ship.setJitterUnder(id, new Color(0, 0, 0, 0), 0f, 0, 0f);

                //Reset the thruster size changes made by Speed Mode
                ship.getEngineController().extendFlame(this, 1f, 1f, 1f);
            } else {
                if (currentMode == 0) {
                    // -- Defensive mode bonuses
                    ship.getMutableStats().getArmorDamageTakenMult().modifyMult(id, DEF_ARMOR_DAMAGE_MULT);
                    ship.getMutableStats().getHullDamageTakenMult().modifyMult(id, DEF_ARMOR_DAMAGE_MULT);
                    ship.getMutableStats().getEmpDamageTakenMult().modifyMult(id, 0.1f);
                    ship.getMutableStats().getFluxDissipation().modifyMult(id, DEF_FLUX_DISSIPATION_MULT);

                    // Defensive mode also has a weak "damper field" effect
                    ship.setJitterUnder(id, DEF_JITTER_COLOR, DEF_JITTER_INTENSITY, DEF_JITTER_COPIES, DEF_JITTER_RANGE);
                } else if (currentMode == 1) {
                    // -- Gunnery mode bonuses
                    ship.getMutableStats().getBallisticWeaponRangeBonus().modifyPercent(id, GUN_RANGE_PERCENT_INCREASE);
                    ship.getMutableStats().getEnergyWeaponRangeBonus().modifyPercent(id, GUN_RANGE_PERCENT_INCREASE);
                    ship.getMutableStats().getBallisticWeaponDamageMult().modifyPercent(id, GUN_DAMAGE_PERCENT_INCREASE);
                    ship.getMutableStats().getEnergyWeaponDamageMult().modifyPercent(id, GUN_DAMAGE_PERCENT_INCREASE);
                    ship.getMutableStats().getMissileWeaponDamageMult().modifyPercent(id, GUN_DAMAGE_PERCENT_INCREASE);
                } else {
                    // -- Speed mode bonuses
                    ship.getMutableStats().getMaxSpeed().modifyFlat(id, SPE_MAX_SPEED_INCREASE);
                    ship.getMutableStats().getAcceleration().modifyPercent(id, SPE_ACCEL_INCREASE_PERCENT);
                    ship.getMutableStats().getDeceleration().modifyPercent(id, SPE_DECEL_INCREASE_PERCENT);

                    // Speed mode also has different thruster size
                    ship.getEngineController().extendFlame(this.getClass().getName(),
                            1f+((SPE_ENGINE_LENGTH_MULT-1f)),
                            1f+((SPE_ENGINE_WIDTH_MULT-1f)),
                            1f+((SPE_ENGINE_WIDTH_MULT-1f)));
                }
            }

            //Finally, always register the current animation state and mode so our other scripts can properly animate and handle AI
            Global.getCombatEngine().getCustomData().put(ANIM_KEY + ship.getId(), animationState);
            Global.getCombatEngine().getCustomData().put(AI_KEY + ship.getId(), currentMode);
        }
    }

    public StatusData getStatusData(int index, State state, float effectLevel) {
        //Only count as being in a mode when not actively being animated
        if (!isAnimating) {
            if (currentMode == 0) {
                //Defense mode
                if (index == 0) {
                    return new StatusData("" + (int)((DEF_ARMOR_DAMAGE_MULT - 1f) * 100f) + "% less armor damage taken", false);
                } else if (index == 1) {
                    return new StatusData("" + (int)((DEF_FLUX_DISSIPATION_MULT - 1f) * 100f) + "% increased dissipation", false);
                }
            } else if (currentMode == 1) {
                //Gunnery mode
                if (index == 0) {
                    return new StatusData("" + (int)(GUN_RANGE_PERCENT_INCREASE) + "% longer range", false);
                } else if (index == 1) {
                    return new StatusData("" + (int)(GUN_DAMAGE_PERCENT_INCREASE) + "% higher damage", false);
                }
            } else if (currentMode == 2) {
                //Speed mode
                if (index == 0) {
                    return new StatusData("Max speed increased by " + (int)(SPE_MAX_SPEED_INCREASE) + "", false);
                } else if (index == 1) {
                    return new StatusData("Acceleration increased by " + (int)(SPE_ACCEL_INCREASE_PERCENT) + "%", false);
                } else if (index == 2) {
                    return new StatusData("Deceleration increased by " + (int)(SPE_DECEL_INCREASE_PERCENT) + "%", false);
                }
            }
        } else {
            if (index == 0) {
                return new StatusData("Reconfiguring...", true);
            }
        }
        return null;
    }
}