package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.util.Misc;
import org.dark.shaders.distortion.DistortionShader;
import org.dark.shaders.distortion.RippleDistortion;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Tracks all aspects of the LoA Subspace Rifts
 * @author Nicke535
 */
public class LoA_SubspaceRiftManager_Plugin extends BaseEveryFrameCombatPlugin {
    /* --- CONFIG START --- */
    //// --- RIFT CONFIG --- ////
    // The over- and under-color of the subspace rift "clouds"
    //Due to how the blending works, don't expect these to be EXACTLY the colors you get as a result: play around until you get a good color
    private static final Color OVER_COLOR = new Color(100,60,255,255);
    private static final Color UNDER_COLOR = new Color(100, 0, 150, 100);

    //The fake weapon that is used to launch small invisible projectiles to deal AoE damage.
    //Note that this weapon determines base damage and how far the projectiles fly "outside" the rift itself
    private static final String RIFT_FAKE_PROJECTILE_WEAPON = "loa_hyperrift";

    //The average number of projectiles each rift spawns each second
    private static final float RIFT_PROJECTILES_PER_SECOND = 2f;

    //The average amount of visual "clouds" that a rift spawns, per second
    private static final float RIFT_CLOUDS_PER_SECOND = 7f;

    //The minimum and maximum duration for spawned rift "clouds"
    private static final float MIN_RIFT_CLOUD_LIFETIME = 0.45f;
    private static final float MAX_RIFT_CLOUD_LIFETIME = 1.2f;

    //// --- LINEAR[TRAIL] RIFT CONFIG --- ////
    //Same as RIFT_CLOUDS_PER_SECOND, but for Linear Rifts
    private static final float LINEAR_RIFT_CLOUDS_PER_SECOND = 4f;

    //When during a rift's lifetime that Linear Rifts starts dispersing (as a fraction: 0.8 means it starts at 80% spent lifetime)
    private static final float LINEAR_DISPERSAL_START_TIME_FRACTION = 0.7f;

    //How much speed, at most, linear rifts can disperse with
    private static final float LINEAR_DISPERSAL_BONUS_SPEED = 60f;

    //The "base" size for visual rift clouds. Further modified depending on what spawned it
    private static final float BASE_CLOUD_SIZE = 30f;

    //// --- LIGHTNING CONFIG --- ////
    //How many decorative lightning arcs are fired per second and rift, on average
    private static final float LIGHTNING_BOLTS_PER_SECOND = 0.1f;

    //The color of the random decorative arcs that are fired
    //Remember that these bolts do *not* utilize the fancy negative blending that our rifts do
    private static final Color LIGHTNING_INNER_COLOR = new Color(100, 0, 25, 100);
    private static final Color LIGHTNING_OUTER_COLOR = new Color(100,60,255,255);

    //How far away/close from the rift a decorative lightning bolt can spawn. Modified by the rift's "size mod"
    private static final float BASE_MAX_LIGHTNING_RANGE = 50f;
    private static final float BASE_MIN_LIGHTNING_RANGE = 25f;

    //The minimum and maximum thickness of lightning bolts, at a 1x size multiplier. Modified by the rift's size mod
    private static final float LIGHTNING_MAX_BASE_THICKNESS = 15f;
    private static final float LIGHTNING_MIN_BASE_THICKNESS = 10f;

    //The sound the rift's lightning arcs make
    private static final String LIGHTNING_SOUND_EFFECT = "loa_rift_lightning";

    //// --- RIFT DETONATION CONFIG --- ////
    //The time it takes for an "incomplete" rift detonation to fully form
    private static final float DETONATION_TIME = 3f;

    //Sound that Rift Detonations play while charging up. Ideally, should loop, as it's played on a loop
    //      This is slightly pitch/volume shifted over the lifetime of the detonations formation
    private static final String DETONATION_LOOP_SOUND = "loa_rift_detonation_charge";

    //Sound that Rift Detonations play when they finally rupture fully
    private static final String DETONATION_TRIGGER_SOUND = "loa_rift_detonation_explode";

