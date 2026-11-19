package data.missions.al_society_vs_all;

import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import data.missions.BaseRandomloaMissionDefinition;
import loa.ids.LoA_Ids;

public class MissionDefinition extends BaseRandomloaMissionDefinition
{
    @Override
    public void defineMission(MissionDefinitionAPI api)
    {
        chooseFactions(LoA_Ids.LoA_Factions.ARS, null);
        super.defineMission(api);
    }
}
