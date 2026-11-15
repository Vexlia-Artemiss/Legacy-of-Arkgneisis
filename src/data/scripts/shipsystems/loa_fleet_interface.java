package data.scripts.shipsystems;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.loading.WeaponSlotAPI;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.Pair;
import data.scripts.util.MagicRender;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.*;
import java.util.List;


/**
 * Shipsystem for providing wide-ranged buffs and spawning visual fake beams to indicate data flow
 * @author Nicke535
 */
public class loa_fleet_interface extends BaseShipSystemScript {
    //A unique string identifier making sure the system doesn't stack with itself
    private static final String BUFF_STRING_KEY = "loa_fleet_interface_buff_key";

    //Path to the buff's icon
    private static final String BUFF_ICON_PATH = "graphics/icons/hullsys/drone_sensor.png";

    //How long the buff lasts for, in seconds
    private static final float BUFF_DURATION = 20f;

    //How large the AoE for applying the buff is
    public static final float BUFF_RANGE = 2000f;

    //"Fake beam" sprite category and key, as set in settings.json
    private static final String FAKE_BEAM_SPRITE_CATEGORY = "fx";
    private static final String FAKE_BEAM_SPRITE_KEY = "loa_trail_clean";

    //Fake beam color. If the sprite itself is colored, simply use pure white
    private static final Color FAKE_BEAM_COLOR = new Color(0, 255, 0);

    //How fast the fake beams oscillates: at 5, you get 5 oscillations per second
    private static final float FAKE_BEAM_OSCILLATION_FREQUENCY = 50f;

    //Jitter configuration, for the ships buffed by the system
    private static final float JITTER_INTENSITY = 0.075f; //This is usually simply 1f, not 100% sure about the details behind it
    private static final int JITTER_COPIES = 2;
    private static final float JITTER_RANGE = 20f;
    private static final Color JITTER_COLOR = new Color(50, 255, 75);

    //Configuration for the different hull sizes. Basically, each "configuration" object goes as follows:
    //HULLSIZE_CONFIGS.add(hullSize, new HullSizeConfig(beamThicknessMin, beamThicknessMax, beamThicknessFinal, flatTopSpeedIncrease, accelDecelMult, turningMult, rangeFlatIncrease, rangeMult, shieldDamageTakenMult, armorDamageTakenMult, hullDamageTakenMult, fluxDissipationMult, weaponDamageMult, weaponRoFMult, autofireAccuracyBuff));
    //  -- I HIGHLY recommend using an IDE to configure this, or you'll probably turn mad
    //  --
    //  -- Extra notes: range does not affect missiles. beamThicknessMin, beamThicknessMax and beamThicknessFinal simply
    //  --              refers to the maximum and minimum thickness of the visual fake beams the system creates when
    //  --              they oscillate, and the thickness they get at the very end of the system's activation
    private static final HashMap<ShipAPI.HullSize, HullSizeConfig> HULLSIZE_CONFIGS = new HashMap<>();
    static {
        HULLSIZE_CONFIGS.put(ShipAPI.HullSize.FIGHTER, new HullSizeConfig(0f, 1.5f, 10f, 50f, 1.5f, 1.5f, 0f, 1.1f, 0.9f, 0.9f, 0.9f, 1f, 1.1f, 1f, 0.5f));
        HULLSIZE_CONFIGS.put(ShipAPI.HullSize.FRIGATE, new HullSizeConfig(0f, 1.5f, 10f, 25f, 1.25f, 1.2f, 0f, 1.1f, 0.9f, 0.9f, 0.9f, 1f, 1.1f, 1f, 0.5f));
        HULLSIZE_CONFIGS.put(ShipAPI.HullSize.DESTROYER, new HullSizeConfig(0f, 1.5f, 10f, 10f, 1.1f, 1f, 0f, 1.1f, 0.9f, 0.9f, 0.9f, 1f, 1.1f, 1f, 0.5f));
        HULLSIZE_CONFIGS.put(ShipAPI.HullSize.CRUISER, new HullSizeConfig(0f, 1.5f, 10f, 5f, 1f, 1f, 0f, 1.1f, 0.9f, 0.9f, 0.9f, 1f, 1.1f, 1f, 0.5f));
        HULLSIZE_CONFIGS.put(ShipAPI.HullSize.CAPITAL_SHIP, new HullSizeConfig(0f, 1.5f, 10f, 0f, 1f, 1f, 0f, 1.1f, 0.9f, 0.9f, 0.9f, 1f, 1.1f, 1f, 0.5f));
    }

