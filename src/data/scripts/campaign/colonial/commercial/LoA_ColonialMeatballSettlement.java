package data.scripts.campaign.colonial.commercial;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.ids.Conditions;
import com.fs.starfarer.api.impl.campaign.ids.Industries;
import com.fs.starfarer.api.impl.campaign.ids.Submarkets;
import data.ids.LoA_Ids.LoA_Factions;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.commercial.intel.LoA_MeatballSettlementIntel;
import data.world.anarakaad.LoA_AnarakaadProcGenerator;
import data.world.anarakaad.LoA_AytanseggSystem;
import java.util.Arrays;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialMeatballSettlement implements LoA_ColonialDevEventScript {
    public static final String GROWTH_DELAY = "$loa_meatballGrowthDelay";
    public static final float DELAY = 90f;

    public LoA_ColonialMeatballSettlement() {
    }

    @Override
    public boolean isReady() {
        return false;
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        StarSystemAPI system = Global.getSector().getStarSystem(LoA_AytanseggSystem.PRIMARY.name);

        MarketAPI market = LoA_AnarakaadProcGenerator.addMarketplace(LoA_Factions.COLONY,
                    system.getEntityById(LoA_AytanseggSystem.MEATBALL.id),
                    null,
                    LoA_AytanseggSystem.MEATBALL.name, 3,
                    Arrays.asList(
                            Conditions.POPULATION_3,
                            Conditions.HOT,
                            Conditions.POOR_LIGHT,
                            Conditions.METEOR_IMPACTS,
                            Conditions.ORE_RICH,
                            Conditions.RARE_ORE_ABUNDANT
                    ),
                    Arrays.asList(
                            Submarkets.SUBMARKET_OPEN,
                            Submarkets.SUBMARKET_BLACK,
                            Submarkets.SUBMARKET_STORAGE
                    ),
                    Arrays.asList(
                            Industries.POPULATION
                    ),
                    0.3f,
                    false,
                    true);
        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);
        market.getConstructionQueue().addToEnd(Industries.MINING, 0);
        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);
        market.getConstructionQueue().addToEnd(Industries.SPACEPORT, 0);

        market.getMemoryWithoutUpdate().set(GROWTH_DELAY, true, DELAY);

        Global.getSector().getIntelManager().addIntel(new LoA_MeatballSettlementIntel());
    }

}
