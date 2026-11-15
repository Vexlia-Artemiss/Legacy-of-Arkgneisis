package data.scripts.campaign.colonial.pirate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.loading.FighterWingSpecAPI;
import com.fs.starfarer.api.loading.WeaponSpecAPI;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Tags;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;

/**
 * Author: SafariJohn
 */
public class LoA_PirateBPTrade implements LoA_ColonialDevEventScript {

    @Override
    public boolean isReady() {
        return Global.getSector().getFaction(Factions.PIRATES).isAtWorst(LoA_Factions.PIRATES, RepLevel.NEUTRAL);
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        FactionAPI pirates = Global.getSector().getFaction(Factions.PIRATES);

//        pirates.addKnownWeapon("loa_lottery_gun", true);

        FactionAPI colonialPirates = Global.getSector().getFaction(LoA_Factions.PIRATES);

        for (ShipHullSpecAPI spec : Global.getSettings().getAllShipHullSpecs()) {
            if (!spec.hasTag(LoA_Tags.VANILLA_PIRATES_BP)) continue;

            if (!colonialPirates.knowsShip(spec.getHullId())) colonialPirates.addKnownShip(spec.getHullId(), true);
        }

        for (FighterWingSpecAPI spec : Global.getSettings().getAllFighterWingSpecs()) {
            if (!spec.hasTag(LoA_Tags.VANILLA_PIRATES_BP)) continue;

            if (!colonialPirates.knowsFighter(spec.getId())) colonialPirates.addKnownFighter(spec.getId(), true);
        }

        for (WeaponSpecAPI spec : Global.getSettings().getAllWeaponSpecs()) {
            if (!spec.hasTag(LoA_Tags.VANILLA_PIRATES_BP)) continue;

            if (!colonialPirates.knowsWeapon(spec.getWeaponId())) colonialPirates.addKnownWeapon(spec.getWeaponId(), true);
        }
    }

}
