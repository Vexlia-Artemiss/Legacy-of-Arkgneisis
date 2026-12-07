package loa.campaign.rulecmd;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.util.Misc;

import java.util.List;
import java.util.Map;

//For Lancer starting bar event condition
//Requires player level 7+ and 60 days since campaign start
public class LoA_Lancer1_CanStart extends BaseCommandPlugin {

    //todo functionally disabled without devmode for pre release
    @Override
    public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Misc.Token> params, Map<String, MemoryAPI> memoryMap) {
        if(Global.getSector().getPlayerStats().getLevel() >= 1000 &&
                Global.getSector().getClock().getElapsedDaysSince(0) > 60) {
            return true;
        }
        //If not meeting normal start requirements check for devmode
        else if(Global.getSettings().isDevMode()){
            return true;
        }
        return false;
    }
}
