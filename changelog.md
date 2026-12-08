* Boats with Banners will now render a Banner icon overlay as an item (configurable)
* Barrels can now be put in Boats and Minecarts
* Rafts with Chests or Furnaces will now show some of the cushion overlay as an item
* Banners and Cushions can now be added to vehicles via crafting, not just in-world (configurable)
* Chests, Furnaces, and other vehicle contents can now be added and removed from vehicles in-world, not just from crafting (configurable)
  * This feature may not work properly with mods that do not extend Boat.Type (which they should be doing)
  * Our mods do not do this quite yet, but will be slowly switching over
* Boats with Chests will now show their dynamic chest type name in the container name
* Boats will now play their plank's place, hit, and break sound when placed, hit, and broken (configurable)
* Stripped a lot of redundancies and duplicated code out of the mod, and converted new boat types from Blueprint's deprecated boat extension to a NeoForge enum extension of vanilla's Boat.Type
  * The only issues that should appear is that some in-world boats may revert to Oak, and that many modded Large Boats and Boats with Furnaces may appear as Oak
  * Break them and keep them in your inventory before updating to make sure this does not happen!
  * This issue will only occur with mods that do not extend Boat.Type, and will be fixed by them updating to do so 
  * Respective BoatloadBoatTypes should also be updated to include a reference to a vanilla Boat.Type
  * I understand some of these bugs are annoying, but they will overall benefit the mod greatly, and will be fixed shortly!
* Fixed some crashes with Vanilla Backport