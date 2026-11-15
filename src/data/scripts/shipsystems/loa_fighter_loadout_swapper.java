package data.scripts.shipsystems;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;

import java.awt.*;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Swaps out buffs on launched fighters, calling the existing fighters back in the process
 * @author Nicke535
 */
public class loa_fighter_loadout_swapper extends BaseShipSystemScript {
    //Stats for the different modes
    private static final float OFFENSE_ROF_INCREASE_PERCENT = 50f;
    private static final float OFFENSE_FLUX_USE_DECREASE_PERCENT = -25f;
    private static final float OFFENSE_MAX_SPEED_INCREASE_PERCENT = 50f;
    private static final float DEFENSE_ARMOR_DAMAGE_TAKEN_MULT = 0.75f;
    private static final float DEFENSE_SHIELD_DAMAGE_TAKEN_MULT = 0.5f;

    //Visual config for the modes
    private static final float OFFENSE_GLOW_INTENSITY = 0.5f;
    private static final Color OFFENSE_GLOW_COLOR = new Color(255, 50, 50);
    private static final Color DEFENSE_JITTER_COLOR = new Color(100, 255, 191);
    private static final Color DEFENSE_JITTER_UNDER_COLOR = new Color(41, 210, 84);
    private static final float DEFENSE_JITTER_INTENSITY = 0.5f;
    private static final int DEFENSE_JITTER_COPIES = 1;
    private static final int DEFENSE_JITTER_UNDER_COPIES = 2;
    private static final float DEFENSE_JITTER_RANGE = 5f;

    //The different modes the system allows
    public enum SystemMode {
        OFFENSE,
        DEFENSE
    }

    //Internal variables
    private SystemMode mode = SystemMode.OFFENSE;
    private boolean runOnce = true;
    private Map<FighterWingAPI, Integer> calledBackCounts = new HashMap<>();

    //Always display the currently active loadout
    @Override
    public String getInfoText(ShipSystemAPI system, ShipAPI ship) {
        if (mode == SystemMode.OFFENSE) {
            return "Offense Loadout";
        } else if (mode == SystemMode.DEFENSE){
            return "Defense Loadout";
        } else {
            return "SOMETHING WENT WRONG";
        }
    }

    @Override
    public void apply(MutableShipStatsAPI stats, String id, State state, float effectLevel) {
        if (stats.getEntity() != null && stats.getEntity() instanceof ShipAPI) {
            ShipAPI ship = (ShipAPI)stats.getEntity();

            //Check if the system is activating
            if (effectLevel > 0f) {
                //Only run the effect once per activation: set us to the next mode in the list
                if (runOnce) {
                    runOnce = false;
                    if (mode == SystemMode.OFFENSE) {
                        mode = SystemMode.DEFENSE;
                    } else if (mode == SystemMode.DEFENSE){
                        mode = SystemMode.OFFENSE;
                    }
                }
            } else {
                //System on cooldown or deactivated: reset runOnce
                runOnce = true;
            }

            //Save our current mode for easier access by the AI
            Global.getCombatEngine().getCustomData().put(ship.getId()+loa_fighter_loadout_swapper.class.getName()+"current_system_mode", mode);

            //Regardless of if we're active or not, we apply buffs to all our fighters, and registers the mode they have if they don't have one
            for (FighterWingAPI wing : ship.getAllWings()) {
                //Finds the launch bay this wing is allocated to, so we can boost it and get the new fighters out
                FighterLaunchBayAPI bayToAssist = null;
                for (FighterLaunchBayAPI bay : ship.getLaunchBaysCopy()) {
                    if (bay.getWing() == wing) {
                        bayToAssist = bay;
                        break;
                    }
                }
                if (bayToAssist == null) {
                    //We didn't find a fighter bay for this fighter wing... something is really wrong, so stop for now
                    continue;
                }

                //Ensure we have proper data storage
                if (calledBackCounts.get(wing) == null) {
                    calledBackCounts.put(wing, 0);
                }

                //Check all our fighters, give them modes, and call them back if necessary
                for (ShipAPI fighter : wing.getWingMembers()) {
                    //If a fighter has no mode, set its mode
                    if (getFighterMode(fighter) == null) {
                        setFighterMode(fighter, mode);
                    }

                    //Call back all fighters that are in the wrong mode, and save that we will be sending out an equal amount
                    if (getFighterMode(fighter) != mode) {
                        wing.orderReturn(fighter);
                        calledBackCounts.put(wing, calledBackCounts.get(wing)+1);
                    }
                }

                //Check if we should give quick replacements this frame: only do that if we have called back fighters and are fully active
                //  Note however that we don't give more replacements than the ship needs to fill the wings
                if (effectLevel >= 1f
                        && calledBackCounts.get(wing) > 0) {
                    int replacementsNeeded = wing.getSpec().getNumFighters()-wing.getWingMembers().size();
                    if (bayToAssist.getFastReplacements() < replacementsNeeded) {
                        int addedReplacements = (int)Math.floor(Math.min(calledBackCounts.get(wing), replacementsNeeded - bayToAssist.getFastReplacements()));
                        bayToAssist.setFastReplacements(bayToAssist.getFastReplacements()+addedReplacements);
                    }
                    calledBackCounts.put(wing, 0);
                }

                //Finally, apply buffs to all our fighters, both the called-back and non-called-back ones
                for (ShipAPI fighter : wing.getWingMembers()) {
                    applyBuffs(fighter, id);
                }
                for (FighterWingAPI.ReturningFighter returningFighter : wing.getReturning()) {
                    applyBuffs(returningFighter.fighter, id);
                }
            }
        }
    }

