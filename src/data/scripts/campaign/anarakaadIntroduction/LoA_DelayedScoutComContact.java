package data.scripts.campaign.anarakaadIntroduction;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import data.ids.LoA_MemFlags;
import static data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript.COM_DELAY_MIN;
import static data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript.COM_DELAY_MAX;
import static data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript.SCOUT_DEST_ENTITY_ID;
import static data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript.SCOUT_DEST_SYSTEM;
import java.util.Random;

/**
 * Author: SafariJohn
 */
public class LoA_DelayedScoutComContact implements EveryFrameScript {
    private float delay;
    private boolean done;

    public LoA_DelayedScoutComContact() {
        delay = COM_DELAY_MIN + new Random().nextFloat() * (COM_DELAY_MAX - COM_DELAY_MIN);
        done = delay <= 0;
    }

    @Override
    public void advance(float amount) {
        if (Global.getSector().isPaused()) return;

        delay -= amount;

        if (delay <= 0) {
            done = true;

            SectorEntityToken colony = Global.getSector()
                        .getStarSystem(SCOUT_DEST_SYSTEM)
                        .getEntityById(SCOUT_DEST_ENTITY_ID);
            colony.getMemoryWithoutUpdate().set(LoA_MemFlags.CFC_CAN_MEET_SCOUT_COM, true);
        }
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean runWhilePaused() {
        return false;
    }

}
