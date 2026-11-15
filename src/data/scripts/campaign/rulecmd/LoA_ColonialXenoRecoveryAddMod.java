package data.scripts.campaign.rulecmd;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc;
import data.ids.LoA_Ids.LoA_Hullmods;
import java.util.List;
import java.util.Map;

/**
 * Author: SafariJohn
 */
public class LoA_ColonialXenoRecoveryAddMod extends BaseCommandPlugin {

    @Override
    public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Misc.Token> params, Map<String, MemoryAPI> memoryMap) {

        SectorEntityToken entity = dialog.getInteractionTarget();

//        dialog.getTextPanel().addPara("Entity: " + entity.getName());

        if (entity instanceof CampaignFleetAPI) {
            CampaignFleetAPI fleet = (CampaignFleetAPI) entity;

            MemoryAPI mem = memoryMap.get("local");
            BattleAPI battle = (BattleAPI) mem.get("$battle");

            if (battle != null) {

                for (FleetMemberAPI m : battle.getMemberSourceMap().keySet()) {
                    if (battle.getMemberSourceMap().get(m) != fleet) continue;


                    if (!fleet.getMembersWithFightersCopy().contains(m)) {
                        m.getVariant().addPermaMod(LoA_Hullmods.XENO_ENVIROMENT, false);
                        if (Global.getSettings().isDevMode()) dialog.getTextPanel().addPara("Added Xeno Work Environment to " + m.getShipName());
                    }

                }


//                for (CampaignFleetAPI f : fleet.getBattle().getBothSides()) {
//                    dialog.getTextPanel().addPara("Fleet: " + f.getNameWithFaction());
//                }

            }
        }

        return true;
    }

}
