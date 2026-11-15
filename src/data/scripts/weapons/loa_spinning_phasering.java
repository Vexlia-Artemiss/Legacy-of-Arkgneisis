package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.util.Misc;
import data.scripts.util.MagicRender;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Animates a texture above the ship when it is using its phase shipsystem
 * During charge-up and cooldown, the animation speeds up/slows down over time
 *
 * Note that if the ship in question does not have a phase drive, this does nothing
 *
 * @author Nicke535
 */
public class loa_spinning_phasering implements EveryFrameWeaponEffectPlugin {

    //Frames per second while at minimum spin-up (just starting phase, or just finishing up coming out of phase)
    private static final float START_FPS = 10f;

    //Frames per second while at maximum spin-up (fully phased)
    private static final float END_FPS = 45f;


    //Lists all the animation frames used for the ring, in order. Supports an arbitrary amount (until VRAM runs out, of course!)
    //  Note that these must be put under the "loa_combat" heading in settings.json
    private static final List<String> ANIMATION_FRAMES = new ArrayList<>();
    static {
        ANIMATION_FRAMES.add("loa_qatol_glow00");
        ANIMATION_FRAMES.add("loa_qatol_glow01");
        ANIMATION_FRAMES.add("loa_qatol_glow02");
        ANIMATION_FRAMES.add("loa_qatol_glow03");
        ANIMATION_FRAMES.add("loa_qatol_glow04");
        ANIMATION_FRAMES.add("loa_qatol_glow05");
        ANIMATION_FRAMES.add("loa_qatol_glow06");
        ANIMATION_FRAMES.add("loa_qatol_glow07");
        ANIMATION_FRAMES.add("loa_qatol_glow08");
        ANIMATION_FRAMES.add("loa_qatol_glow09");
        ANIMATION_FRAMES.add("loa_qatol_glow10");
        ANIMATION_FRAMES.add("loa_qatol_glow11");
    }

    //Internal script variables
    private float counter = 0f;
    private int currentFrame = -1;

    
    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        //Start on a random frame
        if (currentFrame <= -1) {
            currentFrame = MathUtils.getRandomNumberInRange(0, ANIMATION_FRAMES.size()-1);
        }

        //Without a ship (or at least a living one) don't run
        ShipAPI ship = weapon.getShip();
        if (ship == null || !ship.isAlive()) {
            return;
        }

        //If this is not a phase ship, we've been bamboozled! Do nothing, to avoid issues
        if (ship.getPhaseCloak() == null) {
            return;
        }

        //If paused, we count as 0 seconds passing
        if (engine.isPaused()) {
            amount = 0f;
        }

        //Calculate our current phase status, used for other attributes later and for determining if we should continue running
        float equivalentEffectLevel = 0f;
        //Phase-in case:
        if (ship.getPhaseCloak().getState().equals(ShipSystemAPI.SystemState.IN)) {
            equivalentEffectLevel = ship.getPhaseCloak().getEffectLevel();
        }
        //Fully phased case:
        else if (ship.getPhaseCloak().getEffectLevel() >= 1f) {
            equivalentEffectLevel = 1f;
        }
        //Phase-out case:
        else if (ship.getPhaseCloak().getState() == ShipSystemAPI.SystemState.OUT
                 || ship.getPhaseCloak().getState() == ShipSystemAPI.SystemState.COOLDOWN) {
            //This requires slightly fancier calculations, since we need it to go smoothly between the two states...
            float cooldown = ship.getPhaseCloak().getCooldown();
            float outTime = ship.getPhaseCloak().getSpecAPI().getOut();
            float fullOutTime = cooldown + outTime;
            float timeSpent = 0f;
            //If we're in phase-out, we calculate our progress to time, and use that
            if (ship.getPhaseCloak().getState() == ShipSystemAPI.SystemState.OUT) {
                timeSpent = (1f - ship.getPhaseCloak().getEffectLevel()) * outTime;
            }
            //If we're in cooldown, we simply add together our times spent
            else {
                timeSpent = outTime + (cooldown - ship.getPhaseCloak().getCooldownRemaining());
            }

            //Convert spent time to progress
            equivalentEffectLevel = 1f - (timeSpent/fullOutTime);
        }

        //System shouldn't animate or render at all if we're at 0 effect
        if (equivalentEffectLevel <= 0f) {
            return;
        }

        //Adjust our current frame depending on how much time has passed
        counter += amount;
        float fps = Misc.interpolate(START_FPS, END_FPS, equivalentEffectLevel);
        while (counter > 1f / fps) {
            counter -= 1/fps;
            currentFrame++;
        }
        while (currentFrame >= ANIMATION_FRAMES.size()) {
            currentFrame -= ANIMATION_FRAMES.size();
        }

        //Finally, actually render our frame using MagicRender
        //  Note that we render on STATION_WEAPONS_LAYER, the layer just above phased ships
        SpriteAPI sprite = Global.getSettings().getSprite("loa_combat", ANIMATION_FRAMES.get(currentFrame));
        MagicRender.singleframe(sprite, weapon.getLocation(), new Vector2f(sprite.getWidth(), sprite.getHeight()),
                weapon.getCurrAngle(), new Color(1f, 1f,1f, equivalentEffectLevel), true, CombatEngineLayers.STATION_WEAPONS_LAYER);
    }
}