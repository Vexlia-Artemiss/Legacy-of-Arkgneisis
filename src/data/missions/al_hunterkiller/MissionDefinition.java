package data.missions.al_hunterkiller;

import com.fs.starfarer.api.combat.BattleCreationContext;
import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.combat.EscapeRevealPlugin;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {

	public void defineMission(MissionDefinitionAPI api) {

		// Set up the fleets so we can add ships and fighter wings to them.
		// In this scenario, the fleets are attacking each other, but
		// in other scenarios, a fleet may be defending or trying to escape
		api.initFleet(FleetSide.PLAYER, "RSS", FleetGoal.ATTACK, false, 5);
		api.initFleet(FleetSide.ENEMY, "HSS", FleetGoal.ESCAPE, true, 5);

		// Set a small blurb for each fleet that shows up on the mission detail and
		// mission results screens to identify each side.
		api.setFleetTagline(FleetSide.PLAYER, "A small squadron under the command of Major Greene.");
		api.setFleetTagline(FleetSide.ENEMY, "The fleeing remains of a Hegemony flotilla.");
		
		// These show up as items in the bulleted list under 
		// "Tactical Objectives" on the mission detail screen
		api.addBriefingItem("The Hegemony fleet will attempt to flee towards the top of the map.");
                api.addBriefingItem("The more you kill, the better.");
		api.addBriefingItem("Some of their captains may try to be heroes, don't get bogged down.");
		api.addBriefingItem("The enemy is damaged but heavily armed, do not underestimate them.");
//		api.addBriefingItem("Disable as many enemy ships as you can");
//		api.addBriefingItem("The Deimos must survive");
		
		// Set up the player's fleet.  Variant names come from the
		// files in data/variants and data/variants/fighters
		//api.addToFleet(FleetSide.PLAYER, "medusa_Attack", FleetMemberType.SHIP, "Deimos", true);
		api.addToFleet(FleetSide.PLAYER, "loa_hunter_macnamara", FleetMemberType.SHIP, "RSS Peltation", true);
		api.addToFleet(FleetSide.PLAYER, "loa_hunter_reid", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.PLAYER, "loa_hunter_reid", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.PLAYER, "loa_hunter_fox", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.PLAYER, "loa_hunter_fox", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.PLAYER, "loa_hunter_fox", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.PLAYER, "loa_hunter_fox", FleetMemberType.SHIP, false);
		
		//api.defeatOnShipLoss("Deimos");
		
		// Set up the enemy fleet.
		api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_dominator", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_enforcer", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_enforcer", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_enforcer", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_condor", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_condor", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_lasher", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_hound", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_hound", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_hunterkiller_hound", FleetMemberType.SHIP, false);
                //api.addToFleet(FleetSide.ENEMY, "tarsus_Standard", FleetMemberType.SHIP, false);
                //api.addToFleet(FleetSide.ENEMY, "tarsus_Standard", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "dram_Light", FleetMemberType.SHIP, false);
                //api.addToFleet(FleetSide.ENEMY, "dram_Light", FleetMemberType.SHIP, false);
                
		
		
		// Set up the map.
		float width = 18000f;
		float height = 24000f;
		api.initMap((float)-width/2f, (float)width/2f, (float)-height/2f, (float)height/2f);
		
		float minX = -width/2;
		float minY = -height/2;
		
		// All the addXXX methods take a pair of coordinates followed by data for
		// whatever object is being added.
		
		// And a few random ones to spice up the playing field.
		// A similar approach can be used to randomize everything
		// else, including fleet composition.
		for (int i = 0; i < 7; i++) {
			float x = (float) Math.random() * width - width/2;
			float y = (float) Math.random() * height - height/2;
			float radius = 100f + (float) Math.random() * 800f; 
			api.addNebula(x, y, radius);
		}
		
                
		api.addObjective(minX + width * 0.8f, minY + 3000, "nav_buoy");
				
		api.addObjective(minX + width * 0.5f, minY + height * 0.25f, "sensor_array");
		
		api.addObjective(minX + width * 0.3f, minY + height * 0.5f, "nav_buoy");
//		api.addObjective(minX + width * 0.7f + 1000, minY + height * 0.25f - 1000, "comm_relay");
		//api.addObjective(minX + width * 0.8f, minY + height * 0.75f, "nav_buoy");
		//api.addObjective(minX + width * 0.2f, minY + height * 0.25f, "nav_buoy");
		api.addAsteroidField(minX + width * 0.5f, minY + height * 0.5f, 90, 18000f,
								20f, 70f, 50);
                api.addAsteroidField(minX + width * 0.5f, minY + height * 0.5f, 90, 18000f,
								20f, 70f, 50);
		//api.getContext().setInitialEscapeRange(3500);
		
		BattleCreationContext context = new BattleCreationContext(null, null, null, null);
		context.setInitialEscapeRange(7000f);
		api.addPlugin(new EscapeRevealPlugin(context));
	}
}
