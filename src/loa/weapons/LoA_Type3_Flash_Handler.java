package loa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import loa.shipsystems.LoA_Load_SubspaceSlug;

/**
 * Handles two different Muzzle Flash handlers depending on which shot the weapon fires
 * @author Nicke535
 */
public class LoA_Type3_Flash_Handler implements EveryFrameWeaponEffectPlugin {

    //Handler for firing normal shots
    private LoA_Type3_Normal_Flash normalFlash = new LoA_Type3_Normal_Flash();

    //Handler for firing subspace shots
    private LoA_Type3_Subspace_Flash subspaceFlash = new LoA_Type3_Subspace_Flash();

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (weapon.getShip().getSystem() != null && weapon.getShip().getSystem().getId().equals(LoA_Load_SubspaceSlug.SYSTEM_ID)) {
            if (weapon.getShip().getSystem().getEffectLevel() >= 1f || LoA_Load_SubspaceSlug.hasFired(weapon.getShip())) {
                subspaceFlash.advance(amount, engine, weapon);
                return;
            }
        }

        //Fallback: just use the normal flash handler
        normalFlash.advance(amount, engine, weapon);
    }
}