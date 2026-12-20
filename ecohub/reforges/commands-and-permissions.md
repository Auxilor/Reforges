---
title: "Commands and Permissions"
sidebar_position: 3
---

Every command Reforges adds, with the permission node that controls it. `/reforge` and the base `/reforges` command (`reforges.command.reforges`) are for everyone by default; the rest default to operators. `reforges.command.*` grants every command, and `reforges.*` every permission.

| Command                                    | Description                                                                   | Permission                 |
|--------------------------------------------|-------------------------------------------------------------------------------|----------------------------|
| `/reforge`                                 | Open the reforge menu for yourself                                            | `reforges.command.reforge` |
| `/reforges apply <reforge> [player]`       | Apply a reforge to the item you're holding (optionally target another player) | `reforges.command.apply`   |
| `/reforges give <player> <stone> [amount]` | Give a player a reforge stone (e.g. `/reforges give <player> lavish 2`)       | `reforges.command.give`    |
| `/reforges open <player>`                  | Open the reforge menu for another player                                      | `reforges.command.open`    |
| `/reforges reload`                         | Reload the plugin                                                             | `reforges.command.reload`  |

<hr/>

## Where to go next

- **The gameplay:** see what `/reforge` opens in [The Gameplay](the-gameplay).
- **Make a reforge:** create reforges to `apply` and `give` in [How to Make a Reforge](how-to-make-a-custom-reforge).
- **Config:** customise the menu in [Plugin Config](plugin-config).