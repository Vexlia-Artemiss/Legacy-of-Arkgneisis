package data.scripts.shipsystems;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import com.fs.starfarer.api.combat.ShipSystemAPI.SystemState;
import com.fs.starfarer.api.combat.ShipwideAIFlags.AIFlags;
import com.fs.starfarer.api.impl.combat.BaseShipSystemScript;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.loading.WeaponSlotAPI;
import com.fs.starfarer.api.util.Misc;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lwjgl.util.vector.Vector2f;

import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Shield disruption system, which also fires off some visual details
 * @author Nicke535
 */
public class loa_shield_destabilizer_system extends BaseShipSystemScript {
	//A unique string identifier making sure the system doesn't stack with itself
	private static final String DEBUFF_STRING_KEY = "loa_shield_destabilizer_debuff_key";

	//Separate unique string identifier which indicates where the AI script can find if the ship is debuffed or not
	//Will have the ship ID appended for the "full" key
	public static final String AI_NOTE_STRING_KEY = "loa_shield_destabilizer_is_affected";

	//Path to the debuff's icon
	private static final String DEBUFF_ICON_PATH = "graphics/icons/hullsys/drone_sensor.png";

	//Duration of the debuff
	private static final float DEBUFF_DURATION = 3f;

	//Damage multiplier for the target's shield
	public static final float DAM_MULT = 2f;

	//Range of the system
	public static final float RANGE = 1500f;

	//Color of the text pop-up that spawns
	public static final Color TEXT_COLOR = new Color(255,155,55,255);

	//Arc configuration: there are three kinds of arcs, Charge arcs [chargeup], Final arcs [when finishing activation], and Debuff arcs [spawns on the enemy shield from the debuff]
	private static final float ARC_CHARGE_SPAWN_RATE = 5f; //Per second, approximately. Multiplied by Charge Level
	private static final float ARC_DEBUFF_SPAWN_RATE = 5f; //Per second, approximately.

	//How "far" an arc is allowed to travel along the target's shield (and how far it needs to travel at a minimum), per arc spawn
	//The minimum spawn range is ignored if the target's shield is too tiny to fit it
	private static final float ARC_JUMP_MIN_ANGLE = 5f;
	private static final float ARC_JUMP_MAX_ANGLE = 45f;

	//"True" size is randomized between these values
	private static final float MIN_CHARGE_ARC_SIZE = 10f;
	private static final float MAX_CHARGE_ARC_SIZE = 20f;
	private static final float MIN_FINAL_ARC_SIZE = 40f;
	private static final float MAX_FINAL_ARC_SIZE = 50f;
	private static final float MIN_DEBUFF_ARC_SIZE = 10f;
	private static final float MAX_DEBUFF_ARC_SIZE = 20f;

	//The sound that each of the three arcs makes
	private static final String CHARGE_ARC_SOUND = "loa_shield_disruptor_zap";
	private static final String FINAL_ARC_SOUND = "loa_shield_disruptor_boom";
	private static final String DEBUFF_ARC_SOUND = "loa_shield_disruptor_zap";

	//How far away charge-up arcs are allowed to propagate, at most
	private static final float CHARGE_ARC_RANGE = 150f;

	//Arc color. Used for all three arc types
	private static final Color ARC_COLOR_FRINGE = new Color(25, 150, 255);
	private static final Color ARC_COLOR_CORE = new Color(255, 255, 255);

	//Internal script variables
	private boolean hasRun = false;
	private ShipAPI lockedTarget = null;
	private Set<ShipAPI> currentlyAffectedTargets = new HashSet<>();

