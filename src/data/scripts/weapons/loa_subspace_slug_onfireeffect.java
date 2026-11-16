package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.util.Misc;
import data.scripts.plugins.LoA_SubspaceRiftManager_Plugin;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Uses the new OnFireEffect interface to handle the projectile effects of the Subspace Slug
 * Note that OnFireEffect does NOT run when script-spawned
 * @author Nicke535
 */
public class loa_subspace_slug_onfireeffect implements OnFireEffectPlugin {
    //Determines the average distance the projectile has to travel to spawn a new rift. Measured in SU
    public static final float SPAWN_DISTANCE_INTERVAL = 15f;

    //How "long" each rift is (as these rifts are linear-shaped rather than simply a spot)
    public static final float TRAIL_LENGTH_PER_PIECE = 75f;

    //How long the rift trail formed by the projectile stays open
    public static final float TRAIL_LIFETIME = 10f;

    //How long it takes for the trail to fully "fade in" (similar to how a projectile "fades out" near a lifetime, except this is at the start of its lifetime)
    public static final float TRAIL_FADE_IN_TIME = 0.3f;

    //Multiplier on rift size and damage when spawned by the projectile's trail, compared to the "standard" size and damage set in loa_subspace_rift_manager
    public static final float TRAILS_RIFT_SIZE_MULT = 0.8f;
    public static final float TRAILS_RIFT_DAMAGE_MULT = 0.4f;

    //How large the shield-hit Subspace Rift Detonation should be in radius
    public static final float DETONATION_RADIUS = 400f;

    //How many rifts are spawned by a shield-hit Subspace Rift Detonation
    public static final float DETONATION_RIFT_COUNT = 40f;

    //How long the rifts spawned by a shield-hit detonation should last, approximately
    public static final float DETONATION_LIFETIME = 15f;

    //Multiplier on rift size and damage when spawned by the projectile's "detonation" [shield hit], compared to the "standard" size and damage set in loa_subspace_rift_manager
    public static final float DETONATION_SIZE_MULT = 1f;
    public static final float DETONATION_DAMAGE_MULT = 1f;

    //Damage dealt for each instance of piercing damage by the projectile, as a factor of its "real" damage
    //0.1f would for example be 10% of the projectile's damage per hit
    public static final float PIERCE_DAMAGE_FACTOR = 0.33f;

    //Determines how far the projectile should travel, approximately, between each "pierce damage tick"
    // For comparison, 50f is the approximate value of both the Aarondight and the Nidhoggr
    public static final float PIERCE_COOLDOWN_DISTANCE = 25f;

    //Sound to play while piercing a target's armor (should be loopable, as it plays on a loop)
    public static final String PIERCE_SOUND = "loa_hyperslug_penetrate";

    //Color of the mini-explosions spawned as we pierce the target. Should probably match the projectile color, with some alpha
    public static final Color PIERCE_COLOR = new Color(214, 0, 215, 150);

    @Override
    public void onFire(DamagingProjectileAPI projectile, WeaponAPI weapon, CombatEngineAPI engine) {
        //Simply add our subspace trail effect on firing, and make our projectile non-colliding
        projectile.setCollisionClass(CollisionClass.NONE); //Note: GAS_CLOUD is modding convention for a non-colliding projectile that the AI should treat as though it had collision
        new SubspaceTrailEffect(engine, projectile);
    }


    /**
     * Utility class for managing a single subspace trail. Also registers when an explosion should be triggered
     * Self-adds itself to the combat engine
     *
     * HEAVILY based on the Nidhoggr Armor Piercing plugin by MShadowy
     * @author Nicke535
     * @author MShadowy
     */
    private static class SubspaceTrailEffect extends BaseEveryFrameCombatPlugin {
        private DamagingProjectileAPI proj;
        private Vector2f lastFramePos;
        private float timeSpentFading = 0f;
        private float fadeInTime = 0f;

        //Pierce variables
        private float damagePerHit;
        private float empPerHit;

        SubspaceTrailEffect(CombatEngineAPI engine, DamagingProjectileAPI proj) {
            this.proj = proj;
            lastFramePos = new Vector2f(proj.getLocation());
            damagePerHit = proj.getDamageAmount()*PIERCE_DAMAGE_FACTOR;
            empPerHit = proj.getEmpAmount()*PIERCE_DAMAGE_FACTOR;
            engine.addPlugin(this);
        }

        @Override
        public void advance(float amount, List<InputEventAPI> events) {
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine.isPaused()) { return; }

