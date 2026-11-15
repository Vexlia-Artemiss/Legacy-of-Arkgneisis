package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import org.lwjgl.util.vector.Vector2f;

public class loa_warpshot_sound implements OnHitEffectPlugin {

    private static final String SOUND_ID = "loa_warpshothit";

    @Override
    public void onHit(DamagingProjectileAPI projectile, CombatEntityAPI target, Vector2f point, boolean shieldHit, ApplyDamageResultAPI damageResult, CombatEngineAPI engine) {
        if (point != null && !shieldHit) {
            Global.getSoundPlayer().playSound(SOUND_ID, 1f, 1f, point, new Vector2f(0f, 0f));
        }
    }
}
