package data.scripts.campaign.anarakaadIntroduction;

import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.DeployedFleetMemberAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.FleetInteractionDialogPluginImpl;
import data.ids.LoA_MemFlags;
import data.scripts.campaign.rulecmd.LoA_FirstContactCMD;
import java.util.ArrayList;
import java.util.List;

/**
 * Author: SafariJohn
 */
public class LoA_FirstContactPlugin extends FleetInteractionDialogPluginImpl {

    public static boolean conversationReturn = false;

    public LoA_FirstContactPlugin() {
        super(new FIDConfig());
        config.leaveAlwaysAvailable = true;
    }

    @Override
    public void optionSelected(String text, Object optionData) {
        if (!inConversation && conversationReturn) {
            inConversation = true;
            conversationReturn = false;
        }

        boolean isOptionId = optionData instanceof OptionId;

        if (isOptionId && optionData == OptionId.HARRY_PURSUE) {
            BattleAPI battle = context.getBattle();

            if (battle.isPlayerInvolved()) {
                for (CampaignFleetAPI fleet : context.getBattle().getBothSides()) {
                    if (fleet.getId().equals(LoA_ColonialFirstContactScript.SCOUT_ID)) {
                        if (battle.onPlayerSide(fleet)) continue;

                        attackedScoutResult(fleet);
                        break;
                    }
                }
            }
        }

        if (isOptionId && optionData == OptionId.LEAVE) {
            for (CampaignFleetAPI fleet : context.getBattle().getBothSides()) {
                if (fleet.getId().equals(LoA_ColonialFirstContactScript.SCOUT_ID)) {
                    MemoryAPI memory = fleet.getMemoryWithoutUpdate();

                    if (!memory.getBoolean(LoA_MemFlags.CFC_DIPLOMACY_FINISHED)) {
                        memory.set(LoA_MemFlags.CFC_DIPLOMACY_FINISHED, true);
                        LoA_FirstContactCMD.setDiplomacyResult(LoA_ColonialFirstContactScript.NEGATIVE_RESULT);
                    }
                }
            }
        }

        super.optionSelected(text, optionData);
    }

    public static void attackedScoutResult(CampaignFleetAPI fleet) {
        Float originalResult = LoA_FirstContactCMD.getDiplomacyResult();
        if (originalResult == null) originalResult = LoA_ColonialFirstContactScript.NEUTRAL_RESULT;

        if (originalResult <= LoA_ColonialFirstContactScript.HOSTILE_RESULT) return;

        // If player attacks scout, blow any diplomacy result.
        float result = LoA_ColonialFirstContactScript.HOSTILE_RESULT;

        // Player wiped fleet before finished talking
        MemoryAPI memory = fleet.getMemoryWithoutUpdate();
        if (!fleet.isAlive() && !memory.getBoolean(LoA_MemFlags.CFC_DIPLOMACY_FINISHED)) {
            result = LoA_ColonialFirstContactScript.NEGATIVE_RESULT;
        }

        LoA_FirstContactCMD.setDiplomacyResult(result);
        memory.set(LoA_MemFlags.CFC_DIPLOMACY_FINISHED, true);
    }


	public static class LoA_ScoutShootResult implements EngagementResultAPI {
		protected BattleAPI battle;
		protected LoA_ScoutShootResultForFleet winnerResult, loserResult;

		public LoA_ScoutShootResult(BattleAPI battle, CampaignFleetAPI winner, CampaignFleetAPI loser) {
			this.battle = battle;
			winnerResult = new LoA_ScoutShootResultForFleet(winner);
            winnerResult.setWinner(true);
			loserResult = new LoA_ScoutShootResultForFleet(loser);
		}

		public BattleAPI getBattle() {
			return battle;
		}

		public boolean didPlayerWin() {
            return true;
			//return winnerResult.getFleet() != null && winnerResult.getFleet().isPlayerFleet();
//			return winnerResult.getFleet() != null && Misc.isPlayerOrCombinedContainingPlayer(winnerResult.getFleet());
		}

		public EngagementResultForFleetAPI getLoserResult() {
			return loserResult;
		}

		public EngagementResultForFleetAPI getWinnerResult() {
			return winnerResult;
		}

		public boolean isPlayerOutBeforeEnd() {
			return false;
		}

		public void setPlayerOutBeforeEnd(boolean playerOutBeforeEnd) {
		}

		public void setBattle(BattleAPI battle) {
			this.battle = battle;
		}

		public CombatDamageData getLastCombatDamageData() {
			return null;
		}

		public void setLastCombatDamageData(CombatDamageData lastCombatData) {

		}
	}

	public static class LoA_ScoutShootResultForFleet implements EngagementResultForFleetAPI {
		protected CampaignFleetAPI fleet;
		protected FleetGoal goal;
		protected boolean winner = false;
		protected List<FleetMemberAPI> deployed = new ArrayList<FleetMemberAPI>();
		protected List<FleetMemberAPI> reserves = new ArrayList<FleetMemberAPI>();
		protected List<FleetMemberAPI> destroyed = new ArrayList<FleetMemberAPI>();
		protected List<FleetMemberAPI> disabled = new ArrayList<FleetMemberAPI>();
		protected List<FleetMemberAPI> retreated = new ArrayList<FleetMemberAPI>();

		public LoA_ScoutShootResultForFleet(CampaignFleetAPI fleet) {
			this.fleet = fleet;
		}

		public List<FleetMemberAPI> getDeployed() {
			return deployed;
		}
		public List<FleetMemberAPI> getDestroyed() {
			return destroyed;
		}
		public List<FleetMemberAPI> getDisabled() {
			return disabled;
		}
		public CampaignFleetAPI getFleet() {
			return fleet;
		}
		public FleetGoal getGoal() {
			return goal;
		}
		public List<FleetMemberAPI> getReserves() {
			return reserves;
		}
		public List<FleetMemberAPI> getRetreated() {
			return retreated;
		}
		public List<DeployedFleetMemberAPI> getAllEverDeployedCopy() {
			return null;
		}
		public boolean isWinner() {
			return winner;
		}
		public void setWinner(boolean winner) {
			this.winner = winner;
		}
		public void resetAllEverDeployed() {
		}
		public void setGoal(FleetGoal goal) {
			this.goal = goal;
		}
		public boolean isPlayer() {
			return false;
		}

		public boolean enemyCanCleanDisengage() {
			// TODO Auto-generated method stub
			return false;
		}
	}
}