            //First: are we supposed to disappear? If we're faded out completely or are not loaded in the engine, the script should end here
            if (timeSpentFading > proj.getProjectileSpec().getFadeTime() ||
                !engine.isEntityInPlay(proj)) {
                engine.removePlugin(this);
                return;
            }


            float fadeMult = 1f;
            if (proj.isFading()) {
                timeSpentFading += amount;
                fadeMult = 1f - (timeSpentFading/proj.getProjectileSpec().getFadeTime());
                fadeMult = Math.min(1f, Math.max(0f, fadeMult));
            } else if (fadeInTime < TRAIL_FADE_IN_TIME) {
                fadeInTime += amount;
                fadeMult = (fadeInTime/TRAIL_FADE_IN_TIME);
                fadeMult = Math.min(1f, Math.max(0f, fadeMult));
            }

            //Check how far we've traveled, as that affects spawn rate this frame
            float distanceThisFrame = MathUtils.getDistance(lastFramePos, proj.getLocation());
            distanceThisFrame *= fadeMult;

            //Randomly spawn our rifts in our path
            float distanceForSpawning = distanceThisFrame;
            while (distanceForSpawning > SPAWN_DISTANCE_INTERVAL * Math.random()) {
                Vector2f spawnLoc = Misc.interpolateVector(lastFramePos, new Vector2f(proj.getLocation()), (float)Math.random());
                float spawnDirection = VectorUtils.getAngle(lastFramePos, new Vector2f(proj.getLocation()));
                LoA_SubspaceRiftManager_Plugin.spawnLinearRift(spawnLoc, spawnDirection, proj.getSource(), TRAIL_LIFETIME,
                        TRAIL_LENGTH_PER_PIECE, TRAILS_RIFT_SIZE_MULT*fadeMult, TRAILS_RIFT_DAMAGE_MULT*fadeMult);
                distanceForSpawning -= SPAWN_DISTANCE_INTERVAL;
            }

            //Also handles our piercing logic
            handlePiercing(amount, distanceThisFrame);

            //Finally, update position
            lastFramePos = new Vector2f(proj.getLocation());
        }


        // ---- Copied and modified from the Nidhoggr Lance ----

        //Sound that happens when the projectile impacts a shield and detonates
        private static final String SHIELD_HIT_SOUND = "hit_shield_heavy_energy";

        //*******************
        // RENDERING & SOUNDS
        //********************

        //Utility function, deals all remaining damage to the target's shield
        private static void hitShield(SubspaceTrailEffect instance, CombatEntityAPI target,
                               float speed, float amount) {
            CombatEngineAPI engine = Global.getCombatEngine();
            float damage = instance.proj.getDamageAmount();
            float empDamage = instance.proj.getEmpAmount();

            engine.applyDamage(target, new Vector2f(instance.proj.getLocation()),
                    damage,
                    instance.proj.getDamageType(),
                    empDamage,
                    false, false, instance.proj.getSource(),
                    false);

            // Render the hit
            engine.spawnExplosion(new Vector2f(instance.proj.getLocation()), target.getVelocity(), PIERCE_COLOR, speed * amount, 1f);
            // Play shield-hit sound
            Global.getSoundPlayer().playSound(SHIELD_HIT_SOUND, 1f, 1f, new Vector2f(instance.proj.getLocation()), target.getVelocity());
        }

        //Utility function, triggers a single shield hit on the the target. Intended for fighters
        private static void hitFighterShield(SubspaceTrailEffect instance, CombatEntityAPI target,
                                      float speed, float amount) {
            CombatEngineAPI engine = Global.getCombatEngine();
            float damage = instance.damagePerHit;
            float empDamage = instance.empPerHit;

            engine.applyDamage(target, new Vector2f(instance.proj.getLocation()),
                    damage,
                    instance.proj.getDamageType(),
                    empDamage,
                    false, false, instance.proj.getSource(),
                    false);

            // Render the hit
            engine.spawnExplosion(new Vector2f(instance.proj.getLocation()), target.getVelocity(), PIERCE_COLOR, speed * amount, 1f);
        }

        //Utility function, triggers a single hull hit on the target
        private static void hitHullPierced(SubspaceTrailEffect instance, CombatEntityAPI target,
                                    float speed, float amount) {
            CombatEngineAPI engine = Global.getCombatEngine();
            float damage = instance.damagePerHit;
            float empDamage = instance.empPerHit;

            // Deal damage
            engine.applyDamage(target, new Vector2f(instance.proj.getLocation()),
                    damage,
                    instance.proj.getDamageType(),
                    empDamage,
                    true, false, instance.proj.getSource(),
                    false);

            // Render the hit
            engine.spawnExplosion(new Vector2f(instance.proj.getLocation()), target.getVelocity(), PIERCE_COLOR, speed * amount * 2f, .5f);
        }


