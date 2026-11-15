package data.scripts.campaign.rulecmd;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.ModSpecAPI;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.BattleAutoresolverPluginImpl;
import com.fs.starfarer.api.impl.campaign.FleetEncounterContext;
import com.fs.starfarer.api.impl.campaign.FleetInteractionDialogPluginImpl;
import com.fs.starfarer.api.impl.campaign.FleetInteractionDialogPluginImpl.OptionId;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.impl.campaign.rulecmd.EndConversation;
import com.fs.starfarer.api.impl.campaign.rulecmd.FireAll;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.Misc.Token;
import data.ids.LoA_MemFlags;
import data.scripts.campaign.anarakaadIntroduction.LoA_ColonialFirstContactScript;
import data.scripts.campaign.anarakaadIntroduction.LoA_FirstContactNewsDelayer;
import data.scripts.campaign.anarakaadIntroduction.LoA_FirstContactPlugin;
import data.scripts.campaign.anarakaadIntroduction.LoA_FirstContactPlugin.LoA_ScoutShootResult;
import java.util.*;

/**
 * Author: SafariJohn
 */
public class LoA_FirstContactCMD extends BaseCommandPlugin {
    public static final String RESPONSE_TRIGGER = "LoA_CFCResponse";
    public static final String CSV_LOC = "data/config/loa/colonial_initial_relations.csv";
    public static final String MASTER_MOD;
    static {
        if (Global.getSettings().getModManager().isModEnabled("ArkLeg_dev")) MASTER_MOD = "ArkLeg_dev";
        else if (Global.getSettings().getModManager().isModEnabled("ArkLeg")) MASTER_MOD = "ArkLeg";
        // For testing old versions by allowing them to have ArkLeg### IDs
        else {
            String modId = "ArkLeg";
            for (ModSpecAPI mod : Global.getSettings().getModManager().getEnabledModsCopy()) {
                if (mod.getId().startsWith("ArkLeg")) {
                    modId = mod.getId();
                    break;
                }
            }

            MASTER_MOD = modId;
        }
    }

	protected InteractionDialogAPI dialog;
	protected Map<String, MemoryAPI> memoryMap;
    protected CampaignFleetAPI scout;

    @Override
    public boolean execute(String ruleId, InteractionDialogAPI dialog,
                List<Token> params, Map<String, MemoryAPI> memoryMap) {
		this.dialog = dialog;
		this.memoryMap = memoryMap;

        scout = (CampaignFleetAPI) dialog.getInteractionTarget();

		String command = params.get(0).getString(memoryMap);
		if (command == null) return false;

        String value = "";
        if (params.size() > 1) value = params.get(1).getString(memoryMap);

        if (command.equals("init")) initEncounter();
        if (command.equals("begin")) beginEncounter();
        if (command.equals("showFleet")) showScoutFleet();
        if (command.equals("destroy")) destroyScout();
        if (command.equals("destroyCont")) destroyScoutCont();
        if (command.equals("fleetEncounter")) showFleetEncounterOptions();
        if (command.equals("attemptResponse")) showResponseOptions();
        if (command.equals("hasFactionCommission")) return hasFactionCommission(value);
        if (command.equals("positiveResult")) postiveResult();
        if (command.equals("neutralResult")) neutralResult();
        if (command.equals("negativeResult")) negativeResult();
        if (command.equals("hostileResult")) hostileResult();
        if (command.equals("endEncounter")) endEncounter();

        return true;
    }

    private void initEncounter() {
        // Going straight to comms
        FleetInteractionDialogPluginImpl.directToComms = true;
    }

    private void beginEncounter() {
        // Visual should show nothing
        dialog.getVisualPanel().fadeVisualOut();
        dialog.getVisualPanel().finishFadeFast();

        // Need to prevent our visual from getting overriden
        FleetInteractionDialogPluginImpl.inConversation = false;
        // But also not get booted out of conversation mode
        LoA_FirstContactPlugin.conversationReturn = true;
    }

