package data.scripts.campaign.colonial.pirate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import data.ids.LoA_Ids.LoA_Factions;
import data.scripts.al_ArkgneisisModPlugin;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.LoA_ColonialDevelopmentTracker;

/**
 * Author: SafariJohn
 */
public class LoA_PirateRepLockCooperativeEvent implements LoA_ColonialDevEventScript {

    @Override
    public boolean isReady() {
        return LoA_ColonialDevelopmentTracker.getXenoRelations() >= 0f;
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        // Set colonial pirate and vanilla pirate rep to +100
        Global.getSector().getFaction(LoA_Factions.PIRATES)
                    .setRelationship(Factions.PIRATES, 1f);

        // Lock it in for Nexerelin
        if (al_ArkgneisisModPlugin.isExerelin) {

        }
    }

}
