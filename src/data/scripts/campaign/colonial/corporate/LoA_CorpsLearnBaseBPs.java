package data.scripts.campaign.colonial.corporate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.loading.FighterWingSpecAPI;
import com.fs.starfarer.api.loading.WeaponSpecAPI;
import data.ids.LoA_Ids.LoA_Factions;
import data.ids.LoA_Ids.LoA_Tags;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;
import data.scripts.campaign.colonial.LoA_ColonialDevelopmentTracker;
import data.scripts.campaign.colonial.corporate.intel.LoA_CorpsLearnBaseBPIntel;

/**
 * Author: SafariJohn
 */
public class LoA_CorpsLearnBaseBPs implements LoA_ColonialDevEventScript {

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
        FactionAPI hammerClub = Global.getSector().getFaction(LoA_Factions.HAMMER);
        FactionAPI skailar = Global.getSector().getFaction(LoA_Factions.SKAILAR);

        for (ShipHullSpecAPI spec : Global.getSettings().getAllShipHullSpecs()) {
            if (!spec.hasTag(LoA_Tags.VANILLA_BASE_BP)) continue;

            if (!hammerClub.knowsShip(spec.getHullId())) hammerClub.addKnownShip(spec.getHullId(), true);
            if (!skailar.knowsShip(spec.getHullId())) skailar.addKnownShip(spec.getHullId(), true);
        }

        for (FighterWingSpecAPI spec : Global.getSettings().getAllFighterWingSpecs()) {
            if (!spec.hasTag(LoA_Tags.VANILLA_BASE_BP)) continue;

            if (!hammerClub.knowsFighter(spec.getId())) hammerClub.addKnownFighter(spec.getId(), true);
            if (!skailar.knowsFighter(spec.getId())) skailar.addKnownFighter(spec.getId(), true);
        }

        for (WeaponSpecAPI spec : Global.getSettings().getAllWeaponSpecs()) {
            if (!spec.hasTag(LoA_Tags.VANILLA_BASE_BP)) continue;

            if (!hammerClub.knowsWeapon(spec.getWeaponId())) hammerClub.addKnownWeapon(spec.getWeaponId(), true);
            if (!skailar.knowsWeapon(spec.getWeaponId())) skailar.addKnownWeapon(spec.getWeaponId(), true);
        }

        Global.getSector().getIntelManager().addIntel(new LoA_CorpsLearnBaseBPIntel());
    }

}