    //In-script variables
    private List<VisualBeamData> lockedTargets = new ArrayList<>();
    private boolean hasRun = false;
    private Map<ShipAPI, Float> oscillationTimers = new WeakHashMap<>(); //Weak hash map, since we only do safe operations. Thus, we skip the need for cleanup code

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

        //When we're spooling down, we don't do anything; the buff scripts handle all that stuff
        if (effectLevel < 1f && hasRun) {
            return;
        }

        //Generate our "empty" slot picking map so all our visual rendering can use it
        Map<WeaponSlotAPI, Integer> slotPickingStatus = new HashMap<>();
        for (WeaponSlotAPI slot : ship.getHullSpec().getAllWeaponSlotsCopy()) {
            slotPickingStatus.put(slot, 0);
        }

        //Active-state unique code
        if (effectLevel >= 1f) {
            if (!hasRun) {
                hasRun = true;
                //"Locks" our targets the first frame we're fully charged, and applies the buff to them (since that one is now independent of our system state)
                List<ShipAPI> buffTargets = getBuffTargets(ship);
                for (ShipAPI buffTarget : buffTargets) {
                    lockedTargets.add(new VisualBeamData(buffTarget, HULLSIZE_CONFIGS.get(buffTarget.getHullSize()).beamThicknessFinal));
                    Global.getCombatEngine().addPlugin(new InterfaceBuff(buffTarget));
                }
            }
            for (VisualBeamData data : lockedTargets) {
                data.render(ship, slotPickingStatus);
            }
        } else {
            //Charge-up code: just draw visual lines to all targets, and oscillate them
            List<ShipAPI> visualTargets = getBuffTargets(ship);
            for (ShipAPI visualTarget : visualTargets) {
                HullSizeConfig config = HULLSIZE_CONFIGS.get(visualTarget.getHullSize());
                Float timer = oscillationTimers.get(visualTarget);
                float floatTimer = 0f;
                if (timer == null) {
                    floatTimer = (float)Math.random();
                    oscillationTimers.put(visualTarget, floatTimer);
                } else {
                    floatTimer = timer + (Global.getCombatEngine().getElapsedInLastFrame()* FAKE_BEAM_OSCILLATION_FREQUENCY);
                    oscillationTimers.put(visualTarget, floatTimer);
                }
                float oscillationProgress = 0.5f + (float)Math.sin(floatTimer)*0.5f;
                VisualBeamData visualsToRender = new VisualBeamData(visualTarget, Misc.interpolate(config.beamThicknessMin, config.beamThicknessMax, oscillationProgress));
                visualsToRender.render(ship, slotPickingStatus);
            }
        }
    }

    //Utility function for getting the targets we're going to be able to buff
    private List<ShipAPI> getBuffTargets(ShipAPI ship) {
        List<ShipAPI> returnList = new LinkedList<>();
        for (ShipAPI potTarget : CombatUtils.getShipsWithinRange(ship.getLocation(), BUFF_RANGE)) {
            //Don't buff ourselves!
            if (ship == potTarget) {
                continue;
            }

            //Only buff living targets in our own fleet
            if (!potTarget.isAlive()
                || potTarget.getOwner() != ship.getOwner()
                || (potTarget.isAlly() && !ship.isAlly())
                || (!potTarget.isAlly() && ship.isAlly())) {
                continue;
            }
            returnList.add(potTarget);
        }
        return returnList;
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

        //Simply reset our running variables
        hasRun = false;
        lockedTargets.clear();
    }

    //Displays status data
    public StatusData getStatusData(int index, State state, float effectLevel) {
        if (index == 0 && State.IN.equals(state)) {
            //Fun little trick where more dots appear over time, as if it's loading
            if (effectLevel < 0.25f) {
                return new StatusData("interfacing", true);
            } else if (effectLevel < 0.5f) {
                return new StatusData("interfacing.", true);
            } else if (effectLevel < 0.75f) {
                return new StatusData("interfacing..", true);
            } else {
                return new StatusData("interfacing...", true);
            }
        } else if (index == 0 && State.ACTIVE.equals(state)) {
            return new StatusData("interface established", false);
        }
        return null;
    }

    //Utility class for managing a single visual beam
    private static class VisualBeamData {
        ShipAPI beamTarget;
        float thickness;
        WeaponSlotAPI originSlot = null;
        VisualBeamData(ShipAPI beamTarget, float thickness) {
            this.beamTarget = beamTarget;
            this.thickness = thickness;
        }

        //Renders the fake beam
        //Note that slotPickingStatus is *expected* to be instantiated with a full map of all weapon slots
        void render(ShipAPI source, Map<WeaponSlotAPI, Integer> slotPickingStatus) {
            //First time we render, pick a slot to render from. This is refreshed during startup, but not in the final stage since we don't create new VisualBeamDatas
            if (originSlot == null) {
                pickSlot(source, slotPickingStatus);
            }

            float distanceToTarget = MathUtils.getDistance(originSlot.computePosition(source), beamTarget.getLocation());
            float angleToTarget = VectorUtils.getAngle(originSlot.computePosition(source), beamTarget.getLocation());
            SpriteAPI sprite = Global.getSettings().getSprite(FAKE_BEAM_SPRITE_CATEGORY, FAKE_BEAM_SPRITE_KEY);
            MagicRender.singleframe(sprite, Misc.interpolateVector(originSlot.computePosition(source), beamTarget.getLocation(), 0.5f), new Vector2f(thickness, distanceToTarget), angleToTarget-90f, FAKE_BEAM_COLOR, true, CombatEngineLayers.ABOVE_SHIPS_LAYER);
        }

        //Utility function, picks a slot for us to render "from" as our origin
        private void pickSlot(ShipAPI source, Map<WeaponSlotAPI, Integer> slotPickingStatus) {
            //First, find the three closest slots
            WeaponSlotAPI slot1 = null;
            float slot1AngleDiff = 0f;
            WeaponSlotAPI slot2 = null;
            float slot2AngleDiff = 0f;
            WeaponSlotAPI slot3 = null;
            float slot3AngleDiff = 0f;
            for (WeaponSlotAPI slot : source.getHullSpec().getAllWeaponSlotsCopy()) {
                //Only use System slots
                if (!slot.isSystemSlot()) {
                    continue;
                }

                //If any of our three closest are empty, we add ourselves there
                if (slot1 == null) {
                    slot1 = slot;
                    slot1AngleDiff = getAngleDiffAbs(slot.computeMidArcAngle(source), VectorUtils.getAngle(slot.computePosition(source), beamTarget.getLocation()));
                    continue;
                }
                if (slot2 == null) {
                    slot2 = slot;
                    slot2AngleDiff = getAngleDiffAbs(slot.computeMidArcAngle(source), VectorUtils.getAngle(slot.computePosition(source), beamTarget.getLocation()));
                    continue;
                }
                if (slot3 == null) {
                    slot3 = slot;
                    slot3AngleDiff = getAngleDiffAbs(slot.computeMidArcAngle(source), VectorUtils.getAngle(slot.computePosition(source), beamTarget.getLocation()));
                    continue;
                }

                //Check each slot individually: then, pick the one which is furthest in angle, and check if we're closer than that. If we are, replace it
                float angleDiffNewSlot = getAngleDiffAbs(slot.computeMidArcAngle(source), VectorUtils.getAngle(slot.computePosition(source), beamTarget.getLocation()));
                if (slot1AngleDiff >= slot2AngleDiff
                        && slot1AngleDiff >= slot3AngleDiff) {
                    if (angleDiffNewSlot < slot1AngleDiff) {
                        slot1 = slot;
                        slot1AngleDiff = angleDiffNewSlot;
                    }
                } else if (slot2AngleDiff >= slot1AngleDiff
                        && slot2AngleDiff >= slot3AngleDiff) {
                    if (angleDiffNewSlot < slot2AngleDiff) {
                        slot2 = slot;
                        slot2AngleDiff = angleDiffNewSlot;
                    }
                } else if (slot3AngleDiff >= slot1AngleDiff
                        && slot3AngleDiff >= slot2AngleDiff) {
                    if (angleDiffNewSlot < slot3AngleDiff) {
                        slot3 = slot;
                        slot3AngleDiff = angleDiffNewSlot;
                    }
                }
            }

            //Get the lowest number of picks out of the three slots
            int lowestPicks = Math.min(Math.min(slotPickingStatus.get(slot1), slotPickingStatus.get(slot2)), slotPickingStatus.get(slot3));

            //And pick the closest slot in the group of the fewest picks
            List<Pair<WeaponSlotAPI, Float>> lowestPickSlots = new ArrayList<>();
            if (slotPickingStatus.get(slot1) == lowestPicks) {lowestPickSlots.add(new Pair<>(slot1, slot1AngleDiff));}
            if (slotPickingStatus.get(slot2) == lowestPicks) {lowestPickSlots.add(new Pair<>(slot2, slot2AngleDiff));}
            if (slotPickingStatus.get(slot3) == lowestPicks) {lowestPickSlots.add(new Pair<>(slot3, slot3AngleDiff));}
            originSlot = lowestPickSlots.get(0).one;
            float currentClosestAngle = lowestPickSlots.get(0).two;
            for (Pair<WeaponSlotAPI, Float> slot : lowestPickSlots) {
                if (currentClosestAngle > slot.two) {
                    originSlot = slot.one;
                    currentClosestAngle = slot.two;
                }
            }


            //If we still don't have an origin slot, crash with error since we're misusing the system
            if (originSlot == null) {
                // --- Disabled due to compilation issues. It'll crash pretty soon anyway, so *shrug*
                //throw new InvalidStateException("["+loa_fleet_interface.class.getName()+"] encountered an error: NO SYSTEM SLOTS FOUND ON SHIP THAT REQUIRES THEM");
            } else {
                //Otherwise, register the pick so future calculations take it into consideration
                Integer previousPicks = slotPickingStatus.get(originSlot);
                slotPickingStatus.put(originSlot, previousPicks+1);
            }
        }

        //Utility function, determines the distance between two angle values, in absolute terms
        private static float getAngleDiffAbs(float angle1, float angle2) {
            float diff = angle1-angle2;
            while (diff < -180f) {
                diff += 360f;
            }
            while (diff > 180f) {
                diff -= 360f;
            }
            return Math.abs(diff);
        }
    }

    //Utility class for storing buff config data
    private static class HullSizeConfig {
        float beamThicknessMin;
        float beamThicknessMax;
        float beamThicknessFinal;
        float flatTopSpeedIncrease;
        float accelDecelMult;
        float turningMult;
        float rangeFlatIncrease;
        float rangeMult;
        float shieldDamageTakenMult;
        float armorDamageTakenMult;
        float hullDamageTakenMult;
        float fluxDissipationMult;
        float weaponDamageMult;
        float weaponRoFMult;
        float autofireAccuracyBuff;
        HullSizeConfig(float beamThicknessMin, float beamThicknessMax, float beamThicknessFinal, float flatTopSpeedIncrease,
                       float accelDecelMult, float turningMult, float rangeFlatIncrease, float rangeMult,
                       float shieldDamageTakenMult, float armorDamageTakenMult, float hullDamageTakenMult,
                       float fluxDissipationMult, float weaponDamageMult, float weaponRoFMult,
                       float autofireAccuracyBuff) {
            this.beamThicknessMin = beamThicknessMin;
            this.beamThicknessMax = beamThicknessMax;
            this.beamThicknessFinal = beamThicknessFinal;
            this.flatTopSpeedIncrease = flatTopSpeedIncrease;
            this.accelDecelMult = accelDecelMult;
            this.turningMult = turningMult;
            this.rangeFlatIncrease = rangeFlatIncrease;
            this.rangeMult = rangeMult;
            this.shieldDamageTakenMult = shieldDamageTakenMult;
            this.armorDamageTakenMult = armorDamageTakenMult;
            this.hullDamageTakenMult = hullDamageTakenMult;
            this.fluxDissipationMult = fluxDissipationMult;
            this.weaponDamageMult = weaponDamageMult;
            this.weaponRoFMult = weaponRoFMult;
            this.autofireAccuracyBuff = autofireAccuracyBuff;
        }
    }

    //The class managing the actual buffs to our targets
    private static class InterfaceBuff extends BaseEveryFrameCombatPlugin {
        ShipAPI buffTarget;
        float lifetime;
        HullSizeConfig config;

        InterfaceBuff(ShipAPI buffTarget) {
            this.buffTarget = buffTarget;
            lifetime = BUFF_DURATION;
            config = HULLSIZE_CONFIGS.get(buffTarget.getHullSize());
        }

        @Override
        public void advance(float amount, List<InputEventAPI> events) {
            lifetime -= amount;
            if (lifetime <= 0f) {
                removeBuffs();
                Global.getCombatEngine().removePlugin(this);
                return;
            }

            //Give us fancy jitter glow
            buffTarget.setJitter(BUFF_STRING_KEY, JITTER_COLOR, JITTER_INTENSITY, JITTER_COPIES, JITTER_RANGE);

            //To give the player the buff display if they're affected
            if (buffTarget == Global.getCombatEngine().getPlayerShip()) {
                Global.getCombatEngine().maintainStatusForPlayerShip(BUFF_STRING_KEY, BUFF_ICON_PATH,
                        "Fleet Interface",
                        "combat performance improved",
                        false);
            }

            //Now, simply apply the buff, which will be unapplied when running our removeBuffs function. Well, "simply" apply might be a stretch, it's very configurable
            buffTarget.getMutableStats().getMaxSpeed().modifyFlat(BUFF_STRING_KEY, config.flatTopSpeedIncrease);
            buffTarget.getMutableStats().getAcceleration().modifyMult(BUFF_STRING_KEY, config.accelDecelMult);
            buffTarget.getMutableStats().getDeceleration().modifyMult(BUFF_STRING_KEY, config.accelDecelMult);
            buffTarget.getMutableStats().getTurnAcceleration().modifyMult(BUFF_STRING_KEY, config.turningMult);
            buffTarget.getMutableStats().getMaxTurnRate().modifyMult(BUFF_STRING_KEY, config.turningMult);
            buffTarget.getMutableStats().getEnergyWeaponRangeBonus().modifyFlat(BUFF_STRING_KEY, config.rangeFlatIncrease);
            buffTarget.getMutableStats().getBallisticWeaponRangeBonus().modifyFlat(BUFF_STRING_KEY, config.rangeFlatIncrease);
            buffTarget.getMutableStats().getEnergyWeaponRangeBonus().modifyMult(BUFF_STRING_KEY, config.rangeMult);
            buffTarget.getMutableStats().getBallisticWeaponRangeBonus().modifyMult(BUFF_STRING_KEY, config.rangeMult);
            buffTarget.getMutableStats().getShieldDamageTakenMult().modifyMult(BUFF_STRING_KEY, config.shieldDamageTakenMult);
            buffTarget.getMutableStats().getArmorDamageTakenMult().modifyMult(BUFF_STRING_KEY, config.armorDamageTakenMult);
            buffTarget.getMutableStats().getHullDamageTakenMult().modifyMult(BUFF_STRING_KEY, config.hullDamageTakenMult);
            buffTarget.getMutableStats().getFluxDissipation().modifyMult(BUFF_STRING_KEY, config.fluxDissipationMult);
            buffTarget.getMutableStats().getEnergyWeaponDamageMult().modifyMult(BUFF_STRING_KEY, config.weaponDamageMult);
            buffTarget.getMutableStats().getBallisticWeaponDamageMult().modifyMult(BUFF_STRING_KEY, config.weaponDamageMult);
            buffTarget.getMutableStats().getMissileWeaponDamageMult().modifyMult(BUFF_STRING_KEY, config.weaponDamageMult);
            buffTarget.getMutableStats().getEnergyRoFMult().modifyMult(BUFF_STRING_KEY, config.weaponRoFMult);
            buffTarget.getMutableStats().getBallisticRoFMult().modifyMult(BUFF_STRING_KEY, config.weaponRoFMult);
            buffTarget.getMutableStats().getMissileRoFMult().modifyMult(BUFF_STRING_KEY, config.weaponRoFMult);
            buffTarget.getMutableStats().getAutofireAimAccuracy().modifyFlat(BUFF_STRING_KEY, config.autofireAccuracyBuff);
        }

        private void removeBuffs() {
            //This part should technically be self-cleaning, but I manually clean it anyhow
            buffTarget.setJitter(BUFF_STRING_KEY, new Color(0, 0, 0, 0), 0f, 0, 0f);

            //Clean up all our stat mods
            buffTarget.getMutableStats().getMaxSpeed().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getAcceleration().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getDeceleration().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getTurnAcceleration().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getMaxTurnRate().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getEnergyWeaponRangeBonus().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getBallisticWeaponRangeBonus().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getShieldDamageTakenMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getArmorDamageTakenMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getHullDamageTakenMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getFluxDissipation().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getEnergyWeaponDamageMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getBallisticWeaponDamageMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getMissileWeaponDamageMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getEnergyRoFMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getBallisticRoFMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getMissileRoFMult().unmodify(BUFF_STRING_KEY);
            buffTarget.getMutableStats().getAutofireAimAccuracy().unmodify(BUFF_STRING_KEY);
        }
    }
}