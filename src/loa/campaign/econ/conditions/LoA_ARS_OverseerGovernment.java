package loa.campaign.econ.conditions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Stats;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import loa.ids.LoA_Ids;

//Condition for non station markets ARS decided to keep
public class LoA_ARS_OverseerGovernment extends BaseMarketConditionPlugin {

    public static float STABILITY_PENALTY = 1F;
    public static float FLEET_SIZE_PENALTY = 0.9F;
    public static float GROUND_DEFENCE_PENALTY = 0.8F;

    public static float ACCESSIBILITY_BONUS = 10F;

    @Override
    public void apply(String id) {
        market.getStability().modifyFlat(id, -STABILITY_PENALTY, Misc.ucFirst(condition.getName().toLowerCase()));
        market.getStats().getDynamic().getMod(Stats.COMBAT_FLEET_SIZE_MULT).modifyMult(getModId(), FLEET_SIZE_PENALTY, Misc.ucFirst(condition.getName().toUpperCase()));
        market.getStats().getDynamic().getMod(Stats.GROUND_DEFENSES_MOD).modifyMult(getModId(), GROUND_DEFENCE_PENALTY, Misc.ucFirst(condition.getName().toLowerCase()));

        market.getAccessibilityMod().modifyPercent(id, ACCESSIBILITY_BONUS, Misc.ucFirst(condition.getName().toLowerCase()));

        super.apply(id);
    }

    @Override
    public void unapply(String id) {
        super.unapply(id);

        market.getStability().unmodify(id);
        market.getStats().getDynamic().getMod(Stats.COMBAT_FLEET_SIZE_MULT).unmodify(id);
        market.getStats().getDynamic().getMod(Stats.GROUND_DEFENSES_MOD).unmodify(id);

        market.getAccessibilityMod().unmodify(id);
    }


    @Override
    public void advance(float amount) {
        super.advance(amount);

        if (!market.getFaction().getId().equals(LoA_Ids.LoA_Factions.ARS)) {
            market.removeSpecificCondition(condition.getIdForPluginModifications());
        }
    }


    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        super.createTooltipAfterDescription(tooltip, expanded);

        float pad = 3f;
        float opad = 10f;

        tooltip.addPara("%s stability", opad, Misc.getHighlightColor(),
                "-" + (int) STABILITY_PENALTY);

        tooltip.addPara("%s fleet size", opad, Misc.getHighlightColor(),
                "×" + String.format("%.1f", FLEET_SIZE_PENALTY));

        tooltip.addPara("%s ground defence strength", opad, Misc.getHighlightColor(),
                "×" + String.format("%.1f", GROUND_DEFENCE_PENALTY));

        tooltip.addPara("%s accessibility", opad, Misc.getHighlightColor(),
                "+" + (int) ACCESSIBILITY_BONUS + "%");;
    }
}
