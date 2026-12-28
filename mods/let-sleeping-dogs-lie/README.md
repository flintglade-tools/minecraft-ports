# Let Sleeping Dogs Lie

Dogs that have been sitting for 15 seconds lie down. There are ten poses to mix, so a pack of them looks like a pack of dogs. They get up when you walk over.

It runs on your client only and works on any server.

## Settings
Open them from Mod Menu, or edit `config/letsleepingdogslie.toml`.

- **timeBeforeLie** (300): how long a dog sits first, in ticks. 20 ticks are a second
- **rangeBeforeGettingUp** (3): how close someone must be, in blocks
- **getsUpFor** (OWNER): `NOBODY`, `OWNER`, `PLAYERS` or `ANY_LIVING_ENTITY`
- **playSoundWhenLieStateChanges** (on): whine when lying down, bark when getting up
- **dogsSpawnLying** (on): dogs that are already sitting when they come into view are lying down
- **enabledPoses**: remove the ones you don't want

## Install
Needs Fabric and Cloth Config. Mod Menu is optional.

## Changed from the original
- It no longer needs iChunUtil. Settings start fresh.
- Puppies have poses of their own, on their bellies.
- Dogs are also lying when you come back to them, not only when you join the world.
- A dog named iChun no longer spins.

## Credit
[Let Sleeping Dogs Lie by iChun](https://github.com/iChun/LetSleepingDogsLie), brought to Minecraft 26.4 in December 2026. Same licence as the original: LGPL 3.0.
