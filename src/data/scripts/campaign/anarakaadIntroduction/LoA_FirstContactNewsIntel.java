package data.scripts.campaign.anarakaadIntroduction;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.intel.BaseIntelPlugin;
import com.fs.starfarer.api.ui.LabelAPI;
import com.fs.starfarer.api.ui.SectorMapAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_MemFlags;
import data.scripts.campaign.rulecmd.LoA_FirstContactCMD;
import java.awt.Color;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Author: SafariJohn
 */
public class LoA_FirstContactNewsIntel extends BaseIntelPlugin {
    public static final String ICON_CAT = "intel";
    public static final String ICON_ID = "hostilities";

    public static final String SORT_STRING = "First Contact";

    private final FactionAPI anarakaad;
    private final FactionAPI discoverer;

	public String getName() {
		String base = "First Contact";
		return base;
	}

	public Set<String> getIntelTags(SectorMapAPI map) {
		Set<String> tags = super.getIntelTags(map);
//		tags.add(Tags.INTEL_HOSTILITIES);
		tags.add(LoA_Factions.COLONY);

        String discId = Global.getSector().getMemoryWithoutUpdate()
                    .getString(LoA_MemFlags.CFC_ENC_FACTION);
		tags.add(discId);
		return tags;
	}

	@Override
	public FactionAPI getFactionForUIColors() {
		return anarakaad;
	}

    public LoA_FirstContactNewsIntel() {
        SectorAPI sector = Global.getSector();
        anarakaad = sector.getFaction(LoA_Factions.COLONY);

        String discId = sector.getMemoryWithoutUpdate()
                    .getString(LoA_MemFlags.CFC_ENC_FACTION);
        if (discId == null || discId.isEmpty()) discId = Factions.INDEPENDENT;
//        if (discId == null || discId.equals(Factions.PLAYER)) discId = Factions.INDEPENDENT;

        discoverer = sector.getFaction(discId);

        sector.getFaction(LoA_Factions.COLONY).setShowInIntelTab(true);
        sector.getFaction(LoA_Factions.HAMMER).setShowInIntelTab(true);
        sector.getFaction(LoA_Factions.SKAILAR).setShowInIntelTab(true);
        sector.getFaction(LoA_Factions.PIRATES).setShowInIntelTab(true);

        float mod = LoA_FirstContactCMD.getDiplomacyResult();
        initAnarakaadRelations(mod);
    }


	protected void addBulletPoints(TooltipMakerAPI info, ListInfoMode mode) {

		Color h = Misc.getHighlightColor();
		Color g = Misc.getGrayColor();
		float pad = 3f;
		float opad = 10f;

		float initPad = pad;
		if (mode == ListInfoMode.IN_DESC) initPad = opad;

		Color tc = getBulletColorForMode(mode);

		bullet(info);
		//boolean isUpdate = getListInfoParam() != null;

//		info.addPara("Factions: ", tc, initPad);
//		indent(info);
//		LabelAPI label = info.addPara("%s and %s", 0f, tc,
//				 h, anarakaad.getDisplayName(), discoverer.getDisplayName());
//		label.setHighlight(anarakaad.getDisplayName(), discoverer.getDisplayName());
//		label.setHighlightColors(anarakaad.getBaseUIColor(), discoverer.getBaseUIColor());

		info.addPara(anarakaad.getDisplayName(), 0f, tc,
					 anarakaad.getBaseUIColor(), anarakaad.getDisplayName());
		info.addPara(discoverer.getDisplayName(), 0f, tc,
					 discoverer.getBaseUIColor(), discoverer.getDisplayName());

		unindent(info);
	}

	@Override
	public void createIntelInfo(TooltipMakerAPI info, ListInfoMode mode) {
		Color h = Misc.getHighlightColor();
		Color g = Misc.getGrayColor();
		Color c = getTitleColor(mode);
		float pad = 3f;
		float opad = 10f;

		info.addPara(getName(), c, 0f);

		addBulletPoints(info, mode);
	}

	public String getSortString() {
		return SORT_STRING;
	}

	public String getSmallDescriptionTitle() {
		return getName();
	}

