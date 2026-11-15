package data.scripts.campaign.rulecmd;

import java.util.List;
import java.util.Map;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc.Token;
import static data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript.COMMANDER_ID;
import static data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript.SCOUT_DEST_ENTITY_ID;
import static data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript.SCOUT_DEST_SYSTEM;

/**
 * "I'll buy you a pint on coatl station"
 */
public class LoA_AddScoutComToAnarakaad extends BaseCommandPlugin {

	public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Token> params, Map<String, MemoryAPI> memoryMap) {
		if (dialog == null) return false;

        PersonAPI person = Global.getSector().getImportantPeople().getPerson(COMMANDER_ID);
        if (person == null) return false;

        SectorEntityToken colony = Global.getSector()
                    .getStarSystem(SCOUT_DEST_SYSTEM)
                    .getEntityById(SCOUT_DEST_ENTITY_ID);
        MarketAPI market = colony.getMarket();

        market.getCommDirectory().addPerson(person);
        market.addPerson(person);

		return true;
	}
}