    //The three colors that a Rift Detonation flash with before forming
    //The main color flashes SIGNIFICANTLY more commonly than the other two colors
    private static final Color DETONATION_MAIN_COLOR = new Color(75,60,255,255);
    private static final Color DETONATION_SUB_COLOR_1 = new Color(255,0,0,255);
    private static final Color DETONATION_SUB_COLOR_2 = new Color(0,0,255,255);

    //How many particles are spawned each second before the detonation fully forms
    private static final float PRE_DETONATION_PARTICLES_PER_SECOND = 60f;

    //Minimum and maximum lifetime for particles spawned by a detonation that is currently forming
    private static final float PRE_DETONATION_MIN_LIFETIME = 0.02f;
    private static final float PRE_DETONATION_MAX_LIFETIME = 0.04f;

    //Minimum and maximum "size factor" for the particles spawned while a detonation is still being charged up
    //      Expressed as a factor: 0.1f means 10% of the final blast radius
    private static final float PRE_DETONATION_MIN_SIZE_FACTOR = 0.5f;
    private static final float PRE_DETONATION_MAX_SIZE_FACTOR = 0.75f;

    //The stats for the detonation screenspace distortion
    private static final float DETONATION_DISTORTION_DURATION = 1.2f; //How long the distortion lasts
    private static final float DETONATION_DISTORTION_INTENSITY = 100f; //How much does the distortion displace the "light"?
    private static final float DETONATION_DISTORTION_MIN_SIZE_FACTOR = 0.25f; //Minimum size "factor" for the distortion (as percentage of the detonation size)
    private static final float DETONATION_DISTORTION_MAX_SIZE_FACTOR = 1f; //Maximum size "factor" for the distortion (as percentage of the detonation size)
    private static final boolean DETONATION_DISTORTION_ISFLIPPED = true; //Whether the distortion "bulges" outwards or inwards into the screen
    private static final boolean DETONATION_DISTORTION_ISSHRINKING = false; // If true, the distortion starts at max size and shrinks to minimum, instead of the opposite

    //// --- "STANDARDIZED" RIFT DETONATION CONFIG --- ////
    /* To clarify, these affect rifts that are spawned from "miscellaneous" means, most commonly via Rift Buildup */
    /* Any manually spawned rift detonation overrides the values here */
    //Area which the detonation covers when fully formed
    private static final float STANDARD_DETONATION_RADIUS = 200f;

    //How long the rifts spawned by the detonation lasts, approximately
    private static final float STANDARD_DETONATION_RIFT_LIFETIME = 5f;

    //How many rifts are spawned by the detonation?
    private static final float STANDARD_DETONATION_RIFT_COUNT = 30f;

    //How fast Buildup fades away over time
    //Expressed as a fraction: at 0.1f, buildup decreases by 10% of maximum per second
    private static final float RIFT_BUILDUP_FADE_RATE = 0.4f;


    /* --- END OF CONFIG --- */

    //A list of all tracked rifts in the manager
    private List<Rift> allRifts = new LinkedList<>();

    //A list of tracked "pre-detonation-sequences", IE areas that are undergoing a Rift Detonation
    private List<Detonation> ongoingDetonations = new LinkedList<>();

    //A list of tracked Rift Buildup
    private Map<String, Float> riftBuildup = new HashMap<>();

    @Override
    public void init(CombatEngineAPI engine) {
        //Reinitialize our data
        allRifts = new LinkedList<>();
        ongoingDetonations = new LinkedList<>();
        riftBuildup = new HashMap<>();

        //And store us in an easy-to-reach location for our static calls
        engine.getCustomData().put("loa_subspace_rift_manager", this);
    }

