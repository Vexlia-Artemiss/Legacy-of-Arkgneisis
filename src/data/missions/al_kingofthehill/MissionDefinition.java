package data.missions.al_kingofthehill;

import com.fs.starfarer.api.fleet.FleetGoal;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;

public class MissionDefinition implements MissionDefinitionPlugin {

	public void defineMission(MissionDefinitionAPI api) {

		// Set up the fleets
		api.initFleet(FleetSide.PLAYER, "RSS", FleetGoal.ATTACK, false, 10);
		api.initFleet(FleetSide.ENEMY, "MS", FleetGoal.ATTACK, true, 10);

		// Set a blurb for each fleet
		api.setFleetTagline(FleetSide.PLAYER, "The RSS Monarch and support ships.");
		api.setFleetTagline(FleetSide.ENEMY, "A small mercenary fleet.");
		
		// These show up as items in the bulleted list under 
		// "Tactical Objectives" on the mission detail screen
		api.addBriefingItem("Destroy the mercenary fleet.");
		api.addBriefingItem("Your frigates are out-gunned.");
                api.addBriefingItem("Controlling the arrays at the center of the nebula will allow you to dictate the battle.");
                api.addBriefingItem("The RSS Monarch must survive.");
		
		// Set up the player's fleet
		api.addToFleet(FleetSide.PLAYER, "loa_hill_king", FleetMemberType.SHIP, "RSS Monarch", true);
                api.addToFleet(FleetSide.PLAYER, "loa_hill_thatcher", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.PLAYER, "loa_hill_walsh", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.PLAYER, "loa_hill_walsh", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.PLAYER, "loa_hill_walsh", FleetMemberType.SHIP, false);
			
		// Mark player flagship as essential
		api.defeatOnShipLoss("RSS Monarch");
		
		// Set up the enemy fleet
		api.addToFleet(FleetSide.ENEMY, "al_kingofthehill_falcon", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "al_kingofthehill_hammerhead", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_kingofthehill_hammerhead", FleetMemberType.SHIP, false);
		api.addToFleet(FleetSide.ENEMY, "al_kingofthehill_hound", FleetMemberType.SHIP, false);
                api.addToFleet(FleetSide.ENEMY, "al_kingofthehill_hound", FleetMemberType.SHIP, false);
		
		
		// Set up the map.
		float width = 18000f;
		float height = 18000f;
		api.initMap((float)-width/2f, (float)width/2f, (float)-height/2f, (float)height/2f);
		
		float minX = -width/2;
		float minY = -height/2;
		
		for (int i = 0; i < 15; i++) {
			float x = (float) Math.random() * width - width/2;
			float y = (float) Math.random() * height - height/2;
			float radius = 100f + (float) Math.random() * 900f; 
			api.addNebula(x, y, radius);
		}
		
		api.addNebula(minX + width * 0.5f, minY + height * 0.5f, 3000);
                api.addNebula(minX + width * 0.2f, minY + height * 0.5f, 2500);
                api.addNebula(minX + width * 0.3f, minY + height * 0.3f, 1500);
                api.addNebula(minX + width * 0.75f, minY + height * 0.5f, 2000);
                api.addNebula(minX + width * 0.6f, minY + height * 0.65f, 3500);
                api.addNebula(minX + width * 0.7f, minY + height * 0.3f, 1000);
                api.addNebula(minX + width * 0.7f, minY + height * 0.4f, 2000);
                api.addNebula(minX + width * 0.8f, minY + height * 0.2f, 1500);
                api.addNebula(minX + width * 0.4f, minY + height * 0.35f, 2500);
                api.addNebula(minX + width * 0.4f, minY + height * 0.7f, 2000);
		
		api.addObjective(minX + width * 0.5f + 1000, minY + height * 0.5f - 1000, "nav_buoy");
		api.addObjective(minX + width * 0.5f - 1000, minY + height * 0.5f + 1000, "nav_buoy");
                api.addObjective(minX + width * 0.5f, minY + height * 0.5f, "sensor_array");
		api.addObjective(minX + width * 0.5f + 1000, minY + height * 0.5f + 1000, "sensor_array");
                api.addObjective(minX + width * 0.5f - 1000, minY + height * 0.5f - 1000, "sensor_array");
		
		// Add an asteroid field
//		api.addAsteroidField(minX + width * 0.7f, minY + height * 0.5f, 45, 5000f,
//								20f, 70f, 50);
		// Add some planets.  These are defined in data/config/planets.json.
		api.addPlanet(0, 0, 200f, "irradiated", 350f, true);
	}

}






