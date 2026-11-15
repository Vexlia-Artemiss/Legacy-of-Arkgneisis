package data.scripts.campaign.colonial.corporate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Settings;
import data.scripts.campaign.colonial.corporate.intel.LoA_HammerClubFranchiseIntel;
import data.scripts.util.MagicSettings;
import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_HammerClubFranchise extends LoA_FranchiseStation {

    @Override
    public void startEvent() {
        super.startEvent();

        Global.getSector().getIntelManager().addIntel(new LoA_HammerClubFranchiseIntel());
    }

    @Override
    protected String getCorporationId() {
        return LoA_Factions.HAMMER;
    }

    @Override
    protected List<String> getAssociates() {
        return MagicSettings.getList(LoA_Settings.MAGIC_ID,
                    LoA_Settings.HAMMER_ASSOCIATES);
    }

    @Override
	protected String pickStationPostfix() {
		WeightedRandomPicker<String> post = new WeightedRandomPicker<String>();
		post.add("Asylum");
		post.add("Astrome");
		post.add("Barrage");
		post.add("Briganderie");
		post.add("Camp");
		post.add("Cover");
		post.add("Citadel");
		post.add("Den");
		post.add("Donjon");
		post.add("Depot");
		post.add("Fort");
		post.add("Freehold");
		post.add("Freeport");
		post.add("Freehaven");
		post.add("Free Orbit");
		post.add("Galastat");
		post.add("Garrison");
		post.add("Harbor");
		post.add("Haven");
		post.add("Headquarters");
		post.add("Hideout");
		post.add("Hideaway");
		post.add("Hold");
		post.add("Lair");
		post.add("Locus");
		post.add("Main");
		post.add("Mine Depot");
		post.add("Nexus");
		post.add("Orbit");
		post.add("Port");
		post.add("Post");
		post.add("Presidio");
		post.add("Prison");
		post.add("Platform");
		post.add("Corsairie");
		post.add("Refuge");
		post.add("Retreat");
		post.add("Refinery");
		post.add("Shadow");
		post.add("Safehold");
		post.add("Starhold");
		post.add("Starport");
		post.add("Stardock");
		post.add("Sanctuary");
		post.add("Station");
		post.add("Spacedock");
		post.add("Tertiary");
		post.add("Terminus");
		post.add("Terminal");
		post.add("Tortuga");
		post.add("Ward");
		post.add("Warsat");
		return post.pick();
	}
}
