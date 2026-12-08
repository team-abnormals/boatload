* There was some minor internal refactoring; **you may want to back up your world!**
  * The only issue that might appear is that some in-world boats may revert to Oak.
  * Break them and keep them in your inventory before updating to make sure this does not happen!
* Boats with Banners will now render a Banner icon as an item (configurable)
* Barrels can now be put in Boats and Minecarts
* Rafts with Chests or Furnaces will now show some of the cushion overlay as an item
* Banners and Cushions can now be added to vehicles via crafting, not just in-world (configurable)
* Chests, Furnaces, and other vehicle contents can now be added and removed from vehicles in-world, not just from crafting (configurable)
  * This feature may not work properly with mods that do not extend Boat.Type (which they should be doing)
  * Our mods do not do this quite yet, but will be slowly switching over
* Boats with Chests will now show their dynamic chest type name in the container name
* Boats will now play their plank's place, hit, and break sound when placed, hit, and broken (configurable)
* Stripped a lot of redundancies and duplicated code out of the mod, and converted new boat types to a NeoForge enum extension of vanilla's Boat.Type
  * All of our mods will switch to this shortly
  * BoatloadBoatTypes should be updated to include a reference to a vanilla Boat.Type
* Fixed some crashes with Vanilla Backport