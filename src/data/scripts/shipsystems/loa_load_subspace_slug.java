package data.scripts.shipsystems;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.loading.WeaponSlotAPI;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * A shipsystem that, in conjunction with the Type-3 Shell's OnFireEffect, loads and allows the firing of a Subspace Slug
 * @author Nicke535
 */
public class loa_load_subspace_slug extends BaseShipSystemScript {
    //The maximum time the system can be in its active state before going back to being deactivated
    public static final float MAX_ACTIVE_TIME = 8f;

    //How much ammo this system *starts* combat with. Should be less than its maximum
    public static final int STARTING_AMMO = 1;

    //Any weapon in a weapon slot containing this string will be considered a "main" weapon and thus prevented from firing while the system is charging up
    public static final String WEAPON_SLOT_ID = "WS0026";

    //Unique ID for keeping track of the system's data in the combat engine
    public static final String STORAGE_STRING = "loa_load_subspace_slug_hasfired";

    //The ID of the shipsystem itself, as listed in ship_systems.csv: used by other scripts to identify the system's state
    public static final String SYSTEM_ID = "loa_load_subspace_slug";

    //The ID of the "subspace slug" dummy weapon we swap projectiles to
    public static final String SUBSPACE_SLUG_WEAPON_ID = "loa_type3_special";

    //The sound the EMP bolts make
    private static final String BOLT_SOUND = "loa_hyperslug_zap";

    //The center color of EMP bolts spawned by this script
    private static final Color BOLT_CENTER_COLOR = new Color(100, 175, 255, 255);

    //The fringe color of EMP bolts spawned by this script
    private static final Color BOLT_COLOR = new Color(75, 0, 255, 120);

    //A list of all weapon slot IDs that shoot fake EMP bolts at a fixed distance intermittently
    //	This "fixed distance" is equal to the arc of the weapon slot
    private static final List<String> BOLT_SOURCES_STATIC = new ArrayList<>();
    static {
        BOLT_SOURCES_STATIC.add("zap_1");
        BOLT_SOURCES_STATIC.add("zap_2");
        BOLT_SOURCES_STATIC.add("zap_3");
        BOLT_SOURCES_STATIC.add("zap_4");
        BOLT_SOURCES_STATIC.add("zap_5");
    }
    //How large of a chance, per frame and weapon slot, is there of an EMP bolt being fired across our static bolt locations?
    //This is further modified by charge level and increased temporarily when we have just fired a shot
    private static final float BOLT_STATIC_CHANCE = 1f / 100f;

    //How much more decorative bolts are spawned just after firing a shot
    private static final float BOLT_BONUS_TIME_SPAWN_MULT = 5f;

    //How long "just after firing a shot" lasts
    private static final float BOLT_BONUS_TIME = 1f;


    //Internal script variables
    private boolean hasAlreadyRegisteredFiring = false;
    private float extraBoltTimeLeft = 0f;
    private float activeTime = 0f;
    private boolean hasRunOncePerCombat = false;
    private boolean hasEatenOneAmmo = false; //This is for making sure we don't give ammo back multiple times

