package data.scripts.campaign.econ.conditions;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import data.ids.LoA_Ids.LoA_Categories;
import data.ids.LoA_Ids.LoA_Commodities;
import data.ids.LoA_Ids.LoA_Conditions;

import java.awt.Color;
import java.util.Arrays;
import java.util.Map;

/**
 * Author: SafariJohn
 */
public class LoA_ArkaranReaction extends BaseMarketConditionPlugin {
    public static final int DELI_MEAT_MOD = -3;
    public static final int ABDUCTEES_MOD = -5;
    public static final int PERSEAN_MEDIA_MOD = -1;

    @Override
    public void apply(String id) {
        if (!isMania() && !isPhobia()) return;

        if (isMania()) {
            LoA_ArkaranMajority.supply(id, market, Industries.POPULATION,
                        LoA_Commodities.PERSEAN_MEDIA, Commodities.CREW, PERSEAN_MEDIA_MOD);
        }


        if (isReality()) return;

        if (isMania()) {
            LoA_ArkaranMajority.demand(id, market, Industries.POPULATION,
                        LoA_Commodities.ARKARAN_DELI, Commodities.CREW, DELI_MEAT_MOD);
        }

        if (isPhobia()) {
            LoA_ArkaranMajority.demand(id, market, Industries.MILITARYBASE,
                        LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);
            LoA_ArkaranMajority.demand(id, market, Industries.HIGHCOMMAND,
                        LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);
            LoA_ArkaranMajority.demand(id, market, "lionsguard",
                        LoA_Commodities.ARKARAN_ABDUCTEES, Commodities.CREW, ABDUCTEES_MOD);
        }


    }

    @Override
    public void unapply(String id) {
        LoA_ArkaranMajority.unsupply(id, market, Industries.POPULATION, LoA_Commodities.PERSEAN_MEDIA);

        LoA_ArkaranMajority.undemand(id, market, Industries.POPULATION, LoA_Commodities.ARKARAN_DELI);

        LoA_ArkaranMajority.undemand(id, market, Industries.MILITARYBASE, LoA_Commodities.ARKARAN_ABDUCTEES);
        LoA_ArkaranMajority.undemand(id, market, Industries.HIGHCOMMAND, LoA_Commodities.ARKARAN_ABDUCTEES);
        LoA_ArkaranMajority.undemand(id, market, "lionsguard", LoA_Commodities.ARKARAN_ABDUCTEES);
    }

    @Override
    public String getName() {
        if (isReality()) {
            return "Arkaran Reality";
        }
        if (isMania()) {
            return "Arkaran Mania";
        }
        if (isPhobia()) {
            return "Arkaran Xenophobia";
        }

        return "Arkaran Reality";
    }

    @Override
    public void createTooltip(TooltipMakerAPI tooltip, boolean expanded) {
		float opad = 10f;

		Color color = market.getTextColorForFactionOrPlanet();
		tooltip.addTitle(condition.getName(), color);

		String text = getDesc();
		Map<String, String> tokens = getTokenReplacements();
		if (tokens != null) {
			for (String token : tokens.keySet()) {
				String value = tokens.get(token);
				text = text.replaceAll("(?s)\\" + token, value);
			}
		}

		if (!text.isEmpty()) {
			LabelAPI body = tooltip.addPara(text, opad);
			if (getHighlights() != null) {
				if (getHighlightColors() != null) {
					body.setHighlightColors(getHighlightColors());
				} else {
					body.setHighlightColor(Misc.getHighlightColor());
				}
				body.setHighlight(getHighlights());
			}
		}

		createTooltipAfterDescription(tooltip, expanded);
    }

    private String getDesc() {
        if (isManiaReality()) return "mania-reality desc";
        if (isReality()) return "reality desc";
        if (isMania()) return "mania desc";
        if (isPhobia()) return "phobia desc";

        return condition.getSpec().getDesc();
    }

    @Override
    public String[] getHighlights() {
        if (isManiaReality()) {
        }

        if (isReality()) {

        }

        if (isMania()) {

        }

        if (isPhobia()) {

        }

        return null;
    }

    @Override
    public Color[] getHighlightColors() {
		String [] highlights = getHighlights();
		if (highlights != null) {
			Color c = Misc.getHighlightColor();
			Color [] colors = new Color[highlights.length];
			Arrays.fill(colors, c);
			return colors;
		}

        return null;
    }

    @Override
    public String getIconName() {
        if (isReality()) {
            return super.getIconName();
        }

        if (isMania()) {
            return Global.getSettings().getSpriteName(LoA_Categories.CONDITION_ICONS, LoA_Conditions.ARKARAN_MANIA_ICON);
        }
        if (isPhobia()) {
            return Global.getSettings().getSpriteName(LoA_Categories.CONDITION_ICONS, LoA_Conditions.ARKARAN_PHOBIA_ICON);
        }

        return super.getIconName();
    }

    private boolean isMania() {
        return market.hasTag(LoA_Conditions.TAG_MANIA);
    }

    private boolean isPhobia() {
        return market.hasTag(LoA_Conditions.TAG_PHOBIA);
    }

    private boolean isReality() {
        return market.hasTag(LoA_Conditions.TAG_REALITY);
    }

    private boolean isManiaReality() {
        return isMania() && isReality();
    }
}