    @Override
    public void advance(float amount, List<InputEventAPI> events) {
        if (Global.getCombatEngine().isPaused()) {
            amount = 0f;
        }

        //Go through our rift buildup, and decrease the buildup depending on fade rate. Any that go below zero get removed entirely
        List<String> buildupToRemove = new LinkedList<>();
        for (String key : riftBuildup.keySet()) {
            float newBuildup = riftBuildup.get(key)-RIFT_BUILDUP_FADE_RATE*amount;
            if (newBuildup <= 0f) {
                buildupToRemove.add(key);
            } else {
                riftBuildup.put(key, newBuildup);
            }
        }
        for (String key : buildupToRemove) {
            riftBuildup.remove(key);
        }


        //Go through all our rifts, advance them, and clean them up if necessary
        List<Rift> riftsToRemove = new LinkedList<>();
        for (Rift rift : allRifts) {
            rift.advance(amount);
            if (rift.isDone()) {
                riftsToRemove.add(rift);
            }
        }
        allRifts.removeAll(riftsToRemove);

        //Go through all our detonations, advance them, and clean them up if necessary
        List<Detonation> detonationsToRemove = new LinkedList<>();
        for (Detonation det : ongoingDetonations) {
            det.advance(amount);
            if (det.progressToFinish >= 1f) {
                detonationsToRemove.add(det);
            }
        }
        ongoingDetonations.removeAll(detonationsToRemove);
    }

    /**
     * Adds "Rift Detonation Buildup" to a target, bringing it closer to causing a Rift Detonation
     * @param entity The entity to add rift buildup to
     * @param amount The amount of buildup to add. Works on a 0-1 scale: 0.5f means 50% progress towards detonation.
     *               Values >1 do nothing: use spawnRiftDetonation() instead in these cases
     * @param point Location of the Rift Detonation IF this specific increase caused a detonation
     * @return True if this buildup caused a Rift Detonation, False otherwise
     */
    public boolean addRiftBuildup(CombatEntityAPI entity, float amount, Vector2f point) {
        String ID = entity.toString();
        if (entity instanceof ShipAPI) {
            ID = ((ShipAPI) entity).getId();
        }
        float existingBuildup = 0f;
        if (riftBuildup.get(ID) != null) {
            existingBuildup = riftBuildup.get(ID);
        }

        if (existingBuildup + amount >= 1f) {
            riftBuildup.remove(ID);
            spawnRiftDetonation(point, null, STANDARD_DETONATION_RIFT_LIFETIME, STANDARD_DETONATION_RIFT_COUNT, STANDARD_DETONATION_RADIUS, 1f, 1f);
            return true;
        } else {
            riftBuildup.put(ID, existingBuildup+amount);
            return false;
        }
    }


    /**
     * Spawns a subspace rift, dealing damage for a time in an area by spawning sub-projectiles and spawning visual effects
     * @param loc Spawn location of the rift
     * @param lifetime Total duration of the rift
     * @param source ShipAPI that caused the rift and is thus immune to its damage. Set to null to enable all targets to be damaged by the rift
     * @param sizeMult Multiplier for the rift's size
     * @param damageMult Multiplier for the rift's damage
     */
    public static void spawnRift(Vector2f loc, ShipAPI source, float lifetime, float sizeMult, float damageMult) {
        //Does our instance exist? If not, do nothing
        if (Global.getCombatEngine() == null ||
                !(Global.getCombatEngine().getCustomData().get("loa_subspace_rift_manager") instanceof LoA_SubspaceRiftManager_Plugin)) {
            return;
        }
        LoA_SubspaceRiftManager_Plugin inst = (LoA_SubspaceRiftManager_Plugin)Global.getCombatEngine().getCustomData().get("loa_subspace_rift_manager");

        inst.allRifts.add(new Rift(loc, source, lifetime, sizeMult, damageMult));
    }


