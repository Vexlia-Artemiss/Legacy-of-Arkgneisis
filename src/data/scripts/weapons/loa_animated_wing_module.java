package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.util.Misc;
import data.scripts.shipsystems.loa_wing_mode_swap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * To be used in conjunction with the Wing Mode Swap, this script manages the animation of deco weapons
 * Needs to be extended for each individual piece that is to be animated, with its own list of animation frames (unless they share keyframes entirely, of course)
 *
 * Note that frame 0 is the frame that is displayed on the loadout screen, but it can still be used in the animation as well
 *
 * @author Nicke535
 */
public class loa_animated_wing_module implements EveryFrameWeaponEffectPlugin {
    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        ShipAPI ship = weapon.getShip();
        if (ship == null) {
            return;
        }

        //Loadout screen
        if (engine == null) {
            weapon.getAnimation().setFrame(0);
            return;
        }

        //Alright, time to animate!
        //First, get our progress
        Object progressData = engine.getCustomData().get(loa_wing_mode_swap.ANIM_KEY+ship.getId());

        //If we have no progress data (or corrupt data), we simply return: the deco weapon is on the wrong ship, or we're running in some environment where shipsystems cannot run
        if (!(progressData instanceof Float)) {
            return;
        }

        //Otherwise, we extract the progress
        float progress = (float)progressData;

        //Based on progress, find the frame to animate, and the angle before and after our current progress
        ImageAnimFrame imageFrame = null;
        AngleAnimFrame beforeFrame = null;
        AngleAnimFrame afterFrame = null;
        AngleAnimation angleAnimation = getAngleAnimation();
        ImageAnimation imageAnimation = getImageAnimation();

        //For image frames, simply iterate over all of them and pick the highest progress frame that is still lower than or equal to our current progress
        float lastFrameProgress = -1f;
        for (int i = 0; i < imageAnimation.frames.size(); i++) {
            ImageAnimFrame frame = imageAnimation.frames.get(i);
            if (frame.progress <= progress
                && frame.progress > lastFrameProgress) {
                imageFrame = frame;
                lastFrameProgress = frame.progress;
            }
        }

        //For angle frames, iterate until we find the two frames "encompassing" the value. If this is somehow EXACTLY the right frame, pick the same frame twice
        for (int i = 0; i < angleAnimation.frames.size(); i++) {
            AngleAnimFrame frame = angleAnimation.frames.get(i);
            //"Before" frame: find the highest frame which is still equal or lower than progress
            if (frame.progress <= progress) {
                if (beforeFrame == null) {
                    beforeFrame = frame;
                }
                if (frame.progress > beforeFrame.progress) {
                    beforeFrame = frame;
                }
            }
            //"After" frame: find the lowest frame which is still equal or higher than progress
            if (frame.progress >= progress) {
                if (afterFrame == null) {
                    afterFrame = frame;
                }
                if (frame.progress < afterFrame.progress) {
                    afterFrame = frame;
                }
            }
        }

        //We now have our frames! Double-check that they all exist, and exit otherwise (this should only happen if we've configured them wrong)
        if (imageFrame == null || beforeFrame == null || afterFrame == null) {
            return;
        }

        //For image frames, we just simply set the sprite animation to the right frame
        weapon.getAnimation().setFrame(imageFrame.frame);

        //For angle animation, we interpolate between them depending on progress
        //  If the two have the exact same progress, we don't interpolate at all, since they're the same frame
        float interpolateFactor = 1f;
        if (beforeFrame.progress != afterFrame.progress) {
            interpolateFactor = ((progress-beforeFrame.progress) / (afterFrame.progress-beforeFrame.progress));
        }
        float desiredAngle = Misc.interpolate(beforeFrame.angle, afterFrame.angle, interpolateFactor);

        //Finally, combine this with weapon slot facing to get the final angle
        float finalAngle = weapon.getSlot().getAngle()+ship.getFacing()+desiredAngle;
        weapon.setCurrAngle(finalAngle);
    }

    //Gets the angle animation for this particular module
    //  - Needs to be overwritten, otherwise causes crash
    AngleAnimation getAngleAnimation() {
        return null;
    }

    //Gets the "image" animation for this particular module
    //  - Needs to be overwritten, otherwise causes crash
    ImageAnimation getImageAnimation() {
        return null;
    }

    //Keeps track of animation frames for an angle
    static class AngleAnimation {
        List<AngleAnimFrame> frames = new ArrayList<>();
        AngleAnimation(AngleAnimFrame... frames) {
            this.frames.addAll(Arrays.asList(frames));
        }
    }

    //Keeps track of animation frames, for the "angle" animation (angle adjustment)
    static class AngleAnimFrame {
        float progress;
        float angle;
        AngleAnimFrame(float progress, float angle) {
            this.progress = progress;
            this.angle = angle;
        }
    }

    //Keeps track of animation frames for a picture
    static class ImageAnimation {
        List<ImageAnimFrame> frames = new ArrayList<>();
        ImageAnimation(ImageAnimFrame... frames) {
            this.frames.addAll(Arrays.asList(frames));
        }
    }

    //Keeps track of animation frames, for the "picture" animation (frame-by-frame)
    static class ImageAnimFrame {
        float progress;
        int frame;
        ImageAnimFrame(float progress, int frame) {
            this.progress = progress;
            this.frame = frame;
        }
    }
}