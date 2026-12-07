package loa.campaign.econ.conditions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.econ.MarketConditionAPI;
import com.fs.starfarer.api.campaign.econ.MarketImmigrationModifier;
import com.fs.starfarer.api.impl.campaign.econ.BaseHazardCondition;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.impl.campaign.population.PopulationComposition;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.TimeoutTracker;

//Applied by LoA_ARS_RandomMarkets_Manager
//Reduces stability -3
//Reduces accessibility -20%
//Reduces pop growth -10
//Increases hazard rating +15
public class LoA_RecentRaid extends BaseHazardCondition implements MarketImmigrationModifier {

    public static float STABILITY_PENALTY_PER_LEVEL = 1F;
    public static float ACCESSIBILITY_PENALTY_PER_LEVEL = 10F;
    public static float POP_GROWTH_PENALTY_PER_LEVEL = 5F;

    public LoA_RecentRaid() {
    }

    public static LoA_RecentRaid get(MarketAPI market) {
        return get(market, true);
    }

    public static LoA_RecentRaid get(MarketAPI market, boolean addIfNeeded) {
        MarketConditionAPI mc = market.getCondition(Conditions.RECENT_UNREST);
        if (mc == null && !addIfNeeded) return null;

        if (mc == null) {
            String id = market.addCondition(Conditions.RECENT_UNREST);
            mc = market.getSpecificCondition(id);
        }
        return (LoA_RecentRaid) mc.getPlugin();
    }

    @Override
    public void apply(String id) {
        super.apply(id);

        market.getStability().modifyFlat(id, -1 * penalty * STABILITY_PENALTY_PER_LEVEL, Misc.ucFirst(condition.getName().toLowerCase()));
        market.getAccessibilityMod().modifyPercent(id, -1 * penalty * ACCESSIBILITY_PENALTY_PER_LEVEL, Misc.ucFirst(condition.getName().toLowerCase()));
        //market.getAccessibilityMod().modifyFlat(id, -1 * penalty * ACCESSIBILITY_PENALTY_PER_LEVEL, "Recent raid");

        market.addTransientImmigrationModifier(this);
    }

    public void unapply(String id) {
        market.getStability().unmodify(id);
    }

    @Override
    public void modifyIncoming(MarketAPI market, PopulationComposition incoming) {
        incoming.add(Factions.POOR, -10f);
        incoming.getWeight().modifyFlat(getModId(), getImmigrationBonus(), Misc.ucFirst(condition.getName().toLowerCase()));
    }

    protected float getImmigrationBonus() {
        return -1 * penalty * POP_GROWTH_PENALTY_PER_LEVEL;
    }


    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        super.createTooltipAfterDescription(tooltip, expanded);


        float pad = 3f;
        float opad = 10f;

        if (Global.CODEX_TOOLTIP_MODE) {
            tooltip.addPara("A penalty to stability that goes down by %s point every three months.",
                    opad, Misc.getHighlightColor(),
                    "" + (int) STABILITY_PENALTY_PER_LEVEL);
            tooltip.addPara("A penalty to accessibility that goes down by %s points every three months.",
                    opad, Misc.getHighlightColor(),
                    "" + (int) ACCESSIBILITY_PENALTY_PER_LEVEL);
            tooltip.addPara("A penalty to population growth that goes down by %s points every three months.",
                    opad, Misc.getHighlightColor(),
                    "" + (int) POP_GROWTH_PENALTY_PER_LEVEL);
        } else {
            tooltip.addPara("%s stability. Goes down by %s point every three months.",
                    opad, Misc.getHighlightColor(),
                    "-" + (int) STABILITY_PENALTY_PER_LEVEL*penalty, "" + (int) STABILITY_PENALTY_PER_LEVEL);
            tooltip.addPara("%s accessibility. Goes down by %s points every three months.",
                    opad, Misc.getHighlightColor(),
                    "-" + (int) ACCESSIBILITY_PENALTY_PER_LEVEL*penalty, "" + (int) ACCESSIBILITY_PENALTY_PER_LEVEL);
            tooltip.addPara("%s population growth. Goes down by %s points every three months.",
                    opad, Misc.getHighlightColor(),
                    "-" + (int) POP_GROWTH_PENALTY_PER_LEVEL, "" + (int) POP_GROWTH_PENALTY_PER_LEVEL);


            if(untilDecrease > 0){
                tooltip.addPara("%s days until next decrease.",
                        opad, Misc.getHighlightColor(),
                        "" + (int) untilDecrease);
            }
        }

    }

    public static float DECREASE_DAYS = 10f;

    protected int penalty = 3;
    protected float untilDecrease = DECREASE_DAYS;
    protected TimeoutTracker<String> reasons = new TimeoutTracker<String>();

    public void add(int stability, String reason) {
        penalty += stability;
        float dur = reasons.getRemaining(reason) + stability * DECREASE_DAYS;
        reasons.add(reason, dur);
    }

    public void counter(int points, String reason) {
        points = Math.min(points, penalty);
        penalty -= points;
        if (penalty < 0) penalty = 0;
        float dur = reasons.getRemaining(reason) + points * DECREASE_DAYS;
        reasons.add(reason, dur);
    }

    @Override
    public void advance(float amount) {
        super.advance(amount);

        float days = Misc.getDays(amount);
        //days *= 100000f;
        reasons.advance(days);

        if (penalty > 0) {
            untilDecrease -= days;
            if (untilDecrease <= 0) {
                penalty--;
                if (penalty < 0) penalty = 0;
                untilDecrease = DECREASE_DAYS;
            }
        }
        if (penalty <= 0) {
            market.removeSpecificCondition(condition.getIdForPluginModifications());
        }
    }

    @Override
    public void createTooltip(TooltipMakerAPI tooltip, boolean expanded) {
        super.createTooltip(tooltip, expanded);
    }



    @Override
    public boolean isTransient() {
        return false;
    }

    public void setPenalty(int penalty) {
        this.penalty = penalty;
    }


}
