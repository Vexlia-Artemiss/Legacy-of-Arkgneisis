package data.scripts.weapons;

/**
 * Implementation of the Animated Wing Module script, this simply lists the animation for this specific deco weapon
 *
 * This one is just an example for the Right wing, 1st piece (R1), but you can use any naming schema you like.
 * Simply copy this, change the animation keyframes, and rename the file+class to something that makes sense to you
 *      - Oh, and make sure this is the script the deco weapon has as its script, and not loa_animated_wing_module!
 *
 * @author Nicke535
 */
public class loa_animated_wing_module_r1 extends loa_animated_wing_module {
    //Lists all the sprite animation frames of this deco weapon
    //Each frame is assigned a "fraction", which is when it is played in the animation (so 2.5 means the frame should show when at 50% transformation between mode 2 and 3)
    //  This fraction loops around, so 0 and 3 should be identical
    private static final ImageAnimation IMAGE_ANIMATION = new ImageAnimation(
            new ImageAnimFrame(0f, 0),
            new ImageAnimFrame(0.25f, 1),
            new ImageAnimFrame(0.5f, 2),
            new ImageAnimFrame(0.75f, 3),
           new ImageAnimFrame(1f, 4),
            new ImageAnimFrame(1.1f, 5),
            new ImageAnimFrame(1.2f, 6),
            new ImageAnimFrame(1.3f, 7),
            new ImageAnimFrame(1.4f, 8),
            new ImageAnimFrame(1.5f, 9),
            new ImageAnimFrame(1.6f, 10),
            new ImageAnimFrame(1.7f, 10),
            new ImageAnimFrame(1.8f, 10),
            new ImageAnimFrame(1.9f, 10),
            new ImageAnimFrame(2f, 10),
            new ImageAnimFrame(2.1f, 9),
            new ImageAnimFrame(2.2f, 8),
            new ImageAnimFrame(2.3f, 7),
            new ImageAnimFrame(2.4f, 6),
            new ImageAnimFrame(2.5f, 5),
            new ImageAnimFrame(2.6f, 4),
            new ImageAnimFrame(2.7f, 3),
            new ImageAnimFrame(2.8f, 2),
            new ImageAnimFrame(2.9f, 1),
            new ImageAnimFrame(3f, 0)
    );

    //Lists all the angle animation frames of this deco weapon (so the angles each weapon should have at each time point). Linearly interpolates between keyframes, and uses the deco weapon slot angle as base angle
    //Each frame is assigned a "fraction", which is when it is played in the animation (so 2.5 means the frame should be reached when at 50% transformation between mode 2 and 3)
    //  This fraction loops around, so 0 and 3 should be identical
    private static final AngleAnimation ANGLE_ANIMATION = new AngleAnimation(
            new AngleAnimFrame(0f, 0f),
            new AngleAnimFrame(0.1f, -3f),
            new AngleAnimFrame(0.2f, -6f),
            new AngleAnimFrame(0.3f, -10f),
            new AngleAnimFrame(0.4f, -14f),
            new AngleAnimFrame(0.5f, -19f),
            new AngleAnimFrame(0.6f, -23f),
            new AngleAnimFrame(0.7f, -26f),
            new AngleAnimFrame(0.8f, -29f),
            new AngleAnimFrame(0.9f, -32f),
            new AngleAnimFrame(1f, -35f),
            new AngleAnimFrame(1.1f, -32f),
            new AngleAnimFrame(1.2f, -29f),
            new AngleAnimFrame(1.3f, -26f),
            new AngleAnimFrame(1.4f, -23f),
            new AngleAnimFrame(1.5f, -19f),
            new AngleAnimFrame(1.6f, -14f),
            new AngleAnimFrame(1.7f, -10f),
            new AngleAnimFrame(1.8f, -6f),
            new AngleAnimFrame(1.9f, -3f),
            new AngleAnimFrame(2f, 0f),
            new AngleAnimFrame(3f, 0f)
    );

    @Override
    protected AngleAnimation getAngleAnimation() {
        return ANGLE_ANIMATION;
    }

    @Override
    protected ImageAnimation getImageAnimation() {
        return IMAGE_ANIMATION;
    }
}