package loa.ids;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.ImportantPeopleAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Ranks;
import com.fs.starfarer.api.impl.campaign.ids.Skills;
import loa.world.LoA_Anargaia;
import org.apache.log4j.Logger;

//For future mostly to add unique admins, mission people and so on.
public class LoA_People {

    private static final Logger log = Logger.getLogger(LoA_People.class);

    public static String ARS_ENIGMA = "loa_enigma";

    public static PersonAPI getPerson(String id) {
        return Global.getSector().getImportantPeople().getPerson(id);
    }

    public static void create() {
        createArsPeople();
    }

    public static void createArsPeople() {
        ImportantPeopleAPI ip = Global.getSector().getImportantPeople();
        MarketAPI market = null;

        //Enigma Core - mysterious guiding hand of ARS capitol
        if(getPerson(ARS_ENIGMA) == null) {
            market = Global.getSector().getEconomy().getMarket("loa_anargaia_station_market");
            if (market != null) {
                PersonAPI person = Global.getFactory().createPerson();
                person.setFaction(LoA_Ids.LoA_Factions.ARS);
                person.setGender(FullName.Gender.MALE);
                person.setPostId(Ranks.POST_FACTION_LEADER);
                person.setRankId(Ranks.FACTION_LEADER);
                person.getName().setFirst("Enigma Core");
                person.getName().setLast("");
                person.setPortraitSprite(LoA_Anargaia.ADMIN_PORTRAIT_PATH);

                person.getStats().increaseSkill(Skills.INDUSTRIAL_PLANNING);
                person.getStats().increaseSkill(Skills.HYPERCOGNITION);
                person.setAICoreId(Commodities.ALPHA_CORE);

                market.setAdmin(person);
                market.getCommDirectory().addPerson(person, 0);
                market.addPerson(person);
                market.getCommDirectory().getEntryForPerson(person).setHidden(false);
            }
            else {
                log.info("Failed to create: " + ARS_ENIGMA + " because assigned market is null");
            }
        }


        //example
        /*
        if (getPerson(ALZETARI) == null) {
            market = Global.getSector().getEconomy().getMarket("ISotD_NewVeles_market");
            if (market != null) {
                PersonAPI person = Global.getFactory().createPerson();
                person.setId(ALZETARI);
                person.setFaction(ISotD_IDs.VELES);
                person.setGender(FullName.Gender.FEMALE);
                person.setRankId(Ranks.FACTION_LEADER);
                person.setPostId(ISotD_IDs.ISotD_Zeta_AI);
                person.setImportance(PersonImportance.VERY_HIGH);
                person.getName().setFirst("Alzeta'Ri");
                person.getName().setLast(" ");
                person.setPortraitSprite(Global.getSettings().getSpriteName("ISotD_characters", "alzetari"));

                // Skills
                person.getStats().setSkillLevel(Skills.INDUSTRIAL_PLANNING, 1);
                person.getStats().setSkillLevel(Skills.HYPERCOGNITION, 1);

                person.getMemoryWithoutUpdate().set("$chatterChar", "sotf_sierra");

                // Going to handle her in rules

				market.setAdmin(person);
				market.getCommDirectory().addPerson(person, 0);
				market.addPerson(person);
				market.getCommDirectory().getEntryForPerson(person).setHidden(false);
                ip.addPerson(person);
            }
        }
        */

    }
}