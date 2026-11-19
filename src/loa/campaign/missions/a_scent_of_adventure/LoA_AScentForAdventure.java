package loa.campaign.missions.a_scent_of_adventure;

import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.FleetTypes;
import com.fs.starfarer.api.impl.campaign.ids.People;
import com.fs.starfarer.api.impl.campaign.missions.ANewHope;
import com.fs.starfarer.api.impl.campaign.missions.hub.HubMissionWithBarEvent;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.awt.*;
import java.util.List;
import java.util.Map;

public class LoA_AScentForAdventure extends HubMissionWithBarEvent {

    //todo implement as important person through LoA_People
    PersonAPI scav_giver = null;
    SectorEntityToken Lancer_Wreck = null;
    protected SectorEntityToken champion;
    protected StarSystemAPI system;

    float intel_cost = 7500f;

    public static enum Stage {
        FIND_LANCER,
        FIGHT_FLEET,
        DONE_WON,
        DONE_EXTORTED,
        DONE_NOFIGHT,
        COMPLETED,
        FAILED
    }

    @Override
    protected boolean create(MarketAPI createdAt, boolean barEvent) {
        // if already accepted by the player, abort
        if (!setGlobalReference("$anh_ref", "$anh_inProgress")) {
            return false;
        }

        setPersonOverride(null);

        scav_giver = getImportantPerson(People.ROBEDMAN);
        if (scav_giver == null) return false;

        setStoryMission();
        setStartingStage(Stage.FIND_LANCER);
        addSuccessStages(Stage.COMPLETED);

        setRepFactionChangesNone();
        setRepPersonChangesNone();

        makeImportant(Lancer_Wreck, "$loa_asoa_",Stage.FIND_LANCER);

        //spawn Pirate Fleet to extort player
        beginStageTrigger(Stage.FIGHT_FLEET);
        triggerCreateFleet(FleetSize.SMALL, FleetQuality.DEFAULT, Factions.DIKTAT, FleetTypes.PATROL_SMALL, Lancer_Wreck.getStarSystem());
        triggerAutoAdjustFleetStrengthMajor();
        triggerMakeHostileAndAggressive();
        triggerFleetAllowLongPursuit();
        triggerSetFleetAlwaysPursue();
        triggerPickLocationAroundPlayer(500, 700);
        triggerSpawnFleetAtPickedLocation("$anh_diktatPatrol", null);
        triggerSetFleetMissionRef("$ahn_ref");
        triggerOrderFleetInterceptPlayer();
        triggerFleetMakeImportant(null, Stage.FIGHT_FLEET);
        triggerSetGlobalMemoryValue("$anh_missionCompleted", true);
        endTrigger();


        beginStageTrigger(ANewHope.Stage.COMPLETED);
        triggerSetGlobalMemoryValue("$anh_missionCompleted", true);
        endTrigger();

        return true;
    }

    protected void updateInteractionDataImpl() {
        set("$anh_stage", getCurrentStage());
        //set("$anh_robedman", robed_man);
        set("$anh_cost", Misc.getWithDGS(intel_cost));
    }

    @Override
    protected boolean callAction(String action, String ruleId, final InteractionDialogAPI dialog,
                                 List<Misc.Token> params, final Map<String, MemoryAPI> memoryMap) {
//		if ("THEDUEL".equals(action)) {
//			TextPanelAPI text = dialog.getTextPanel();
//			text.setFontOrbitronUnnecessarilyLarge();
//			Color color = Misc.getBasePlayerColor();
//			color = Global.getSector().getFaction(Factions.HEGEMONY).getBaseUIColor();
//			text.addPara("THE DUEL", color);
//			text.setFontInsignia();
//			text.addImage("misc", "THEDUEL");
//			return true;
//		}

        return super.callAction(action, ruleId, dialog, params, memoryMap);
    }

    @Override
    public void addDescriptionForNonEndStage(TooltipMakerAPI info, float width, float height) {
        float opad = 10f;
        Color h = Misc.getHighlightColor();

        //info.addImage(this.iconName, width, 128, opad);

        if (currentStage == Stage.FIND_LANCER) {
            info.addPara("Head out and explore the %s . There should " +
                    "be something of note somewhere in orbit around the system's star.", opad, h, system.getName());
        } else if (currentStage == Stage.FIGHT_FLEET) {
            info.addPara("Leave the %s, spoils in hand.", opad, h, system.getName());
        }
        else  if (currentStage == Stage.DONE_WON){
            info.addPara("You retrieved the strange cruiser, defeating the treacherous pirate " +
                    "that arrived to rip it from your grasp.", opad);
        }
        else  if (currentStage == LoA_ChampionIntel.ChampionStage.DONE_EXTORTED){
            info.addPara("You gave up the strange cruiser to the trecherous pirate, " +
                    "but at least you made it out alive.", opad);
        }
        else if (currentStage == LoA_ChampionIntel.ChampionStage.DONE_NOFIGHT) {
            info.addPara("You retrieved the strange cruiser the veteran spacer informed you of, " +
                    "without any more complications.", opad);
        }
        else if (currentStage == Stage.FAILED) {
            info.addPara("Ambushed by a traitorous pirate, you were defeated after recovering " +
                    "the strange cruiser and did not manage to escape with the ship.", opad);
        }


    }

    @Override
    public void addDescriptionForCurrentStage(TooltipMakerAPI info, float width, float height) {
        super.addDescriptionForCurrentStage(info, width, height);
    }

    @Override
    public boolean addNextStepText(TooltipMakerAPI info, Color tc, float pad) {
        Color h = Misc.getHighlightColor();

        if (currentStage == Stage.FIND_LANCER) {
            info.addPara("Explore the %s", pad, tc, h, "" + system.getName());
            return true;
        }

        if (currentStage == Stage.FIGHT_FLEET) {
            info.addPara("Leave the %s", pad, tc, h, "" + system.getName());
            return true;
        }

        return false;
    }

    @Override
    public String getBaseName() {
        return "A Scent of Adventure";
    }

    @Override
    public String getPostfixForState() {
        if (ended != null) {
            return "- Completed";
        }

        return super.getPostfixForState();
    }
}