    /**
     * Spawns a "linear" subspace rift, rather than the standard circular one. Intended primarily for trail-based subspace rifts
     * @param loc Spawn location of the rift
     * @param facing The "facing" of the rift: this is a linear rift, so it will be formed as a line oriented this direction
     * @param lifetime Total duration of the rift
     * @param length How "long" this linear rift is
     * @param source ShipAPI that caused the rift and is thus immune to its damage. Set to null to enable all targets to be damaged by the rift
     * @param sizeMult Multiplier for the rift's size
     * @param damageMult Multiplier for the rift's damage
     */
    public static void spawnLinearRift(Vector2f loc, float facing, ShipAPI source, float lifetime, float length, float sizeMult, float damageMult) {
        //Does our instance exist? If not, do nothing
        if (Global.getCombatEngine() == null ||
            !(Global.getCombatEngine().getCustomData().get("loa_subspace_rift_manager") instanceof LoA_SubspaceRiftManager_Plugin)) {
            return;
        }
        LoA_SubspaceRiftManager_Plugin inst = (LoA_SubspaceRiftManager_Plugin)Global.getCombatEngine().getCustomData().get("loa_subspace_rift_manager");

        inst.allRifts.add(new LinearRift(loc, facing, source, lifetime, length, sizeMult, damageMult));
    }

    /**
     * Spawns a "rift detonation", triggering multiple rifts in a large area after a short delay
     * Has a nonlinear spread focusing on the middle and also spawning larger/more damaging rifts there
     * @param loc Center point for the detonation
     * @param source ShipAPI that caused the detonation and is thus immune to its damage. Set to null to enable all targets to be damaged by the rift
     * @param lifetime How long the rifts spawned by the detonation lasts, on average [the lifetime is slightly adjusted up and down randomly]
     * @param riftCount How many rifts are spawned by the detonation
     * @param explosionRadius The radius of the overall area over which the detonation is spread
     * @param riftSizeMult The size multiplier of rifts spawned by the detonation
     * @param damageMult Multiplier on the damage dealt by all rifts spawned by the detonation
     */
    public static void spawnRiftDetonation(Vector2f loc, ShipAPI source, float lifetime, float riftCount, float explosionRadius, float riftSizeMult, float damageMult) {
        //Does our instance exist? If not, do nothing
        if (Global.getCombatEngine() == null ||
                !(Global.getCombatEngine().getCustomData().get("loa_subspace_rift_manager") instanceof LoA_SubspaceRiftManager_Plugin)) {
            return;
        }
        LoA_SubspaceRiftManager_Plugin inst = (LoA_SubspaceRiftManager_Plugin)Global.getCombatEngine().getCustomData().get("loa_subspace_rift_manager");

        inst.ongoingDetonations.add(new Detonation(loc, source, lifetime, riftCount, explosionRadius, riftSizeMult, damageMult));
    }



    /**
     * Utility function stolen from the Rift Lance Effect; modifies a color so it can be more easily applied with a negative blend mode and get the desired results
     * @param from The original color
     * @return The original color modified to work better with negative blend
     */
    private static Color getColorForDarkening(Color from) {
        Color c = new Color(255 - from.getRed(),
                255 - from.getGreen(),
                255 - from.getBlue(), 127);
        c = Misc.interpolateColor(c, Color.white, 0.4f);
        return c;
    }

