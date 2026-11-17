package loa.weapons.missile_ai;

import com.fs.starfarer.api.combat.MissileAIPlugin;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipCommand;

public class LoA_Asteroid_AI implements MissileAIPlugin {

    private final MissileAPI missile;

    public LoA_Asteroid_AI(MissileAPI missile) {
        this.missile = missile;
    }

    @Override
    public void advance(float amount) {
        missile.giveCommand(ShipCommand.TURN_LEFT);
    }
}