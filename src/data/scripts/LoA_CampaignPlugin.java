package data.scripts;

import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.BaseCampaignPlugin;
import com.fs.starfarer.api.campaign.InteractionDialogPlugin;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript;
import data.scripts.campaign.anarakaadIntroduction.LoA_FirstContactPlugin;

/**
 * Author: SafariJohn
 */
public class LoA_CampaignPlugin extends BaseCampaignPlugin {

    @Override
    public String getId() {
        return "loa_campaignPlugin";
    }

    @Override
    public PluginPick<InteractionDialogPlugin> pickInteractionDialogPlugin(SectorEntityToken interactionTarget) {
        // Encounter plugin for Colonial first contact scout
        if (interactionTarget.getId().equals(LoA_ColonialFirstContactScript.SCOUT_ID)) {
            return new PluginPick<InteractionDialogPlugin>(new LoA_FirstContactPlugin(), PickPriority.MOD_SPECIFIC);
        }
        return null;
    }

}