        //*********************
        // PROJECTILE PIERCE LOGIC
        //**********************

        private void handlePiercing(float amount, float distanceTraveled) {
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine.isPaused()) {
                return;
            }
            boolean anyPierceHit = false; //Whether we impacted any hull [or fighter shield] and should thus play our looping hull hit sound. Ignore missiles for this, that'd be weird
            
            //Reduce all cooldowns based on distance traveled, and clean up if any of them are no longer valid
            tickHitCooldowns(distanceTraveled);
            cleanHitCooldowns();

            // Iterate over all nearby missiles
            List<MissileAPI> missiles = new ArrayList<>(CombatUtils.getMissilesWithinRange(proj.getLocation(), proj.getCollisionRadius() + 5f));
            for (MissileAPI entity : missiles) {
                if (entity.getCollisionClass() == CollisionClass.NONE) { continue; }
                if (isHitCooldownActive(entity)) continue;

                if (CollisionUtils.isPointWithinBounds(proj.getLocation(), entity)) {
                    engine.applyDamage(entity, entity.getLocation(),
                            damagePerHit, DamageType.ENERGY,
                            empPerHit, true, false,
                            proj.getSource(), false);
                }
            }


            // Get all ships close enough to be collidable
            List<ShipAPI> ships = new ArrayList<>(CombatUtils.getShipsWithinRange(proj.getLocation(), proj.getCollisionRadius() + 5f));
            // Would be nice to sort here so stuff gets hit closest
            // to farthest instead of top-bottom left-right

            // -- Fighter iterations
            // Check for shield hits on fighters
            for (CombatEntityAPI entity : ships) {
                if (entity.getCollisionClass() == CollisionClass.NONE) { continue; }
                ShipAPI ship = (ShipAPI) entity;
                if (!ship.isFighter()) continue;

                //To properly play looping sound, we need to run the hit detection every frame, but only deal damage on a cooldown
                if (CollisionUtils.isPointWithinBounds(proj.getLocation(), entity)) {
                    anyPierceHit = true;
                    if (isHitCooldownActive(ship)) continue;

                    float speed = proj.getVelocity().length();
                    startHitCooldown(ship);
                    hitFighterShield(this, entity, speed, amount);
                }
            }

            // Check for hull hits on fighters
            for (CombatEntityAPI entity : ships) {
                if (entity.getCollisionClass() == CollisionClass.NONE) {
                    continue;
                }

                ShipAPI ship = (ShipAPI) entity;
                if (!ship.isFighter()) continue;

                //To properly play looping sound, we need to run the hit detection every frame, but only deal damage on a cooldown
                if (CollisionUtils.isPointWithinBounds(proj.getLocation(), entity)) {
                    anyPierceHit = true;
                    if (isHitCooldownActive(ship)) continue;

                    // Calculate projectile speed
                    float speed = proj.getVelocity().length();

                    // Deal damage
                    hitHullPierced(this, entity, speed, amount);
                    startHitCooldown(ship);
                }
            }


            // -- Ship/wreck iterations
            // Check for a shield hit
            for (CombatEntityAPI entity : ships) {
                if (entity.getCollisionClass() == CollisionClass.NONE) {
                    continue;
                }

                ShipAPI ship = (ShipAPI) entity;
                if (ship == proj.getSource()) continue;
                if (ship.isFighter()) continue;
                if (isHitCooldownActive(ship)) continue;

                if (isShieldHit(entity, proj)) {
                    float speed = proj.getVelocity().length();

                    // The shield is hit, so we break immediately and start to trigger a subspace rift detonation
                    hitShield(this, entity, speed, amount);
                    LoA_SubspaceRiftManager_Plugin.spawnRiftDetonation(new Vector2f(proj.getLocation()), null, DETONATION_LIFETIME,
                            DETONATION_RIFT_COUNT, DETONATION_RADIUS, DETONATION_SIZE_MULT, DETONATION_DAMAGE_MULT);
                    endPiercingShot();
                    return;
                }
            }

