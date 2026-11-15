package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;

public class loa_subspace_slug_deco_glow implements EveryFrameWeaponEffectPlugin
{
    private float factor = 0f;

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon)
    {
        if (engine.isPaused()) {
            return;
        }

        ShipAPI ship = weapon.getShip();

        if (!ship.isAlive()
            || ship.getSystem().getEffectLevel() <= 0f) {
            weapon.getAnimation().setAlphaMult(0f);
            weapon.getAnimation().setFrame(0);
            return;
        }

        float alpha = ship.getSystem().getEffectLevel();

        weapon.getAnimation().setAlphaMult(alpha);
        weapon.getSprite().setAdditiveBlend();
        weapon.getAnimation().setFrame(1);
    }
}