package loa.campaign.colonial.military;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import loa.ids.LoA_Ids.LoA_Factions;
import loa.ids.LoA_Ids.LoA_Settings;
import loa.LoA_ModPlugin;
import loa.campaign.colonial.LoA_ColonialDevEventScript;
import loa.campaign.colonial.LoA_ColonialDevelopmentTracker;
import data.scripts.util.MagicSettings;
import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_TotalWarEvent implements LoA_ColonialDevEventScript {


    @Override
    public boolean isReady() {
        return LoA_ColonialDevelopmentTracker.getXenoRelations() < -RepLevel.getT4();
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        List<String> excludedFactions = MagicSettings.getList(LoA_Settings.MAGIC_ID,
                    LoA_Settings.TOTAL_WAR_EXCLUDED_FACTIONS);

        // Set colonial rep with vanilla factions to -100
        for (FactionAPI faction : Global.getSector().getAllFactions()) {
            if (excludedFactions.contains(faction.getId())) continue;

            faction.setRelationship(LoA_Factions.COLONY, -1f);
            faction.setRelationship(LoA_Factions.HAMMER, -1f);
            faction.setRelationship(LoA_Factions.SKAILAR, -1f);
        }

        // Lock it in for Nexerelin
        if (LoA_ModPlugin.isExerelin) {

        }

        // Start hostilities script
    }

}