	public void apply(MutableShipStatsAPI stats, final String id, State state, float effectLevel) {
		ShipAPI ship = null;
		if (stats.getEntity() instanceof ShipAPI) {
			ship = (ShipAPI) stats.getEntity();
		} else {
			return;
		}
		if (Global.getCombatEngine().isPaused()) {
			return;
		}

		//In case we run while off, due to .system file
		if (state == State.COOLDOWN || state == State.IDLE) {
			unapply(stats, id);
			return;
		}

		//Find and lock onto a target when we start charge-up
		if (state == State.IN && lockedTarget == null) {
			lockedTarget = findTarget(ship);
		}
		//If we SOMEHOW lost the target between checking the system usability and activation, just return and try to find a new target next frame
		//This should be effectively impossible, but might be possible in rare circumstances
		if (lockedTarget == null) {
			return;
		}

		//We're charging up, so spawn lightning out of our slot into space
		if (state == State.IN) {
			//Only have a chance to spawn each frame
			if (Math.random() < ARC_CHARGE_SPAWN_RATE * effectLevel * Global.getCombatEngine().getElapsedInLastFrame()) {
				WeaponSlotAPI slot = pickSlot(ship, lockedTarget);
				float angleToTarget = VectorUtils.getAngle(slot.computePosition(ship), lockedTarget.getLocation());
				Vector2f targetPos = MathUtils.getPoint(slot.computePosition(ship), (float)Math.random()*CHARGE_ARC_RANGE,angleToTarget+MathUtils.getRandomNumberInRange(-30f, 30f));
				Global.getCombatEngine().spawnEmpArcVisual(slot.computePosition(ship), ship, targetPos, null,
						MathUtils.getRandomNumberInRange(MIN_CHARGE_ARC_SIZE, MAX_CHARGE_ARC_SIZE),
						ARC_COLOR_FRINGE,
						ARC_COLOR_CORE);
				Global.getSoundPlayer().playSound(CHARGE_ARC_SOUND, 1f, 1f, slot.computePosition(ship), new Vector2f(0f, 0f));
			}
		}

		//Only apply the buff itself and spawn the final arc once per charge
		if (state == State.ACTIVE && !hasRun) {
			hasRun = true;
			if (lockedTarget.getFluxTracker().showFloaty() ||
					ship == Global.getCombatEngine().getPlayerShip() ||
					lockedTarget == Global.getCombatEngine().getPlayerShip()) {
				lockedTarget.getFluxTracker().showOverloadFloatyIfNeeded("Shield destabilized!", TEXT_COLOR, 4f, true);
			}
			Global.getCombatEngine().addPlugin(new DebuffHandler(lockedTarget, this));

			//Also spawn a final lighting bolt to the target
			WeaponSlotAPI slot = pickSlot(ship, lockedTarget);
			Global.getCombatEngine().spawnEmpArc(ship, slot.computePosition(ship), ship, lockedTarget, DamageType.ENERGY,
					100f,
					100f,
					99999999f,
					"",
					MathUtils.getRandomNumberInRange(MIN_FINAL_ARC_SIZE, MAX_FINAL_ARC_SIZE),
					ARC_COLOR_FRINGE,
					ARC_COLOR_CORE);
			Global.getSoundPlayer().playSound(FINAL_ARC_SOUND, 1f, 1f, slot.computePosition(ship), new Vector2f(0f, 0f));
		}
	}
	
	
	public void unapply(MutableShipStatsAPI stats, String id) {
		//Un-lock our target and reset hasRun. That's it
		lockedTarget = null;
		hasRun = false;
	}


	//Utility function, picks a slot for us to send our lightning from
	private WeaponSlotAPI pickSlot(ShipAPI source, ShipAPI target) {
		//We go through each slot and check how close we are angle-wise to the target
		WeaponSlotAPI closest = null;
		float closestAngleDiff = 0f;
		for (WeaponSlotAPI slot : source.getHullSpec().getAllWeaponSlotsCopy()) {
			//Only use System slots
			if (!slot.isSystemSlot()) {
				continue;
			}

			//If our closest slot is empty, no need to check angle
			if (closest == null) {
				closest = slot;
				closestAngleDiff = getAngleDiffAbs(slot.computeMidArcAngle(source), VectorUtils.getAngle(slot.computePosition(source), target.getLocation()));
				continue;
			}

			float angleDiffNewSlot = getAngleDiffAbs(slot.computeMidArcAngle(source), VectorUtils.getAngle(slot.computePosition(source), target.getLocation()));
			if (angleDiffNewSlot < closestAngleDiff) {
				closest = slot;
				closestAngleDiff = angleDiffNewSlot;
			}
		}

		return closest;
	}