	public void createSmallDescription(TooltipMakerAPI info, float width, float height) {

		Color h = Misc.getHighlightColor();
		Color g = Misc.getGrayColor();
		Color tc = Misc.getTextColor();
		float pad = 3f;
		float opad = 10f;

		info.addImages(width, 128, opad, opad, anarakaad.getCrest(), discoverer.getCrest());

        LabelAPI label = info.addPara("An alien government, " + anarakaad.getDisplayNameWithArticle() +
                ", has been discovered by " + discoverer.getDisplayNameWithArticle() + ".",
                opad);
        label.setHighlight(anarakaad.getDisplayNameWithArticleWithoutArticle(), discoverer.getDisplayNameWithArticleWithoutArticle());
        label.setHighlightColors(anarakaad.getBaseUIColor(), discoverer.getBaseUIColor());

	}

	public String getIcon() {
		return Global.getSettings().getSpriteName(ICON_CAT, ICON_ID);
	}

	@Override
	public SectorEntityToken getMapLocation(SectorMapAPI map) {
        SectorEntityToken colonySystem = Global.getSector()
                    .getStarSystem(LoA_ColonialFirstContactScript.SCOUT_DEST_SYSTEM)
                    .getHyperspaceAnchor();
        return colonySystem;
	}

    public static boolean initAnarakaadRelations(float modifier) {
        Map<String, Double> relations = new HashMap<>();
        JSONArray csv;
        try {
            csv = Global.getSettings().loadCSV(LoA_FirstContactCMD.CSV_LOC, LoA_FirstContactCMD.MASTER_MOD);
        } catch (IOException | JSONException ex) {
            Logger.getLogger(LoA_FirstContactCMD.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        if (csv == null) {
            return false;
        }
        try {
            for (int i = 0; i < csv.length(); i++) {
                JSONObject o = csv.getJSONObject(i);
                String id = o.getString("faction");
                double relMod = o.getDouble("baseRelation");
                relMod /= 100f;
                relations.put(id, relMod);
            }
        } catch (JSONException ex) {
            Logger.getLogger(LoA_FirstContactCMD.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        try {
            csv = Global.getSettings().getMergedSpreadsheetDataForMod("faction", LoA_FirstContactCMD.CSV_LOC, LoA_FirstContactCMD.MASTER_MOD);
        } catch (IOException | JSONException ex) {
            Logger.getLogger(LoA_FirstContactCMD.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
        if (csv != null) {
            try {
                for (int i = 0; i < csv.length(); i++) {
                    JSONObject o = csv.getJSONObject(i);
                    String id = o.getString("faction");
                    double relMod = o.getDouble("baseRelation");
                    relMod /= 100f;
                    if (relations.containsKey(id)) {
                        continue;
                    }
                    relations.put(id, relMod);
                }
            } catch (JSONException ex) {
                Logger.getLogger(LoA_FirstContactCMD.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        }
        FactionAPI colony = Global.getSector().getFaction(LoA_Factions.COLONY);
        FactionAPI sunrise = Global.getSector().getFaction(LoA_Factions.HAMMER);
        FactionAPI skailar = Global.getSector().getFaction(LoA_Factions.SKAILAR);
        FactionAPI pirates = Global.getSector().getFaction(LoA_Factions.PIRATES);
        for (FactionAPI faction : Global.getSector().getAllFactions()) {
            float mod = modifier;
            if (faction == colony) {
                continue;
            }
            if (faction == sunrise) {
                continue;
            }
            if (faction == skailar) {
                continue;
            }
            if (faction == pirates) {
                continue;
            }
            String id = faction.getId();
            if (id.equals(Factions.PIRATES)) {
                pirates.setRelationship(id, RepLevel.SUSPICIOUS);
                mod = -0.1f;
            } else {
                pirates.setRelationship(id, RepLevel.HOSTILE);
            }

            float baseRel = 0;
            if (relations.containsKey(id)) {
                baseRel = relations.get(id).floatValue();
            }

            colony.setRelationship(id, baseRel + mod);
            mod += 0.1F;
            sunrise.setRelationship(id, baseRel + mod);
            skailar.setRelationship(id, baseRel + mod);
        }
        return true;
    }

}
