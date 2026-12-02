## Bigger & Boater!

### Features
* Boats and Minecarts with Chests will now display the chest variant they are crafted with
  * This also shows up as an overlay on the item model
  * All of our mods will support this feature, starting with Woodworks!
  * All mods need to add to support this feature is add the following three item textures: 
    * `/assets/<modid>/textures/item/chest_boat/<chest_name>.png`
    * `/assets/<modid>/textures/item/chest_raft/<chest_name>.png`
    * `/assets/<modid>/textures/item/chest_minecart/<chest_name>.png`
* Added Boats and Minecarts with Ender Chests
  * All functionalities of Ender Chests, just a little more portable!
  * They even give off Ender Chest particles
  * As expected, these will not interact with hoppers
* Right-clicking a Boat or Minecart with a wool carpet will give it a cushion!
  * Eventually, on 26.3+, this will be changed to use Vanilla's cushion items
  * Mobs will not enter vehicles with cushions
  * Cushions are retained when the boat is broken, and can be sheared to get the item back
    * Like chests, an overlay with the cushion will render on the boat's item form
  * The interaction is fully data-driven, using datamaps and paletted permutations
    * This means it is very easy to change the interaction to use a backported cushion mod, or a different colored item instead of carpets
    * This also means it is very easy to add compatibility with mods that add more dyes
* Named vehicles will now display their name on each side
  * Name Tags are now usable on Boats and Minecarts
  * You can right-click a vehicle with dye or glow ink to change how the text is displayed
* Added a client option for 'boat corners', giving boats a squared off model
* Added integration with Vanilla Backport
  * Added Pale Oak & Poplar Boats with Furnaces
  * Added Large Pale Oak & Poplar Boats
  * Vehicle cushions will use actual Cushions instead of Carpets
  * Copper Chests can be put in Boats & Minecarts
    * Eventually, Copper Golems will be updated to interact with vehicles with Copper Chests, but this is not a priority
  * No variant chests work in Vanilla Backport boats quite yet due to two bugs on their end
    * Their boat recipes do not yet use a tag for the chest ingredient
    * Their boats do not update components properly
    * Issues are opened on their tracker, I imagine they will be fixed soon!
### Improvements
* Boats now retain their banners when broken
  * They can be sheared off to get the banner item back
  * The banner info will be displayed in the boat item's tooltip
* Added config options for all features
  * Many have additional options for tweaking the functionality of said feature
  * Furnace Boat and Large Boat recipe configs will not instantly apply to other mods recipes, wait for those to update
### Fixes
* Fixed a missing pixel on Wide Bamboo Rafts