    private void showScoutFleet() {
        dialog.getVisualPanel().showFleetInfo("Unknown", (CampaignFleetAPI) scout, null, null);
        dialog.getOptionPanel().addOptionConfirmation("loa_cfcShoot", "Are you sure?", "Yes", "Never mind");
    }

    private void destroyScout() {
        for (FleetMemberAPI ship : scout.getFleetData().getMembersListCopy()) {
            ship.getRepairTracker().setCR(0f);
            BattleAutoresolverPluginImpl.applyDamageToFleetMember(ship, 1f);
        }

        setDiplomacyResult(LoA_ColonialFirstContactScript.NEGATIVE_RESULT);

        // Add first contact news intel after delay
        float delay = LoA_ColonialFirstContactScript.NEWS_DELAY_MIN
                    + new Random().nextFloat()
                    * (LoA_ColonialFirstContactScript.NEWS_DELAY_MAX
                    - LoA_ColonialFirstContactScript.NEWS_DELAY_MIN);
        Global.getSector().addScript(new LoA_FirstContactNewsDelayer(delay));
    }

    private void destroyScoutCont() {
        CampaignFleetAPI player = Global.getSector().getPlayerFleet();
        LoA_FirstContactPlugin plugin = (LoA_FirstContactPlugin) dialog.getPlugin();
        FleetEncounterContext context = (FleetEncounterContext) plugin.getContext();

        context.setEngagedInHostilities(true);
        context.setPlayerFPHullDamageToEnemies(1f);
        context.setEngagedInActualBattle(false);
        context.setAutoresolve(true);

        LoA_ScoutShootResult result = new LoA_ScoutShootResult(
                    context.getBattle(), player, scout);

        result.getWinnerResult().setGoal(FleetGoal.ATTACK);
        result.getLoserResult().setGoal(FleetGoal.ESCAPE);

        for (FleetMemberAPI ship : scout.getFleetData().getMembersListCopy()) {
            ship.setOwner(1);
            result.getLoserResult().getDisabled().add(ship);
        }

        new EndConversation().execute(null, dialog,
                    Misc.tokenize(""), memoryMap);

        plugin.backFromEngagement(result);
    }

    private void showFleetEncounterOptions() {
        new EndConversation().execute(null, dialog,
                    Misc.tokenize("NO_CONTINUE"), memoryMap);
    }

    private void showResponseOptions() {
        FireAll.fire(null, dialog, memoryMap, RESPONSE_TRIGGER);
    }

    private boolean hasFactionCommission(String faction) {
        if (faction.isEmpty()) return false;

        return (Misc.getCommissionFactionId() == null ? false : Misc.getCommissionFactionId().equals(faction));
    }

    private void endEncounter() {
        LoA_FirstContactPlugin plugin = (LoA_FirstContactPlugin) dialog.getPlugin();
        plugin.optionSelected(null, OptionId.LEAVE);
    }

    private void postiveResult() {
        setDiplomacyResult(LoA_ColonialFirstContactScript.POSITIVE_RESULT);
    }

    private void neutralResult() {
        setDiplomacyResult(LoA_ColonialFirstContactScript.NEUTRAL_RESULT);
    }

    private void negativeResult() {
        setDiplomacyResult(LoA_ColonialFirstContactScript.NEGATIVE_RESULT);
    }

    private void hostileResult() {
        setDiplomacyResult(LoA_ColonialFirstContactScript.HOSTILE_RESULT);
    }

    public static Float getDiplomacyResult() {
        if (!Global.getSector().getMemoryWithoutUpdate()
                    .contains(LoA_MemFlags.CFC_DIPLOMACY_RESULT)) {
            return null;
        }

        return Global.getSector().getMemoryWithoutUpdate()
                    .getFloat(LoA_MemFlags.CFC_DIPLOMACY_RESULT);
    }

    public static void setDiplomacyResult(float result) {
        Global.getSector().getMemoryWithoutUpdate()
                    .set(LoA_MemFlags.CFC_DIPLOMACY_RESULT, result);
    }
}
