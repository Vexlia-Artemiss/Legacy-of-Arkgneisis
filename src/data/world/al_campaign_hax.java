package data.world;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.econ.EconomyAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import java.util.ArrayList;

// Don't change stuff in this script
@Deprecated
public class al_campaign_hax
{
    public static MarketAPI addMarketplace(String factionID, SectorEntityToken primaryEntity, ArrayList<SectorEntityToken> connectedEntities, String name,
            int size, ArrayList<String> marketConditions, ArrayList<String> submarkets, float tarrif)
    {
        EconomyAPI globalEconomy = Global.getSector().getEconomy();
        String planetID = primaryEntity.getId();
        String marketID = planetID + "_market";

        MarketAPI newMarket = Global.getFactory().createMarket(marketID, name, size);
        newMarket.setFactionId(factionID);
        newMarket.setPrimaryEntity(primaryEntity);
        newMarket.getTariff().modifyFlat("generator", tarrif);

        if (null != submarkets)
        {
            for (String market : submarkets)
            {
                newMarket.addSubmarket(market);
            }
        }

        for (String condition : marketConditions) {
            try {
                newMarket.addCondition(condition);
            } catch (RuntimeException e) {
                newMarket.addIndustry(condition);
            }
        }

        if (null != connectedEntities)
        {
            for (SectorEntityToken entity : connectedEntities)
            {
                newMarket.getConnectedEntities().add(entity);
            }
        }

        globalEconomy.addMarket(newMarket, false);
        primaryEntity.setMarket(newMarket);
        primaryEntity.setFaction(factionID);

        if (null != connectedEntities)
        {
            for (SectorEntityToken entity : connectedEntities)
            {
                entity.setMarket(newMarket);
                entity.setFaction(factionID);
            }
        }

        return newMarket;
    }

    public static MarketAPI addConditionMarket(SectorEntityToken entity, ArrayList<String> marketConditions)
    {
        String planetID = entity.getId();
        String marketID = planetID + "_market";

        MarketAPI newMarket = Global.getFactory().createMarket(marketID, entity.getName(), 0);
        newMarket.setPrimaryEntity(entity);
        newMarket.setPlanetConditionMarketOnly(true);
        entity.setMarket(newMarket);

        for (String condition : marketConditions)
        {
            newMarket.addCondition(condition);
        }
        return newMarket;
    }
}