            // Check for a hull hit on a station/ship module
            for (CombatEntityAPI entity : ships) {
                if (entity.getCollisionClass() == CollisionClass.NONE) {
                    continue;
                }

                ShipAPI ship = (ShipAPI) entity;

                if (ship.isFighter()) continue;
                if (!ship.isStationModule()) continue;
                if (ship.getParentStation() == proj.getSource()) continue;
                if (ship == proj.getSource()) continue;

                //To properly play looping sound, we need to run the hit detection every frame, but only deal damage on a cooldown
                if (CollisionUtils.isPointWithinBounds(proj.getLocation(), entity)) {
                    anyPierceHit = true;
                    if (isHitCooldownActive(ship)) continue;

                    // Calculate projectile speed
                    float speed = proj.getVelocity().length();

                    // Dealing damage
                    startHitCooldown(ship);
                    startHitCooldown(ship.getParentStation()); //We get cooldown against the main ship as well as the module

                    hitHullPierced(this, entity, speed, amount);
                }
            }

            // Check for a hull hit on a ship
            for (CombatEntityAPI entity : ships) {
                if (entity.getCollisionClass() == CollisionClass.NONE) {
                    continue;
                }

                ShipAPI ship = (ShipAPI) entity;

                if (ship.isFighter()) continue;
                if (ship.isStationModule()) continue;
                if (ship == proj.getSource()) continue;

                //To properly play looping sound, we need to run the hit detection every frame, but only deal damage on a cooldown
                if (CollisionUtils.isPointWithinBounds(proj.getLocation(), entity)) {
                    anyPierceHit = true;
                    if (isHitCooldownActive(ship)) continue;

                    // Calculate projectile speed
                    float speed = proj.getVelocity().length();

                    // Dealing damage
                    startHitCooldown(ship);

                    hitHullPierced(this, entity, speed, amount);
                }
            }

            // Iterate over asteroids
            List<CombatEntityAPI> asteroids = new ArrayList<>();
            asteroids.addAll(CombatUtils.getAsteroidsWithinRange(proj.getLocation(), proj.getCollisionRadius() + 5f));

            for (CombatEntityAPI entity : asteroids) {
                if (entity.getCollisionClass() == CollisionClass.NONE) {
                    continue;
                }

                //To properly play looping sound, we need to run the hit detection every frame, but only deal damage on a cooldown
                if (CollisionUtils.isPointWithinBounds(proj.getLocation(), entity)) {
                    anyPierceHit = true;
                    if (isHitCooldownActive(entity)) continue;

                    // Calculate projectile speed
                    float speed = proj.getVelocity().length();

                    // Dealing damage
                    startHitCooldown(entity);

                    hitHullPierced(this, entity, speed, amount);
                    if (entity.getHitpoints() > 0) {
                        startHitCooldown(entity);
                    }
                }
            }

            //If we "hit" any piercable target[ignoring cooldown], we play our looping pierce sound
            if (anyPierceHit) {
                Global.getSoundPlayer().playLoop(PIERCE_SOUND, proj, 1f, 1f, new Vector2f(proj.getLocation()), new Vector2f(0f, 0f));
            }
        }

        //Mini-utility-functions/variables, modified from the Nidhoggr implementation
        private Map<CombatEntityAPI, Float> hitCooldowns = new HashMap<>();
        private void tickHitCooldowns(float distance) {
            for (CombatEntityAPI entity : hitCooldowns.keySet()) {
                hitCooldowns.put(entity, hitCooldowns.get(entity)-distance);
            }
        }
        private void cleanHitCooldowns() {
            CombatEngineAPI engine = Global.getCombatEngine();
            List<CombatEntityAPI> toRemove = new LinkedList<>();
            for (CombatEntityAPI entity : hitCooldowns.keySet()) {
                if (!engine.isEntityInPlay(entity)
                    || hitCooldowns.get(entity) <= 0f) {
                    toRemove.add(entity);
                }
            }
            for (CombatEntityAPI entity : toRemove) {
                hitCooldowns.remove(entity);
            }
        }
        private static boolean isShieldHit(CombatEntityAPI entity, DamagingProjectileAPI proj) {
            return entity.getShield() != null && entity.getShield().isOn()
                    && entity.getShield().isWithinArc(proj.getLocation())
                    && entity.getShield().getRadius() >= MathUtils.getDistance(proj.getLocation(), entity.getShield().getLocation());
        }
        private boolean isHitCooldownActive(CombatEntityAPI entity) {
            return hitCooldowns.containsKey(entity);
        }
        private void startHitCooldown(CombatEntityAPI entity) {
            hitCooldowns.put(entity, PIERCE_COOLDOWN_DISTANCE);
        }
        private void endPiercingShot() {
            Global.getCombatEngine().removeEntity(proj);
        }
    }
}
