## 2.0.0 "Legacy Reignited"
Based on LoA 2.0 Dev version

### Gameplay
- All generation of Anarakaad (lizard people) star systems and related events should be disabled 
- Reduced spawn weights for ARS exports to all importing factions
- Added generic comm people to ARS station markets.
- New custom Icon for "A Scent of Adventure" quest.
- The Pirate interceptor fleet in "A Scent of Adventure" no longer appears on top of the player.
- Goal of "A Scent of Adventure" now won't be able to spawn in abyssal, hidden and some other star systems.
- "A Mysterious Lancer" quest now contains more intel info in its intel description.
- Monogram Railgun (Fighter): Min spread increased (0 => 1), spread per shot increased (0 => 0.2)
- Monogram Railgun, Monogram Railgun (Fighter), Monogram Shredder: added PD and PD also hints, will target missiles if no other targets are in range.
- Monogram Railgun: Range reduced from 1000 to 600
- Monogram Railgun: Min spread increased (0 => 1), spread per shot increased (0.1 => 0.2)
- Monogram Shredder: Spread per shot increased (0.1 => 0.2)
- Monodrone Combat Drone: Maximum Engagement Range reduced (4000 => 2000)
- Babyhawk Combat Drone: Maximum Engagement Range reduced (4000 => 2000)

- Improved Lancer-class:
  1. Reworked Spatial Lensing hullmod: now trades fire rate for increased damage, allowing small energy weapons punch better against armor
  2. Phase Dive gets +1 charge and generates half of its hard flux cost while active
  3. Phase Dive also now can't cause overload and can be activated at any flux level

Nex specific changes
- Reworked market abandonment mechanic of ARS
  1. Now ARS can keep markets it captures if it is at full strength already. Still will discard them if ARS loses strength
  2. Kept markets under ARS control receive special Overseer Goverment condition, reflecting their fragile standing
  2. If market size is 5+ or it's story critical ARS will "raid" market either when discarding it after losing strength or if market was captured while bellow full strength
  3. "Raided" markets receive temporary negative conditions. Severity of negative effect decreases over time
  4. Nex created colonies if captured by ARS can still be abandoned fully if they under size 5
  5. Added pop up on campaign UI when ARS abandons or raids market

### Other
- Lancer got slight outline phase glow in addition to its coils
- Electron Repeater: Added description
- Miniaturized Electron Rifle: Added description
- Monogram Railgun for Monodrone Combat Drone renamed to Monogram Railgun (Fighter) to highlight differences in use and stats.
- Pellet Gun for Duke Heavy Gunboat renamed to Pellet Gun (Fighter) to highlight differences in use and stats.
- Bongo CIWS for Duke Heavy Gunboat renamed to Bongo CIWS (Fighter) to highlight differences in use and stats.
- Lighthouse for Baron Gunboat renamed to Lighthouse (Fighter) to highlight differences in use and stats.
- Cone MRM for Baron Gunboat renamed to  Cone MRM (Fighter) to highlight differences in use and stats.

### Bugfixes
- Fixed portraits not being available to player selection.
- Fixed bug with Void Extraction failing to get description for AI core effects
- Reduced deviation chance for Rod missiles on high game speeds and/or with ECCM

### Backend
- Most of src was reorganized and standardized.
- Most of ids for ships, hullmods, ship systems and so on been changed to use loa_ prefix
- ARS and Salvation initiative ships use updated id format (ex: `loa_mt_fox_g`), Anarakaad ships are pending for similar change
- Some of ids for the weapons were changed to use loa_ prefix