    /**
     * Utility function for spawning a visual subspace-rift-cloud
     * Pretty much stolen wholeheartedly from the vanilla RiftTrail implementation
     * @param loc Center location of the cloud. The cloud itself will be slightly offset from the location
     * @param size Approximate size of the spawned cloud. Also affects dispersal speed and the likes
     * @param alphaMult Multiplier for the cloud's alpha
     * @param baseDuration The base duration of the cloud. Slightly modified randomly up and down
     * @param baseVelocity The velocity of the cloud, not counting the added random dispersal
     */
    private static void spawnCloud(Vector2f loc, float size, float alphaMult, float baseDuration, Vector2f baseVelocity) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null) { return; }

        Color overColor = Misc.scaleAlpha(getColorForDarkening(OVER_COLOR), alphaMult);
        Color undercolor = Misc.scaleAlpha(UNDER_COLOR, alphaMult);

        Vector2f vel = new Vector2f(baseVelocity);

        for (int i = 0; i < 1; i++) {
            float dur = baseDuration + baseDuration * (float) Math.random();
            Vector2f pt = Misc.getPointWithinRadius(loc, size * 0.5f);
            Vector2f v = Misc.getUnitVectorAtDegreeAngle((float) Math.random() * 360f);
            v.scale(size + size * (float) Math.random() * 0.5f);
            v.scale(0.2f);
            Vector2f.add(vel, v, v);

            float maxSpeed = size * 1.5f * 0.2f;
            float minSpeed = size * 1f * 0.2f;
            float overMin = v.length() - minSpeed;
            if (overMin > 0) {
                float durMult = 1f - overMin / (maxSpeed - minSpeed);
                if (durMult < 0.1f) durMult = 0.1f;
                dur *= 0.5f + 0.5f * durMult;
            }
            engine.addNegativeNebulaParticle(pt, v, size * 1f, 2f,
                    0.5f, 0f, dur, overColor);
        }

        float rampUp = 0f;
        rampUp = 0.5f;
        for (int i = 0; i < 2; i++) {
            Vector2f point = new Vector2f(loc);
            point = Misc.getPointWithinRadius(point, size * 1f);
            float s = size * 3f * (0.5f + (float) Math.random() * 0.5f);
            engine.addNebulaParticle(point, vel, s, 1.5f, rampUp, 0f, baseDuration, undercolor);
        }
    }


    /**
     * Utility class to track the data of an individual subspace rift
     */
    private static class Rift {
        Vector2f loc;
        ShipAPI source;
        float startLifetime;
        float remainingLifetime;
        float sizeMult;
        float damageMult;

        Rift(Vector2f loc, ShipAPI source, float lifetime, float sizeMult, float damageMult) {
            this.loc = loc;
            this.source = source;
            this.startLifetime = lifetime;
            this.remainingLifetime = lifetime;
            this.sizeMult = sizeMult;
            this.damageMult = damageMult;
        }

        /**
         * Advances the progress of this rift
         * @param amount Time amount to advance
         */
        public void advance(float amount) {
            CombatEngineAPI engine = Global.getCombatEngine();

            //Randomly checks if it should spawn a projectile this frame. For high spawn rates, we can even spawn multiple times per frame
            float predictedProjectileSpawnsThisFrame = RIFT_PROJECTILES_PER_SECOND * amount * getProjectileSpawnRateMult();
            while (predictedProjectileSpawnsThisFrame > Math.random()) {
                predictedProjectileSpawnsThisFrame--;
                Vector2f spawnLoc = MathUtils.getRandomPointInCircle(loc, BASE_CLOUD_SIZE*0.25f);
                float direction = MathUtils.getRandomNumberInRange(0f, 360f);
                DamagingProjectileAPI proj = (DamagingProjectileAPI)engine.spawnProjectile(source, null, RIFT_FAKE_PROJECTILE_WEAPON, spawnLoc, direction, new Vector2f(0f, 0f));
                proj.setDamageAmount(proj.getDamageAmount()*damageMult);
                proj.setFromMissile(true); // For the AI to properly recognize the threat of the projectile
            }

            //Same as the projectile spawns, but for rift clouds
            float cloudsThisFrame = RIFT_CLOUDS_PER_SECOND * amount;
            while (cloudsThisFrame > Math.random()) {
                cloudsThisFrame--;
                Vector2f spawnLoc = MathUtils.getRandomPointInCircle(loc, BASE_CLOUD_SIZE*0.25f);

                LoA_SubspaceRiftManager_Plugin.spawnCloud(spawnLoc, sizeMult*BASE_CLOUD_SIZE*MathUtils.getRandomNumberInRange(0.9f, 1.1f),
                        1f, MathUtils.getRandomNumberInRange(MIN_RIFT_CLOUD_LIFETIME, MAX_RIFT_CLOUD_LIFETIME), new Vector2f(0f, 0f));
            }

            //Same as both the above, but for spawning decorative lightning bolts
            //  Lightning bolt count scales with how many projectiles spawn per frame
            float boltsThisFrame = LIGHTNING_BOLTS_PER_SECOND * amount * getProjectileSpawnRateMult();
            while (boltsThisFrame > Math.random()) {
                boltsThisFrame--;
                Vector2f spawnLoc = MathUtils.getRandomPointInCircle(loc, BASE_CLOUD_SIZE*0.25f);
                Vector2f targetLoc = MathUtils.getPoint(spawnLoc,
                        MathUtils.getRandomNumberInRange(BASE_MIN_LIGHTNING_RANGE, BASE_MAX_LIGHTNING_RANGE)*sizeMult,
                        MathUtils.getRandomNumberInRange(0f, 360f));

                engine.spawnEmpArcVisual(spawnLoc, null, targetLoc, null,
                        MathUtils.getRandomNumberInRange(LIGHTNING_MIN_BASE_THICKNESS, LIGHTNING_MAX_BASE_THICKNESS)*sizeMult,
                        LIGHTNING_OUTER_COLOR, LIGHTNING_INNER_COLOR);
                Global.getSoundPlayer().playSound(LIGHTNING_SOUND_EFFECT, 1f, 1f, spawnLoc, new Vector2f(0f, 0f));
            }

            remainingLifetime -= amount;
        }

        /**
         * Checks whether the rift is finished and should be cleaned from memory
         * @return true if the rift should be removed from memory, false otherwise
         */
        public boolean isDone() {
            return remainingLifetime <= 0f;
        }


        /**
         * Returns the current multiplier for how fast damaging projectiles spawns from this rift
         * @return the multiplier on projectile spawn speed
         */
        public float getProjectileSpawnRateMult() {
            //Currently, only lifetime affects spawnrate.
            //  I've decided to go for a simple square-root formula for now: starts at half the lifetime, and falls off down to zero
            if (remainingLifetime < startLifetime*0.5f) {
                float lifeTimeForCalc = remainingLifetime * 2f;
                return (float)Math.sqrt(lifeTimeForCalc/startLifetime);
            }

            //Fallback: no modifier, so just return 1f
            return 1f;
        }
    }


    /**
     * Utility class extension to handle Linear rifts
     */
    private static class LinearRift extends Rift {
        float facing;
        float length;

        LinearRift(Vector2f loc, float facing, ShipAPI source, float lifetime, float length, float sizeMult, float damageMult) {
            super(loc, source, lifetime, sizeMult, damageMult);
            this.facing = facing;
            this.length = length;
        }

        /**
         * Advances the progress of this linear rift
         * @param amount Time amount to advance
         */
        @Override
        public void advance(float amount) {
            CombatEngineAPI engine = Global.getCombatEngine();

            //Randomly checks if it should spawn a projectile this frame. For high spawn rates, we can even spawn multiple times per frame
            float predictedProjectileSpawnsThisFrame = RIFT_PROJECTILES_PER_SECOND * amount * getProjectileSpawnRateMult();
            while (predictedProjectileSpawnsThisFrame > Math.random()) {
                predictedProjectileSpawnsThisFrame--;
                Vector2f spawnLoc = randomLinePos();
                float direction = MathUtils.getRandomNumberInRange(0f, 360f);
                DamagingProjectileAPI proj = (DamagingProjectileAPI)engine.spawnProjectile(source, null, RIFT_FAKE_PROJECTILE_WEAPON, spawnLoc, direction, new Vector2f(0f, 0f));
                proj.setDamageAmount(proj.getDamageAmount()*damageMult);
                proj.setFromMissile(true); // For the AI to properly recognize the threat of the projectile
            }

            //Same as the projectile spawns, but for rift clouds
            float cloudsThisFrame = LINEAR_RIFT_CLOUDS_PER_SECOND * amount;
            while (cloudsThisFrame > Math.random()) {
                cloudsThisFrame--;
                Vector2f spawnLoc = randomLinePos();

                //If we are close to fading away, we have some minor dispersal added in our facing/contrafacing direction
                Vector2f extraDispersal = new Vector2f(0f, 0f);
                if (remainingLifetime/startLifetime <= LINEAR_DISPERSAL_START_TIME_FRACTION) {
                    float dispersalMult = 1f - ((remainingLifetime/startLifetime)/LINEAR_DISPERSAL_START_TIME_FRACTION);
                    dispersalMult *= Math.random();
                    if (Math.random() < 0.5f) {
                        extraDispersal = MathUtils.getPoint(new Vector2f(0f, 0f), dispersalMult*sizeMult*LINEAR_DISPERSAL_BONUS_SPEED, facing);
                    } else {
                        extraDispersal = MathUtils.getPoint(new Vector2f(0f, 0f), dispersalMult*sizeMult*LINEAR_DISPERSAL_BONUS_SPEED, facing+180f);
                    }
                }

                LoA_SubspaceRiftManager_Plugin.spawnCloud(spawnLoc, sizeMult*BASE_CLOUD_SIZE*MathUtils.getRandomNumberInRange(0.9f, 1.1f),
                        1f, MathUtils.getRandomNumberInRange(MIN_RIFT_CLOUD_LIFETIME, MAX_RIFT_CLOUD_LIFETIME), extraDispersal);
            }

            //Same as both the above, but for spawning decorative lightning bolts
            //  Lightning bolt count scales with how many projectiles spawn per frame
            float boltsThisFrame = LIGHTNING_BOLTS_PER_SECOND * amount * getProjectileSpawnRateMult();
            while (boltsThisFrame > Math.random()) {
                boltsThisFrame--;
                Vector2f spawnLoc = randomLinePos();
                Vector2f targetLoc = MathUtils.getPoint(spawnLoc,
                        MathUtils.getRandomNumberInRange(BASE_MIN_LIGHTNING_RANGE, BASE_MAX_LIGHTNING_RANGE)*sizeMult,
                        MathUtils.getRandomNumberInRange(0f, 360f));

                engine.spawnEmpArcVisual(spawnLoc, null, targetLoc, null,
                        MathUtils.getRandomNumberInRange(LIGHTNING_MIN_BASE_THICKNESS, LIGHTNING_MAX_BASE_THICKNESS)*sizeMult,
                        LIGHTNING_OUTER_COLOR, LIGHTNING_INNER_COLOR);
                Global.getSoundPlayer().playSound(LIGHTNING_SOUND_EFFECT, 1f, 1f, spawnLoc, new Vector2f(0f, 0f));
            }

            remainingLifetime -= amount;
        }

        private Vector2f randomLinePos() {
            Vector2f start = MathUtils.getPoint(loc, length/2f, facing+180f);
            Vector2f end = MathUtils.getPoint(loc, length/2f, facing);
            return Misc.interpolateVector(start, end, (float)Math.random());
        }
    }

    /**
     * Utility class for managing an as-of-yet unconcluded Rift Detonation
     */
    private static class Detonation {
        Vector2f loc;
        ShipAPI source;
        float lifetimeOfRifts;
        float riftCount;
        float explosionRadius;
        float riftSizeMult;
        float damageMult;

        float progressToFinish = 0f;
        Detonation(Vector2f loc, ShipAPI source, float lifetime, float riftCount, float explosionRadius, float riftSizeMult, float damageMult) {
            this.loc = loc;
            this.source = source;
            this.lifetimeOfRifts = lifetime;
            this.riftCount = riftCount;
            this.explosionRadius = explosionRadius;
            this.riftSizeMult = riftSizeMult;
            this.damageMult = damageMult;
        }

        public void advance(float amount) {
            //Progress towards detonation
            progressToFinish += amount/DETONATION_TIME;

            //If we are finished, detonate
            if (progressToFinish >= 1f) {
                detonate();
                return;
            }

            //Otherwise: play a looping sound and spawn our random flashes of light
            float progressMod = Misc.interpolate(0.4f, 1f, progressToFinish); //Makes things grow somewhat over the detonation lifetime
            Global.getSoundPlayer().playLoop(DETONATION_LOOP_SOUND, this, progressMod, progressMod, loc, new Vector2f(0f, 0f));

            float predictedParticles = PRE_DETONATION_PARTICLES_PER_SECOND * amount;
            while (predictedParticles > Math.random()) {
                Global.getCombatEngine().addSmoothParticle(loc, new Vector2f(0f, 0f),
                        explosionRadius*progressMod*MathUtils.getRandomNumberInRange(PRE_DETONATION_MIN_SIZE_FACTOR, PRE_DETONATION_MAX_SIZE_FACTOR)*2f,
                        1f, MathUtils.getRandomNumberInRange(PRE_DETONATION_MIN_LIFETIME, PRE_DETONATION_MAX_LIFETIME), getRandomFlashColor());
                predictedParticles--;
            }
        }

        //Utility, to simplify getting flash colors slightly randomized
        private Color getRandomFlashColor() {
            if (Math.random() < 0.02f) {
                return DETONATION_SUB_COLOR_1;
            } else if (Math.random()*0.98f < 0.02f) {
                return DETONATION_SUB_COLOR_2;
            } else {
                return DETONATION_MAIN_COLOR;
            }
        }

        //Boom.
        public void detonate() {
            CombatEngineAPI engine = Global.getCombatEngine();
            //Spawns a small amount of extra detonations just when detonating, which are significantly large than the normal ones
            for (int i = 0; i < 3; i++) {
                engine.addSmoothParticle(loc, new Vector2f(0f, 0f), explosionRadius*MathUtils.getRandomNumberInRange(0.75f, 1f)*2f,
                        1f, MathUtils.getRandomNumberInRange(0.2f, 0.3f), DETONATION_MAIN_COLOR);
            }

            //Play our "finished detonating" sound
            Global.getSoundPlayer().playSound(DETONATION_TRIGGER_SOUND, 1f,
                    Misc.interpolate(1f, explosionRadius/ STANDARD_DETONATION_RADIUS, 0.5f), //Slightly changed volume for very big/small detonations
                    loc, new Vector2f(0f, 0f));

            //Spawns the actual rifts
            while (Math.random() < riftCount) {
                riftCount--;

                float distanceFromCenterFactor = (float)(Math.random()*Math.random());//Quadratic scaling, to get more clouds near the center
                Vector2f spawnLocation = MathUtils.getPoint(loc, explosionRadius*distanceFromCenterFactor, MathUtils.getRandomNumberInRange(0f, 360f));
                float distanceMult = 1.3f - (0.6f * distanceFromCenterFactor); // Up to +- 30% size/damage from being close/far from the center of the detonation
                spawnRift(spawnLocation, source, lifetimeOfRifts*MathUtils.getRandomNumberInRange(0.95f, 1.05f),
                        riftSizeMult*distanceMult, damageMult*distanceMult);
            }

            //Also spawn a screen-space distortion in the area
            RippleDistortion ripple = new RippleDistortion(loc, new Vector2f(0f, 0f));
            ripple.setIntensity(DETONATION_DISTORTION_INTENSITY);
            ripple.setLifetime(DETONATION_DISTORTION_DURATION);
            ripple.setAutoAnimateFrameRate(120f, 50f);
            ripple.flip(DETONATION_DISTORTION_ISFLIPPED);
            if (DETONATION_DISTORTION_ISSHRINKING) {
                ripple.setSize((DETONATION_DISTORTION_MAX_SIZE_FACTOR - DETONATION_DISTORTION_MIN_SIZE_FACTOR)*explosionRadius);
                ripple.fadeOutSize(DETONATION_DISTORTION_DURATION);
                ripple.setSize(DETONATION_DISTORTION_MAX_SIZE_FACTOR*explosionRadius);
            } else {
                ripple.setSize((DETONATION_DISTORTION_MAX_SIZE_FACTOR - DETONATION_DISTORTION_MIN_SIZE_FACTOR)*explosionRadius);
                ripple.fadeInSize(DETONATION_DISTORTION_DURATION);
                ripple.setSize(DETONATION_DISTORTION_MIN_SIZE_FACTOR*explosionRadius);
            }
            ripple.fadeOutIntensity(DETONATION_DISTORTION_DURATION);
            DistortionShader.addDistortion(ripple);
        }
    }
}
