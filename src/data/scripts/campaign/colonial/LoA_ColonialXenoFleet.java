package data.scripts.campaign.colonial;

import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.util.Misc;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Triggers;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialXenoFleet implements EveryFrameScript {

    @Override
    public boolean isDone() {
        return false;
    }

    @Override
    public boolean runWhilePaused() {
        return false;
    }

    @Override
    public void advance(float amount) {
        for (LocationAPI loc : Global.getSector().getAllLocations()) {
            for (CampaignFleetAPI fleet : loc.getFleets()) {
                if (LoA_Factions.ARKARANS.contains(fleet.getFaction().getId())
                            && !Misc.getDefeatTriggers(fleet, true).contains(LoA_Triggers.DEFEAT_TRIGGER)) {
                    Misc.addDefeatTrigger(fleet, LoA_Triggers.DEFEAT_TRIGGER);
                }
            }
        }

    }

}