    //Utility function for buffing a fighter and giving it the correct visual effects
    private void applyBuffs(ShipAPI fighter, String id) {
        SystemMode fighterMode = getFighterMode(fighter);

        //Offense mode - Boost speed, weapon RoF and Flux Use. Also give weapon glow to weapons
        if (fighterMode == SystemMode.OFFENSE) {
            fighter.getMutableStats().getBallisticRoFMult().modifyPercent(id, OFFENSE_ROF_INCREASE_PERCENT);
            fighter.getMutableStats().getEnergyRoFMult().modifyPercent(id, OFFENSE_ROF_INCREASE_PERCENT);
            fighter.getMutableStats().getMissileRoFMult().modifyPercent(id, OFFENSE_ROF_INCREASE_PERCENT);

            fighter.getMutableStats().getBallisticWeaponFluxCostMod().modifyPercent(id, OFFENSE_FLUX_USE_DECREASE_PERCENT);
            fighter.getMutableStats().getEnergyWeaponFluxCostMod().modifyPercent(id, OFFENSE_FLUX_USE_DECREASE_PERCENT);
            fighter.getMutableStats().getMissileWeaponFluxCostMod().modifyPercent(id, OFFENSE_FLUX_USE_DECREASE_PERCENT);

            fighter.getMutableStats().getMaxSpeed().modifyPercent(id, OFFENSE_MAX_SPEED_INCREASE_PERCENT);

            //Handle weapon glow
            fighter.setWeaponGlow(OFFENSE_GLOW_INTENSITY, OFFENSE_GLOW_COLOR, EnumSet.allOf(WeaponAPI.WeaponType.class));
        } else {
            fighter.getMutableStats().getBallisticRoFMult().unmodify(id);
            fighter.getMutableStats().getEnergyRoFMult().unmodify(id);
            fighter.getMutableStats().getMissileRoFMult().unmodify(id);

            fighter.getMutableStats().getBallisticWeaponFluxCostMod().unmodify(id);
            fighter.getMutableStats().getEnergyWeaponFluxCostMod().unmodify(id);
            fighter.getMutableStats().getMissileWeaponFluxCostMod().unmodify(id);

            fighter.getMutableStats().getMaxSpeed().unmodify(id);
        }

        //Defense mode - Boost armor and shields. Also give us a jitter glow
        if (fighterMode == SystemMode.DEFENSE) {
            fighter.getMutableStats().getArmorDamageTakenMult().modifyMult(id, DEFENSE_ARMOR_DAMAGE_TAKEN_MULT);
            fighter.getMutableStats().getShieldDamageTakenMult().modifyMult(id, DEFENSE_SHIELD_DAMAGE_TAKEN_MULT);

            //Handle jitter
            fighter.setJitter(id, DEFENSE_JITTER_COLOR, DEFENSE_JITTER_INTENSITY, DEFENSE_JITTER_COPIES, 0f, DEFENSE_JITTER_RANGE);
            fighter.setJitterUnder(id, DEFENSE_JITTER_UNDER_COLOR, DEFENSE_JITTER_INTENSITY, DEFENSE_JITTER_UNDER_COPIES, 0f, DEFENSE_JITTER_RANGE);
        } else {
            fighter.getMutableStats().getArmorDamageTakenMult().unmodify(id);
            fighter.getMutableStats().getShieldDamageTakenMult().unmodify(id);
        }
    }

    //Utility functions: gets and sets the mode/loadout of a fighter
    private void setFighterMode(ShipAPI fighter, SystemMode modeToSet) {
        Global.getCombatEngine().getCustomData().put(fighter.getId()+this.getClass().getName()+"loadout_data", modeToSet);
    }
    private SystemMode getFighterMode(ShipAPI fighter) {
        Object data = Global.getCombatEngine().getCustomData().get(fighter.getId()+this.getClass().getName()+"loadout_data");
        if (data instanceof SystemMode) {
            return (SystemMode)data;
        } else {
            return null;
        }
    }

    //Intended for the AI: gets the current mode for a given ship
    public static SystemMode getCurrentSystemMode(ShipAPI ship) {
        if (Global.getCombatEngine() != null) {
            Object data = Global.getCombatEngine().getCustomData().get(ship.getId()+loa_fighter_loadout_swapper.class.getName()+"current_system_mode");
            if (data instanceof SystemMode) {
                return (SystemMode)data;
            }
        }
        return null;
    }

    public StatusData getStatusData(int index, State state, float effectLevel) {
        return null;
    }
}