    public void apply(MutableShipStatsAPI stats, String id, State state, float effectLevel) {
        ShipAPI ship = null;
        boolean player = false;
        if (stats.getEntity() instanceof ShipAPI) {
            ship = (ShipAPI) stats.getEntity();
            player = ship == Global.getCombatEngine().getPlayerShip();
            id = id + "_" + ship.getId();
        } else {
            return;
        }

        //We start with less than maximum ammo
        if (!hasRunOncePerCombat) {
            ship.getSystem().setAmmo(STARTING_AMMO);
            hasRunOncePerCombat = true;
        }

        //Always OK for this system to vent as cancellation
        ship.getAIFlags().setFlag(ShipwideAIFlags.AIFlags.OK_TO_CANCEL_SYSTEM_USE_TO_VENT);

        //Tick down variables
        extraBoltTimeLeft -= Global.getCombatEngine().getElapsedInLastFrame();
        if (effectLevel >= 1f) { activeTime += Global.getCombatEngine().getElapsedInLastFrame(); }

        //Just in case we run with neverRunUnapply()
        if (effectLevel <= 0f) {
            unapply(stats, id);
            return;
        } else {
            hasEatenOneAmmo = true;
        }

        //Check if we have fired already: in that case, we should turn the system off
        Object data = Global.getCombatEngine().getCustomData().get(ship.getId()+STORAGE_STRING);
        if (data instanceof Boolean
                && (Boolean)data
                && !hasAlreadyRegisteredFiring) {
            deactivateSystem(ship);
            hasAlreadyRegisteredFiring = true;
            extraBoltTimeLeft = BOLT_BONUS_TIME;
        }

        //Check if we've used up our maximum Active time: in that case, also turn the system off
        if (activeTime > MAX_ACTIVE_TIME) {
            deactivateSystem(ship);
        }

        //If we haven't already fired, so check if we should disallow firing: we do this during charge-up and charge-down
        if (!hasAlreadyRegisteredFiring &&
                effectLevel < 1f && effectLevel > 0f) {
            for (WeaponAPI weapon : ship.getAllWeapons()) {
                if (weapon.getSlot().getId().contains(WEAPON_SLOT_ID)) {
                    weapon.setRemainingCooldownTo(Math.max(weapon.getCooldownRemaining(), 0.2f)); // Lock out of firing by setting a cooldown to at least 0.2f
                }
            }
        }

        //Spawn decorative lightning bolts
        for (String slotID : BOLT_SOURCES_STATIC) {
            float boltChanceThisFrame = BOLT_STATIC_CHANCE * effectLevel;
            if (hasAlreadyRegisteredFiring && extraBoltTimeLeft > 0f) {
                boltChanceThisFrame *= BOLT_BONUS_TIME_SPAWN_MULT;
            }
            if (Math.random() < boltChanceThisFrame) {
                //Gets our weapon slot
                WeaponSlotAPI slot = ship.getHullSpec().getWeaponSlotAPI(slotID);

                //Don't do anything if we somehow got a nullpointer
                if (slot != null) {
                    //Gets the target point for the bolt
                    Vector2f targetPoint = MathUtils.getPoint(slot.computePosition(ship), slot.getArc(), slot.getAngle()+ship.getFacing());

                    //And then spawns the bolt itself
                    Global.getCombatEngine().spawnEmpArcVisual(slot.computePosition(ship), ship, targetPoint, ship,
                            MathUtils.getRandomNumberInRange(6f, 9f), // thickness of the lightning bolt
                            BOLT_COLOR, BOLT_CENTER_COLOR);

                    //Also play our EMP sound
                    Global.getSoundPlayer().playSound(BOLT_SOUND, 1f, 1f, ship.getLocation(), ship.getVelocity());
                }
            }
        }
    }


    public void unapply(MutableShipStatsAPI stats, String id) {
        ShipAPI ship = null;
        boolean player = false;
        if (stats.getEntity() instanceof ShipAPI) {
            ship = (ShipAPI) stats.getEntity();
            player = ship == Global.getCombatEngine().getPlayerShip();
            id = id + "_" + ship.getId();
        } else {
            return;
        }

        //Register that we have not fired. If we *hadn't* actually fired, we give ourselves back one ammo
        Global.getCombatEngine().getCustomData().put(ship.getId()+STORAGE_STRING, false);
        if (!hasAlreadyRegisteredFiring && hasEatenOneAmmo) {
            int newAmmo = Math.min(ship.getSystem().getMaxAmmo(), ship.getSystem().getAmmo()+1);
            ship.getSystem().setAmmo(newAmmo);
        }
        hasEatenOneAmmo = false;
        hasAlreadyRegisteredFiring = false;
        activeTime = 0f;
    }

    //Utility function to store in the combat engine that we have fired this frame, and thus should deactivate the system next frame
    public static void registerFiring(ShipAPI ship) {
        if (Global.getCombatEngine() != null) {
            Global.getCombatEngine().getCustomData().put(ship.getId()+STORAGE_STRING, true);
        }
    }

    //Utility function to check in the combat engine if we have fired during this use of the system
    public static boolean hasFired(ShipAPI ship) {
        if (Global.getCombatEngine() != null) {
            Object obj = Global.getCombatEngine().getCustomData().get(ship.getId()+STORAGE_STRING);
            if (obj instanceof Boolean) {
                return (Boolean)obj;
            }
        }
        return false;
    }


    public StatusData getStatusData(int index, State state, float effectLevel) {
        if (state == State.IDLE || state == State.COOLDOWN) {
            return null;
        }
        if (index == 0 && state == State.IN) {
            return new StatusData("Loading Subspace Slug", true);
        } else if (index == 0 && state == State.ACTIVE) {
            return new StatusData("Ready to Fire", false);
        } else if (index == 0 && state == State.OUT) {
            return new StatusData("Loading Ordinary Shell", true);
        }
        return null;
    }


    private void deactivateSystem(ShipAPI ship) {
        if (ship.getSystem().isActive()
            && ship.getSystem().getEffectLevel() >= 1f) {
            ship.useSystem();
        }
    }

    @Override
    public boolean isUsable(ShipSystemAPI system, ShipAPI ship) {
        if (system.getState().equals(ShipSystemAPI.SystemState.OUT)) {
            return false;
        }
        return super.isUsable(system, ship);
    }
}