package data.scripts.campaign.colonial.pirate;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.RepLevel;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.loading.FighterWingSpecAPI;
import com.fs.starfarer.api.loading.WeaponSpecAPI;
import data.ids.LoA_Ids.LoA_Factions;
import data.scripts.campaign.colonial.LoA_ColonialDevEventScript;

/**
 * Author: SafariJohn
 */
public class LoA_PirateBPShare implements LoA_ColonialDevEventScript {

    @Override
    public boolean isReady() {
        return Global.getSector().getFaction(Factions.PIRATES).isAtWorst(LoA_Factions.PIRATES, RepLevel.WELCOMING);
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public void startEvent() {
        FactionAPI pirates = Global.getSector().getFaction(Factions.PIRATES);
        FactionAPI colonialPirates = Global.getSector().getFaction(LoA_Factions.PIRATES);

        for (ShipHullSpecAPI spec : Global.getSettings().getAllShipHullSpecs()) {
            boolean piratesKnow = pirates.knowsShip(spec.getHullId());
            boolean arkaransKnow = colonialPirates.knowsShip(spec.getHullId());

            if (arkaransKnow && !piratesKnow) pirates.addKnownShip(spec.getHullId(), true);
            if (piratesKnow && !arkaransKnow) colonialPirates.addKnownShip(spec.getHullId(), true);
        }

        for (FighterWingSpecAPI spec : Global.getSettings().getAllFighterWingSpecs()) {
            boolean piratesKnow = pirates.knowsFighter(spec.getId());
            boolean arkaransKnow = colonialPirates.knowsFighter(spec.getId());

            if (arkaransKnow && !piratesKnow) pirates.addKnownFighter(spec.getId(), true);
            if (piratesKnow && !arkaransKnow) colonialPirates.addKnownFighter(spec.getId(), true);
        }

        for (WeaponSpecAPI spec : Global.getSettings().getAllWeaponSpecs()) {
            boolean piratesKnow = pirates.knowsWeapon(spec.getWeaponId());
            boolean arkaransKnow = colonialPirates.knowsWeapon(spec.getWeaponId());

            if (arkaransKnow && !piratesKnow) pirates.addKnownWeapon(spec.getWeaponId(), true);
            if (piratesKnow && !arkaransKnow) colonialPirates.addKnownWeapon(spec.getWeaponId(), true);
        }
    }

}
