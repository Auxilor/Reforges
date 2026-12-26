---
title: "Plugin Config"
sidebar_position: 4
---

`config.yml` controls the reforge menu, the default price, and how reforges show on items. It lives at `/plugins/Reforges/config.yml`. Edit it, then run `/reforges reload` to apply your changes.

:::warning
`no-offhand` only takes effect after a full server restart; `/reforges reload` will not apply it.
:::

## Default config.yml

```yaml
discover-recipes: true # If reforge stone recipes show in the recipe book once unlocked.
no-offhand: false # If true, reforges never apply to the offhand slot. Needs a restart, not a reload.

# If a reward allows permission multipliers, the weights
# will be multiplied by highest-priority multiplier that a player
# has permission for - i.e. if a player has both vip and mvp permissions,
# than they'll have the mvp one applied as it has a higher priority.
price-multipliers:
  - permission: reforges.mutliplier.vip
    multiplier: 0.8 # 20% off.
    priority: 1
  - permission: reforges.mutliplier.mvp
    multiplier: 0.7 # 30% off.
    priority: 2

gui:

  mask:
    # The way the mask works is by having a list of materials
    # And then a pattern to use those materials.

    # The pattern is the rows in the GUI
    # Each line must be 9 long, and the number of lines sets the number of rows in the GUI (1 to 6)
    # A zero represents nothing
    # A 1 represents the first material
    # A 2 represents the second material
    # And so on, you can add up to 9.

    materials:
      - black_stained_glass_pane
      - magenta_stained_glass_pane
    pattern:
      - "011111110"
      - "012202210"
      - "012111210"
      - "010111010"
      - "011111110"
      - "011101110"
  show-allowed:
    allow-material: lime_stained_glass_pane # Shown in a marked slot when the item can be reforged.
    deny-material: red_stained_glass_pane # Shown in a marked slot when it cannot.

    # 1 is a show-allowed slot,
    # 0 is not.
    pattern:
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"
      - "100000001"

  activator-slot: # The slot players click to reforge.
    row: 2
    column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  stone-slot: # The slot a reforge stone goes in.
    row: 4
    column: 7

  item-slot: # The slot the item to reforge goes in.
    row: 4
    column: 3

  close: # The button that closes the menu.
    item: barrier
    location:
      row: 6
      column: 5
    locations: [ ] # Optional list of row/column slots. If set, the button shows in each of them instead of row/column.

  allow: # The activator item when an item is ready to reforge.
    item: anvil
    name: "&aReforge Item"
    lore:
      - '&7Reforges the item on the left, giving'
      - '&7it a random item modifier that'
      - '&7boosts its stats.'
      - ''
      - '&7Price:'
      - '%price%' # Replaced with the current reforge price.
      - ''
      - '&eClick to reforge!'

  allow-stone: # The activator item when a reforge stone is loaded.
    item: anvil
    name: "&aReforge Item"
    lore:
      - '&7Reforges the item on the left with'
      - '&7a reforge stone, giving it'
      - '&7the %stone%&7 reforge to' # %stone% is the loaded stone's reforge name.
      - '&7boost its stats.'
      - ''
      - '&7Price:'
      - '%price%'
      - ''
      - '&eClick to reforge!'

  no-item: # The activator item when the item slot is empty.
    item: anvil
    name: "&eReforge Item"
    lore:
      - '&7Place an item on the left to'
      - '&7reforge it! Reforging items adds a'
      - '&7random modifier to the item that'
      - '&7grants stat boosts'

  invalid-item: # The activator item when the placed item cannot be reforged.
    item: barrier
    name: "&cError!"
    lore:
      - '&7You cannot reforge this item!'

  sound: # Played on a successful reforge.
    enabled: true
    sound: BLOCK_ANVIL_USE
    pitch: 1
    volume: 1
    category: PLAYERS

  open-sound: # Played when the menu opens.
    enabled: true
    sound: BLOCK_ANVIL_PLACE
    pitch: 0.8
    volume: 1
    category: UI

  stone-sound: # Played when a reforge stone is applied.
    enabled: true
    sound: ENTITY_ENDER_DRAGON_HURT
    pitch: 0.5
    volume: 1
    category: PLAYERS

  cannot-afford-sound: # Played when the player can't afford the reforge.
    enabled: true
    sound: ENTITY_VILLAGER_NO
    pitch: 0.8
    volume: 1
    category: PLAYERS

reforge:
  price: # Default cost to reforge, unless a reforge sets its own. See https://hub.auxilor.io/wiki/eco/the-price-lookup-system
    value: 7500
    type: coins
    display: "&6$%value%"

  cost-exponent: 1.15 # Price scales as (times this item has been reforged ^ exponent) * price. Reforge stones use their own stone.cost-exponent instead.

  show-reforgable: true # If reforgable items get the suffix below added to their lore.
  reforgable-suffix: # Lore appended to items that can be reforged.
    - ""
    - "&8This item can be reforged!"

  display-in-lore: true # If a reforge's description shows in the item's lore.
  display-in-name: true # If the reforge name shows in the item's name.

  reforged-prefix: # Lore shown above a reforged item's description; %reforge% is the reforge name.
    - ""
    - "%reforge%"
```

<hr/>

## Where to go next

- **Make a reforge:** turn this menu into something to apply in [How to Make a Reforge](how-to-make-a-custom-reforge).
- **Prices:** see the price formats in the [eco prices docs](https://hub.auxilor.io/wiki/eco/the-price-lookup-system).
- **Commands:** manage the plugin from [Commands and Permissions](commands-and-permissions).