package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import data.scripts.shipsystems.loa_load_subspace_slug;
import org.lwjgl.util.vector.Vector2f;

/**
 * Checks if the projectile should be replaced by a shipsystem, and if so, replaces it
 * Also handles sound, so it doesn't need to play a sound "overlayed" with a default
 * @author Nicke535
 */
public class loa_type3_shell_onfireeffect implements OnFireEffectPlugin {
    //The sound to play when firing the weapon normally. If you use this and make the weapon "silent"in the .wpn file,
    // it can use a completely different sound for normal shots and special shots, instead of only using an overlay
    //      Set to null to disable playing this sound, in case you want to use the overlay method instead
    private static final String STANDARD_SOUND = null;

    //The sound to play when firing a Subspace Slug rather than the normal shot
    private static final String SUBSPACE_SLUG_SOUND = "loa_hyperslug_overlay";

    @Override
    public void onFire(DamagingProjectileAPI projectile, WeaponAPI weapon, CombatEngineAPI engine) {
        if (weapon != null && weapon.getShip() != null && weapon.getShip().getSystem() != null) {
            //Check that our system is the system we want to check for...
            if (weapon.getShip().getSystem().getId().equals(loa_load_subspace_slug.SYSTEM_ID)) {
                //Check the charge level: anything above 0 means the system is active and we should replace our projectile (as well as register that we have fired)
                if (weapon.getShip().getSystem().getEffectLevel() > 0f) {
                    DamagingProjectileAPI newProj = (DamagingProjectileAPI)engine.spawnProjectile(weapon.getShip(), weapon, loa_load_subspace_slug.SUBSPACE_SLUG_WEAPON_ID,
                            new Vector2f(projectile.getLocation()), projectile.getFacing(), new Vector2f(weapon.getShip().getVelocity()));
                    engine.removeEntity(projectile);
                    loa_load_subspace_slug.registerFiring(weapon.getShip());
                    Global.getSoundPlayer().playSound(SUBSPACE_SLUG_SOUND, 1f, 1f, newProj.getLocation(), new Vector2f(0f, 0f));

                    new loa_subspace_slug_onfireeffect().onFire(newProj, weapon, engine);
                    return;
                }
            }
        }

        if (STANDARD_SOUND != null) {
            Global.getSoundPlayer().playSound(STANDARD_SOUND, 1f, 1f, projectile.getLocation(), new Vector2f(0f, 0f));
        }
    }
}
