package data.missions.al_all_vs_society;

import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import loa.ids.LoA_Ids;
import data.missions.BaseRandomloaMissionDefinition;

public class MissionDefinition extends BaseRandomloaMissionDefinition
{
    @Override
    public void defineMission(MissionDefinitionAPI api)
    {
        chooseFactions(null, LoA_Ids.LoA_Factions.ARS);
        super.defineMission(api);
    }
}
