package data.scripts.campaign.anarakaadIntroduction;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.util.Misc;

/**
 * Author: SafariJohn
 */
public class LoA_FirstContactNewsDelayer implements EveryFrameScript {

    private boolean done;
    private float delay;

    public LoA_FirstContactNewsDelayer(float delay) {
        done = false;
        this.delay = delay;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean runWhilePaused() {
        return false;
    }

    @Override
    public void advance(float amount) {
        float days = Misc.getDays(amount);
        delay -= days;

        if (delay <= 0) {
            done = true;

            // Queue news intel
            Global.getSector().getIntelManager().queueIntel(new LoA_FirstContactNewsIntel());
        }
    }

}
