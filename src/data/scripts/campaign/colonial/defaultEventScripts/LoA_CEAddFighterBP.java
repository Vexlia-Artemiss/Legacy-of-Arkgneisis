package data.scripts.campaign.colonial.defaultEventScripts;

import com.fs.starfarer.api.Global;
import data.ids.LoA_Ids;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;

/**
 * Author: SafariJohn
 */
public class LoA_CEAddFighterBP implements LoA_ColonialDevEventScript {
    private final String id;

    public LoA_CEAddFighterBP(String id) {
        this.id = id;
    }

    @Override
    public boolean isReady() {
        return !isDone();
    }

    @Override
    public void startEvent() {
        Global.getSector().getFaction(LoA_Ids.LoA_Factions.COLONY).addKnownFighter(id, true);
    }

    @Override
    public boolean isDone() {
        return Global.getSector().getFaction(LoA_Ids.LoA_Factions.COLONY).knowsFighter(id);
    }
}

