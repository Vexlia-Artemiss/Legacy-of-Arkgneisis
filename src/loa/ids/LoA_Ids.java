package loa.ids;

import com.fs.starfarer.api.Global;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Author: SafariJohn
 */
public class LoA_Ids {

    public static final String DESC = "_desc"; // Appended to an entity's ID get its descriptions.csv ID
    public static final String MOD_ID = "loa";

    public static final Color ARS_COLOR = Global.getSettings().getFactionSpec(LoA_Ids.LoA_Factions.ARS).getBaseUIColor();

    public static class LoA_Categories {
        public static final String CONDITION_ICONS = "loa_conditions";
    }

    public static class LoA_Conditions {
        public static final String RAID_ECONOMY = "loa_raid_economy";
        public static final String RECENT_RAID = "loa_recent_raid";
        public static final String ARS_GOVERMENT = "loa_ars_overseer_gov";

        public static final String ARKARAN_MAJORITY = "loa_arkaran_majority";
        public static final String ARKARAN_REACTION = "loa_arkaran_reaction";
        public static final String TAG_MANIA = "loa_mania";
        public static final String TAG_PHOBIA = "loa_phobia";
        public static final String TAG_REALITY = "loa_reality";
        public static final String ARKARAN_CONTRABAND = "loa_arkaran_contraband";

        public static final String ARKARAN_MANIA_ICON = "loa_arkaran_mania";
        public static final String ARKARAN_PHOBIA_ICON = "loa_arkaran_phobia";
        public static final String ARKARAN_REALITY_ICON = "loa_arkaran_reality";
    }

    public static class LoA_Commodities {
        public static final String HUMAN_MEAT = "loa_human_meat";
        public static final String ARKARAN_DELI = "loa_deli_meat";
        public static final String ARKARAN_ABDUCTEES = "loa_abductees";
        public static final String PERSEAN_MEDIA = "loa_persean_media";
    }

    public static class LoA_Factions {
        // Anarakis Reparations Society
        public static final String ARS = "loa_ars";

        // Colony of Anarakaad factions
        public static final String COLONY = "loa_anarakaad";
        public static final String HAMMER = "loa_sunrise";
        public static final String SKAILAR = "loa_skailar";
        public static final String PIRATES = "loa_colonialpirates";

        public static final Set<String> ARKARANS = new HashSet<>();
        static {
            ARKARANS.add(LoA_Ids.LoA_Factions.COLONY);
            ARKARANS.add(LoA_Ids.LoA_Factions.HAMMER);
            ARKARANS.add(LoA_Ids.LoA_Factions.SKAILAR);
            ARKARANS.add(LoA_Ids.LoA_Factions.PIRATES);
        }
    }



    public static class LoA_Industries {
        public static final String ANARGAIA_STATION = "loa_anargaia_station";
        public static final String VOID_EXTRACTION = "loa_void_extraction";
        public static final String ORBITALSTATION_ARK = "loa_asteroid_orbitalstation";
        public static final String BATTLESTATION_ARK = "loa_asteroid_battlestation";
        public static final String STARFORTRESS_ARK = "loa_asteroid_starfortress";

        public static final String COLONIAL_CORE_BASE = "loa_colonial_core_base";
    }

    public static class LoA_Settings {
        public static final String MAGIC_ID = "LegacyOfArkgneisis";

        public static final String MANIA_MARKETS = "xenomania_markets";
        public static final String PHOBIA_MARKETS = "xenophobia_markets";
        public static final String MEAT_MARKETS = "meat_markets";

        public static final String SKAILAR_ASSOCIATES = "skailar_associates";
        public static final String HAMMER_ASSOCIATES = "hammer_associates";
        public static final String PIRATE_ASSOCIATES = "pirate_associates";

        public static final String TOTAL_WAR_EXCLUDED_FACTIONS = "total_war_exclusions";
    }

    public static class LoA_Entities {
        public static final String INDUSTRY_STATION = "loa_station_built_from_industry";
        public static final String ARKARAN_CONSTELLATION = "$loa_arkaranConstellation";
    }

    public static class LoA_Submarkets {
        public static final String COLONIAL_MILITARY = "loa_arkaranMilMarket";
        public static final String SUBMARKET_OPEN = "loa_arkaranOpenMarket";
        public static final String SUBMARKET_BLACK = "loa_arkaranBlackMarket";
    }

    public static class LoA_Tags {
        public static final String COLONIAL_CIVILIAN_BP = "loa_colonialbp_1";
        public static final String VANILLA_BASE_BP = "pirate_bp";
        public static final String VANILLA_PIRATES_BP = "pirate_bp";
        public static final String XENO_MARKED = "loa_xenoMarked";
    }

    public static class LoA_Triggers {
        public static final String DEFEAT_TRIGGER = "LoA_ColonialXenoRecovery";
    }

    // Used for system entities
    public static class IdName {
        public final String id;
        public final String name;

        public IdName(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return id;
        }
    }
}
