# Gameplay Mechanics

This is the canonical reference for Tectonics' gameplay mechanics.
If the actual behavior doesn't match this reference, the code is wrong.

## Movement and abilities

The player may:

* Walk
* Run
* Jump
* Throw a grappling hook, immediately pulling the player in a straight line to the tile in the direction of the player's mouse and then releasing them.
  * This has a cooldown. The player is not Spider Man.
* Rope over a ledge (quiet, but slow, and can only move straight down).
  * Tentatively does *not* leave behind a climbable rope entity.
* Throw a rock

### Running

Holding Shift while moving horizontally on the ground puts the player into a running state (standing still while holding Shift or being airborne does not count as running):

* **Air:** only accelerates past walking speed while grounded.
* **Releasing Shift:** on the ground, speed smoothly decelerates back down toward walking speed at `30.0` tiles/s². In the air, horizontal momentum above walking speed is maintained until landing.

### Coyote time

After walking off a ledge without jumping, the player retains a brief `0.08 s` grace period during which a jump input is still allowed as if they were grounded. The timer resets whenever the player is grounded and is consumed immediately when a jump fires.

### Jump buffering

If the player presses jump up to `0.08 s` before touching the ground, the press is buffered and automatically executes on the first tick they become grounded. The buffer is consumed immediately when the jump fires.

### Asymmetric jump gravity

Gravity is stronger while falling than while rising so jumps feel snappy rather than floaty. Relative to world gravity (`-2.0` tiles/s²), the effective multipliers are:

* **Ascending (`vy > 0`):** `12×` (`24.0` tiles/s², `~0.54 s` to peak).
* **Falling (`vy < 0`):** `16×` (`32.0` tiles/s², `~0.47 s` to fall back down).

### Maximum jump height

A full jump reaches a peak height of **`3.5` tiles** (derived from the effective ascent gravity so launch velocity is `~12.96` tiles/s). Holding jump through the ascent reaches full height; releasing jump early while still moving upward multiplies vertical velocity by `0.5`, cutting the remaining rise for a shorter hop. At full walking speed (`5.0` tiles/s), a full jump covers roughly `5` tiles horizontally (roughly `7` tiles at full running speed, `7.0` tiles/s).

### Air control

While airborne, the player can accelerate left or right up to walking speed (`5.0` tiles/s) using the horizontal walking force (`5.0`). Holding Shift mid-air does not accelerate past walking speed, though speed carried from a running jump is preserved until landing (no impact-friction stop). Air deceleration is intentionally looser than ground deceleration:

* **Stopping (no directional input):** `4.0` tiles/s² in the air (vs. `30.0` tiles/s² on the ground).
* **Reversing direction:** `15.0` tiles/s² in the air (vs. `35.0` tiles/s² on the ground).

### Grappling hook

The player can throw a grappling hook in the direction of the mouse cursor (right-click) with a limited range:

* **Targeting and misses:** Only solid terrain tiles within range can be grappled. If the hook hits no valid terrain (or the hit point is already immediately next to the player), nothing happens and no cooldown is triggered.
* **Straight-line pull:** On a valid hit, gravity is temporarily suspended and the player is pulled straight toward the anchor point. The pull cannot be canceled or bent by movement or jump inputs until it releases.
* **Release:** The hook releases when the player reaches the tile or if the pull is blocked or times out, after which normal gravity and movement rules resume.
* **Cooldown:** The cooldown begins only after the hook releases, preventing immediate re-grappling.

## Tiles

There are these kinds of tiles:

* stone solid, angle, and corner variants.
* metal grates, horizontal and vertical
* decorative background tiles
* stream origin tiles
* invisible spawn points for entities, environmental hazards, and collectibles
* room exit tiles

These are under consideration:

* soft fall tiles / bouncy tiles
* noise absorbing tiles

## Noise

Noise is a central mechanic of Tectonics that allows entities to respond to player actions and each other.

These things create noise:

* Walking
* Running (more noise than walking)
* Jumping (noise at the point you jumped from)
* Falling (noise at the point you hit the ground, proportional to fall height)
* Grapping (noise at the point your grapple hits the cave)
* Running water (ambient, low aggregation sound for monsters)
* Throwing a rock (at the point the rock collides, proportional to the rock's velocity perpendicular to the surface)

These things will create noise if it makes for better gameplay (TBD):

* Idling (very low, but a zombie will notice you standing next to it)
* Monsters being disturbed
* Zombie idle sounds
* Stalactites crumbing (at the point the stalactite is hanging from)
* Stalactites colliding with the ground
* Monsters falling
* Collisions other than falling, proportional to velocity orthogonal to surface
* The cave shifting (comes from no particular origin, not subject to ray casting, fairly loud)

This category is open to expansion if it makes sense for more things to make noise.

Noise is implmenting using ray casting in the following way:

1. Noise is occluded by tiles (except for tiles that specifically don't occlude noise such as grates).
2. Wherever a noise is emitted or bounces, it is broadcast to every non-occluded entity as coming from that point.
3. Noise may bounce off of occluding tiles (except for tiles that specifically absorb noise--none planned yet) precisely one time.
   * The number of bounces may be increased if attenuation is sufficient that it doesn't lead to confusing behavior.
4. Noise is attenuated slightly with distance travelled and significantly with each bounce.

All noises are indicated with a visual indicator to help the player understand game mechanics. Tentatively, this indicator is purple squiggles at every origin and bounce point, size proportional to volume.

### Sound

Sound is noise as heard by the player. The player is just another entity, and when noise collides with the player, it is heard by the player in the stereo field as coming from the direction it came from at a volume level proportional to the noise's intensity.

It is possible for the same noise to come from multiple sources at once due to reflection. It may be desirable to apply a diffusion effect or slight delay on each bounce so that the player can audibly discern direct noise from bounced noise.

All of the items marked above as "creating noise if it makes for better gameplay"  are audible to the player even if they are not a formal part of the noise mechanic.

## Death

When a player comes into contact with an enemy or environmental hazard, the cavern is reset, including all entities, including the player.

## Enemies

All enemies kill the player on contact.

### Bats

Bats are triggered once total noise exceeds a certain threshold, and then they fly towards the enterance or exit of the cave. They initially head in the average direction of the noise before following a set (computed) path if nothing else gets their attention. They do not backtrack.

### Zombies

Zombies wander in the direction of the loudest noise emitted in the past several sections above a small threshold. If the loudest noise is player movement and total noise exceeds a certain threshold, the zombie will begin directly following the player until the cavern is completed. Alternatively, throwing a rock at a zombie has the same effect.

Zombies have exactly the same movement mechanics as players except for running, grappling, and ropes, but including any other features such as coyote time and maximum jump height and distance. They are dangerous pursuers once activated.

## Environmental hazards

These are:

* Long drops (not its own hazard per se, but falling too far makes a lot of noise and temporarily pins you in place)
* Stalactites (fall from the ceiling once you get near them or throw a rock at them)
* Stalagmites are hazards to land on or touch

We're also considering these hazards:

* Crumbling platforms (that disappear when the player lands on them or on a timer)
* Extending platforms (that come out of the walls either on a timer or when triggered)
