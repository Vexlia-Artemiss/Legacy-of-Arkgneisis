package data.scripts.campaign.colonial.submarkets;

import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.submarkets.MilitarySubmarketPlugin;
import com.fs.starfarer.api.loading.VariantSource;
import data.ids.LoA_Ids;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialMilMarket extends MilitarySubmarketPlugin {

    @Override
    protected FleetMemberAPI addShip(String variantOrWingId, boolean withDmods, float quality) {
        FleetMemberAPI mem = super.addShip(variantOrWingId, withDmods, quality);

        mem.getVariant().setSource(VariantSource.REFIT);
        mem.getVariant().addPermaMod(LoA_Ids.LoA_Hullmods.XENO_ENVIROMENT, false);

        return mem;
    }

}
