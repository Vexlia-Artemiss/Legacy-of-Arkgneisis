// display a Champion (D) in the current dialogue
package data.scripts.campaign.rulecmd;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemKeys;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class ChampionShowWreck extends BaseCommandPlugin

{
    protected Random random;
    @Override
    public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Misc.Token> params, Map<String, MemoryAPI> memoryMap)
    {
        final MemoryAPI localMemory = memoryMap.get(MemKeys.LOCAL);
        if (localMemory == null) return false;
        CampaignFleetAPI recoverable = Global.getFactory().createEmptyFleet(Factions.NEUTRAL, FleetTypes.PATROL_SMALL, true);

        FleetMemberAPI member = Global.getFactory().createFleetMember(FleetMemberType.SHIP, "loaht_champion1_d_wreck");
        recoverable.getFleetData().addFleetMember(member);
        for (int i = 0; i < 12; i++) {
            member.getStatus().applyDamage(1000000f);
        }
        member.getRepairTracker().setCR(0);
        member.getStatus().setHullFraction(0.1f);
        dialog.getVisualPanel().showFleetMemberInfo(recoverable.getFleetData().getMembersListCopy().get(0), true);

        return true;
    }
}
