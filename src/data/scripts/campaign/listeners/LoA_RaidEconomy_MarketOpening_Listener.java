package data.scripts.campaign.listeners;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.BaseCampaignEventListener;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import data.scripts.campaign.econ.conditions.LoA_RaidEconomy;
import org.apache.log4j.Logger;

public class LoA_RaidEconomy_MarketOpening_Listener extends BaseCampaignEventListener {
    //A debug logger to more easily track what the script is doing
    private static Logger log = Global.getLogger(LoA_RaidEconomy_MarketOpening_Listener.class);

    public MarketAPI ourMarket;
    public LoA_RaidEconomy ourCondition;

    private boolean hasAddedContentThisMonth = false;

    public LoA_RaidEconomy_MarketOpening_Listener(MarketAPI market, LoA_RaidEconomy condition) {
        super(true);
        ourMarket = market;
        ourCondition = condition;
    }

    @Override
    public void reportEconomyMonthEnd() {
        //Reset our counter for if we've added new content this economy month
        hasAddedContentThisMonth = false;

        //Just remove ourselves if the economy month ends and our market is no longer in the economy
        if (!ourMarket.isInEconomy() || ourMarket == null) {
            Global.getSector().removeListener(this);
            ourCondition = null;
            ourMarket = null;
        }
    }

    @Override
    public void reportPlayerOpenedMarketAndCargoUpdated(MarketAPI market) {
        if (market == ourMarket && !hasAddedContentThisMonth) {
            ourCondition.addWeapons();
            ourCondition.addWings();
            ourCondition.addCivShips();
            ourCondition.addMilShips();
            hasAddedContentThisMonth = true;
        }
    }
}
