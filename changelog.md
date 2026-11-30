* Right-clicking a Boat or Minecart with a wool carpet will give it a cushion!
  * On 26.3+, this will be changed to use Vanilla's cushion items
  * Mobs will not enter vehicles with cushions
  * Cushions are retained when the boat is broken, and can be sheared to get the item back
  * The interaction is fully data-driven, using datamaps and paletted permutations
    * This means it is very easy to change the interaction to use a backported cushion mod, or a different colored item instead of carpets
    * This also means it is very easy to add compatibility with mods that add more dyes
* Boats and Minecarts with Chests will now display the chest variant they are crafted with
  * This will show in the name, as an item, and in-world
  * The item model change requires 3 small textures, everything else is dynamic
  * All of our mods will support this feature eventually, currently just Woodworks is supported
  * All mods need to add to support this is add the following textures: 
    * `/assets/<modid>/textures/item/chest_boat/<chest_name>.png`
    * `/assets/<modid>/textures/item/chest_raft/<chest_name>.png`
    * `/assets/<modid>/textures/item/chest_minecart/<chest_name>.png`
* Added Boats and Minecarts with Ender Chests
  * All functionalities of Ender Chests, just a little more portable!
  * Even give off Ender Chest particles
  * As expected, can not interaction with hoppers
* Named vehicles will now display their name on each side
  * Name Tags are now usable on Boats and Minecarts
  * You can right-click a vehicle with dye or glow ink to change how the text is displayed
* Added a client option for 'boat corners', giving boats a squared off model
* Boats now retain their banners when broken
  * They can be sheared off to get the banner item back
* Added config options for all features
  * Furnace Boat and Large Boat recipe configs will not instantly apply to other mods recipes, wait for those to update
* Fixed a missing pixel on Wide Bamboo Rafts