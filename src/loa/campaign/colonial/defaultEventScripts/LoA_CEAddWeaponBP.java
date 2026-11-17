package loa.campaign.colonial.defaultEventScripts;

import com.fs.starfarer.api.Global;
import loa.ids.LoA_Ids;
import loa.campaign.colonial.LoA_ColonialDevEventScript;

/**
 * Author: SafariJohn
 */
public class LoA_CEAddWeaponBP implements LoA_ColonialDevEventScript {
    private final String id;

    public LoA_CEAddWeaponBP(String id) {
        this.id = id;
    }

    @Override
    public boolean isReady() {
        return !isDone();
    }

    @Override
    public void startEvent() {
        Global.getSector().getFaction(LoA_Ids.LoA_Factions.COLONY).addKnownWeapon(id, true);
    }

    @Override
    public boolean isDone() {
        return Global.getSector().getFaction(LoA_Ids.LoA_Factions.COLONY).knowsWeapon(id);
    }
}
