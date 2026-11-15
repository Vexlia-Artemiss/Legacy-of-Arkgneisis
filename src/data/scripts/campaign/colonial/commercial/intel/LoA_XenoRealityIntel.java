package data.scripts.campaign.colonial.commercial.intel;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.comm.IntelInfoPlugin;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import data.ids.LoA_Ids;
import data.ids.LoA_Ids.LoA_Categories;
import data.ids.LoA_Ids.LoA_Conditions;

/**
 * Author: SafariJohn
 */
public class LoA_XenoRealityIntel extends BaseIntelPlugin {
    public static final String INTEL_NAME = "Arkaran reality";

    @Override
    public String getIcon() {
        return Global.getSettings().getSpriteName(LoA_Categories.CONDITION_ICONS,
                    LoA_Conditions.ARKARAN_REALITY_ICON);
    }

    @Override
    protected String getName() {
        return INTEL_NAME;
    }

    @Override
    public void createIntelInfo(TooltipMakerAPI info, IntelInfoPlugin.ListInfoMode mode) {
        info.addPara(BULLET + "Arkaran mania and xenophobia declines", 0);
    }

    @Override
    public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
        float opad = 10f;

        FactionAPI faction = Global.getSector().getFaction(LoA_Ids.LoA_Factions.COLONY);
        info.addImage(faction.getLogo(), width, 128, opad);

        info.addPara(BULLET + "Arkaran mania and xenophobia has "
                    + "declined. Arkaran deli meats, "
                    + "arkaran abductees, and Persean media "
                    + "are no longer in high demand.", opad);
    }

}
