package data.scripts.campaign.colonial.commercial;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.loading.FighterWingSpecAPI;
import com.fs.starfarer.api.loading.WeaponSpecAPI;
import data.ids.LoA_Ids.LoA_Tags;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.LoA_ColonialDevelopmentTracker;
import data.scripts.campaign.colonial.commercial.intel.LoA_IndieCivilianLearnIntel;

/**
 * Author: SafariJohn
 */
public class LoA_IndieCivilianLearn implements LoA_ColonialDevEventScript {


    public LoA_IndieCivilianLearn() {
    }

    @Override
    public boolean isReady() {
        return LoA_ColonialDevelopmentTracker.getXenoRelations() >= RepLevel.getT2();
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        FactionAPI faction = Global.getSector().getFaction(Factions.INDEPENDENT);

        for (ShipHullSpecAPI spec : Global.getSettings().getAllShipHullSpecs()) {
            if (!spec.hasTag(LoA_Tags.COLONIAL_CIVILIAN_BP)) continue;

            if (!faction.knowsShip(spec.getHullId())) faction.addKnownShip(spec.getHullId(), true);
        }

        for (FighterWingSpecAPI spec : Global.getSettings().getAllFighterWingSpecs()) {
            if (!spec.hasTag(LoA_Tags.COLONIAL_CIVILIAN_BP)) continue;

            if (!faction.knowsFighter(spec.getId())) faction.addKnownFighter(spec.getId(), true);
        }

        for (WeaponSpecAPI spec : Global.getSettings().getAllWeaponSpecs()) {
            if (!spec.hasTag(LoA_Tags.COLONIAL_CIVILIAN_BP)) continue;

            if (!faction.knowsWeapon(spec.getWeaponId())) faction.addKnownWeapon(spec.getWeaponId(), true);
        }


        Global.getSector().getIntelManager().addIntel(new LoA_IndieCivilianLearnIntel());
    }

}
