package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.shipsystems.loa_load_subspace_slug;

/**
 * Handles two different Muzzle Flash handlers depending on which shot the weapon fires
 * @author Nicke535
 */
public class loa_type3_flash_handler implements EveryFrameWeaponEffectPlugin {

    //Handler for firing normal shots
    private loa_type3_normal_flash normalFlash = new loa_type3_normal_flash();

    //Handler for firing subspace shots
    private loa_type3_subspace_flash subspaceFlash = new loa_type3_subspace_flash();

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (weapon.getShip().getSystem() != null && weapon.getShip().getSystem().getId().equals(loa_load_subspace_slug.SYSTEM_ID)) {
            if (weapon.getShip().getSystem().getEffectLevel() >= 1f || loa_load_subspace_slug.hasFired(weapon.getShip())) {
                subspaceFlash.advance(amount, engine, weapon);
                return;
            }
        }

        //Fallback: just use the normal flash handler
        normalFlash.advance(amount, engine, weapon);
    }
}