	//Utility function, determines the distance between two angle values, in absolute terms
	private static float getAngleDiffAbs(float angle1, float angle2) {
		float diff = angle1-angle2;
		while (diff < -180f) {
			diff += 360f;
		}
		while (diff > 180f) {
			diff -= 360f;
		}
		return Math.abs(diff);
	}

	//Mostly Vanilla-stolen function, finds a target for us to target with the system
	protected ShipAPI findTarget(ShipAPI ship) {
		float range = getMaxRange(ship);
		boolean player = ship == Global.getCombatEngine().getPlayerShip();
		ShipAPI target = ship.getShipTarget();
		if (target != null) {
			float dist = Misc.getDistance(ship.getLocation(), target.getLocation());
			float radSum = ship.getCollisionRadius() + target.getCollisionRadius();
			if (dist > range + radSum) target = null;
		} else {
			if (target == null || target.getOwner() == ship.getOwner()) {
				if (player) {
					target = Misc.findClosestShipEnemyOf(ship, ship.getMouseTarget(), HullSize.FIGHTER, range, true);
				} else {
					Object test = ship.getAIFlags().getCustom(AIFlags.MANEUVER_TARGET);
					if (test instanceof ShipAPI) {
						target = (ShipAPI) test;
						float dist = Misc.getDistance(ship.getLocation(), target.getLocation());
						float radSum = ship.getCollisionRadius() + target.getCollisionRadius();
						if (dist > range + radSum) target = null;
					}
				}
			}
			if (target == null) {
				target = Misc.findClosestShipEnemyOf(ship, ship.getLocation(), HullSize.FIGHTER, range, true);
			}
		}
		
		return target;
	}

	protected float getMaxRange(ShipAPI ship) {
		return RANGE;
	}

	public StatusData getStatusData(int index, State state, float effectLevel) {
		//IMPORtANT!!!1!!1
		//Adds an "s" to the end if there's more than one target
		if (currentlyAffectedTargets.size() >= 2) {
			if (index == 0) {
				float damMult = 1f + (DAM_MULT - 1f);
				return new StatusData("" + (int)((damMult - 1f) * 100f) + "% more shield damage to targets", false);
			}
		} else if (currentlyAffectedTargets.size() == 1) {
			if (index == 0) {
				float damMult = 1f + (DAM_MULT - 1f);
				return new StatusData("" + (int)((damMult - 1f) * 100f) + "% more shield damage to target", false);
			}
		}
		return null;
	}


	@Override
	public String getInfoText(ShipSystemAPI system, ShipAPI ship) {
		if (system.isOutOfAmmo()) return null;
		if (system.getState() != SystemState.IDLE) return null;
		
		ShipAPI target = findTarget(ship);
		if (target != null && target != ship) {
			return "READY";
		}
		if ((target == null) && ship.getShipTarget() != null) {
			return "OUT OF RANGE";
		}
		if (target != null && (target.getShield() == null
				|| (!target.getShield().getType().equals(ShieldAPI.ShieldType.OMNI) && !target.getShield().getType().equals(ShieldAPI.ShieldType.FRONT)))) {
			return "INVALID TARGET";
		}
		return "NO TARGET";
	}


	//Note that shield-less ships cannot be activated on
	@Override
	public boolean isUsable(ShipSystemAPI system, ShipAPI ship) {
		ShipAPI target = findTarget(ship);
		return target != null && target != ship && target.getShield() != null && (target.getShield().getType().equals(ShieldAPI.ShieldType.OMNI) || target.getShield().getType().equals(ShieldAPI.ShieldType.FRONT));
	}

	//The class managing the actual debuff to our target
	private static class DebuffHandler extends BaseEveryFrameCombatPlugin {
		ShipAPI buffTarget;
		float lifetime;
		loa_shield_destabilizer_system originScript;
		float previousArcSpawnAngleOffset = -1000f; //Special value for initialization

		DebuffHandler(ShipAPI buffTarget, loa_shield_destabilizer_system originScript) {
			this.buffTarget = buffTarget;
			lifetime = DEBUFF_DURATION;
			this.originScript = originScript;
			originScript.currentlyAffectedTargets.add(buffTarget);
			Global.getCombatEngine().getCustomData().put(AI_NOTE_STRING_KEY+buffTarget.getId(), true);
		}

		@Override
		public void advance(float amount, List<InputEventAPI> events) {
			if (Global.getCombatEngine().isPaused()) {
				return;
			}

			lifetime -= amount;
			if (lifetime <= 0f || !Global.getCombatEngine().isEntityInPlay(buffTarget)) {
				removeBuffs();
				Global.getCombatEngine().removePlugin(this);
				originScript.currentlyAffectedTargets.remove(buffTarget);
				Global.getCombatEngine().getCustomData().remove(AI_NOTE_STRING_KEY+buffTarget.getId());
				return;
			}
			float damMult = 1f + (DAM_MULT - 1f);

			//To give the player the buff display if they're affected
			if (buffTarget == Global.getCombatEngine().getPlayerShip()) {
				Global.getCombatEngine().maintainStatusForPlayerShip(DEBUFF_STRING_KEY, DEBUFF_ICON_PATH,
						"Shield Destabilizer",
						"" + (int)((damMult - 1f) * 100f) + "% more shield damage taken",
						true);
			}

			buffTarget.getMutableStats().getShieldDamageTakenMult().modifyMult(DEBUFF_STRING_KEY, damMult);

			//Finally, there's a chance to spawn a decorative lightning arc each frame [though only if the target's shields are up]
			if (Math.random() < ARC_DEBUFF_SPAWN_RATE*amount && buffTarget.getShield().isOn()) {
				float angle1Offset;
				float shieldForwardAngle = buffTarget.getShield().getFacing();
				if (previousArcSpawnAngleOffset < -999f) {
					angle1Offset = MathUtils.getRandomNumberInRange(-buffTarget.getShield().getActiveArc()/2f, buffTarget.getShield().getActiveArc()/2f);
				} else {
					angle1Offset = previousArcSpawnAngleOffset;
				}

				//Now, the slightly trickier part: picking the second angle.
				float angle2Offset = angle1Offset;
				float angle2Jump = MathUtils.getRandomNumberInRange(ARC_JUMP_MIN_ANGLE, ARC_JUMP_MAX_ANGLE);
				if (Math.random() < 0.5f) {angle2Jump *= -1f;}
				if (angle2Offset + angle2Jump > buffTarget.getShield().getActiveArc()/2f
					|| angle2Offset + angle2Jump < -buffTarget.getShield().getActiveArc()/2f) {
					//We're outside the shield arc: test if flipping our direction would help
					if (angle2Offset - angle2Jump <= buffTarget.getShield().getActiveArc()/2f
							&& angle2Offset - angle2Jump >= -buffTarget.getShield().getActiveArc()/2f) {
						angle2Offset = angle2Offset - angle2Jump;
					} else {
						//Otherwise, we cap the jump so it fits within the arc (pretty much only comes into play on really small shields)
						angle2Offset = Math.min(buffTarget.getShield().getActiveArc()/2f, Math.max(-buffTarget.getShield().getActiveArc()/2f,angle2Offset + angle2Jump));
					}
				} else {
					angle2Offset = angle2Offset + angle2Jump;
				}
				previousArcSpawnAngleOffset = angle2Offset;

				Vector2f originPos = MathUtils.getPoint(buffTarget.getShield().getLocation(), buffTarget.getShield().getRadius(), angle1Offset+shieldForwardAngle);
				Vector2f targetPos = MathUtils.getPoint(buffTarget.getShield().getLocation(), buffTarget.getShield().getRadius(), angle2Offset+shieldForwardAngle);
				Global.getCombatEngine().spawnEmpArcVisual(originPos, buffTarget, targetPos, null,
						MathUtils.getRandomNumberInRange(MIN_DEBUFF_ARC_SIZE, MAX_DEBUFF_ARC_SIZE),
						ARC_COLOR_FRINGE,
						ARC_COLOR_CORE);
				Global.getSoundPlayer().playSound(DEBUFF_ARC_SOUND, 1f, 1f, originPos, new Vector2f(0f, 0f));
			} else if (buffTarget.getShield().isOff()) {
				previousArcSpawnAngleOffset = -1000f;
			}
		}

		private void removeBuffs() {
			//Clean up all our stat mods
			buffTarget.getMutableStats().getShieldDamageTakenMult().unmodify(DEBUFF_STRING_KEY);
		}
	}
}








