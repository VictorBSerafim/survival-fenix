# Survival Fenix

[![English](https://img.shields.io/badge/English-1f6feb?style=for-the-badge)](README.md)
[![Mudar para português](https://img.shields.io/badge/Portugu%C3%AAs-30363d?style=for-the-badge)](README.pt-BR.md)

A Paper 1.21.4 plugin that adds thirst, fall effects, adrenaline and slow healing in bed.

![The thirst bar: full, 6.5, 4, 2 and 0 drops](docs/thirst-bar.png)

It was written from scratch. The ideas come from data packs with similar themes, but none of their code, text or textures is used.

## Thirst

Ten drops at the top of the screen. They last about 40 minutes standing still, or about 24 minutes of constant sprinting. Drinking a water bottle refills the bar. It is saved per player, full again after a death, and paused in creative and spectator mode.

Thirst weakens you, but **it never deals damage and never kills**:

| Drops left | Healing from food | Damage you deal | Damage you take | Walking speed |
|---|---|---|---|---|
| 4 or less | half | normal | normal | normal |
| 2 or less | none | 15% less | normal | normal |
| 0 | none | 30% less | 15% more | 10% slower |

- Food is only spent on the healing you actually get.
- Potions, golden apples and beds heal as usual.
- Only attacks, projectiles and creature explosions hurt more. Falls, poison, hunger, fire and drowning don't.
- A hit you would survive is never raised into a deadly one.

## Falls

| Fall damage before armor | About | Effect |
|---|---|---|
| 5 | 8 blocks | Slowness I for 2 s |
| 9 | 12 blocks | Slowness II for 4 s, nausea for 5 s |
| 15 | 18 blocks | Slowness III for 6 s, nausea for 7 s |

Each level of Feather Falling takes 25% off the time, and level 4 cancels the effects. The fall damage itself is not changed.

## Low health

At 30% of your own maximum health or less, a hit gives Speed I and Strength I for 6 seconds, at most once every 5 minutes. Then comes Slowness I for 6 seconds. There is also a heartbeat only you can hear. It stops when your health goes above 30% or 30 seconds after the last damage.

## Bed

Lying in bed heals half a heart every 6 seconds. Getting up stops it, and lying down again starts the count over, so repeating it gives nothing extra.

## Installation

1. Back up your world.
2. Put [`survival-fenix-1.0.1.jar`](dist/survival-fenix-1.0.1.jar) in the server's `plugins` folder.
3. Restart the server.

All values are in `plugins/SurvivalFenix/config.yml`. In-game texts and the configuration are in Brazilian Portuguese.

## Good to know

- The thirst bar is a boss bar, so messages above the hotbar stay free for other plugins. Real boss bars show up together with it.
- The drops come from a texture pack. Without it, players see the amount in text and a blue bar. The pack makes the background of white boss bars transparent, which also affects white bars from other plugins.
- By default the plugin does not offer the pack: it expects another plugin to offer the drops with the id in `texturas.id-do-pacote-do-servidor`. To use this plugin on its own, turn on `texturas.enabled`.
- When upgrading from 1.0.0, the old `config.yml` is kept, with the plugin's own offer on. Once another plugin offers the drops, set `texturas.enabled` to `false`.
- If [vane](https://github.com/oddlama/vane) is installed with `force: true`, vane kicks players who decline or fail to download any pack, including this one.
- With [SimpleRevive](https://www.derekchen.dev/) 1.5.0.0, downed players get no adrenaline, tiredness or heartbeat, and their thirst is paused. SimpleRevive is optional.
- Effects from beacons and potions are kept.

## Building

You need JDK 21 and a Paper 1.21.4 (build 232) folder that has been started once.

```sh
./build.sh /path/to/jdk-21/bin /path/to/server
```

To rebuild the textures, zip the contents of `resource-pack` and update the `sha1` in `resources/config.yml`.

## Test status

Tested on a separate Paper 1.21.4 server with a simulated player, together with SimpleRevive 1.5.0.0, Hardcore Revive Fenix 1.2.0, Chestpack Fenix 1.4.1, Enderite Fenix 1.0.4 and vane 1.17.3: every thirst stage, drinking, falls, adrenaline, beds, deaths, downed players and a server restart.

The plugin has one task per second for all players and never goes through other creatures. On the test PC, with 10 players, each pass took about 0.004 ms. The average tick time with 150 cows nearby showed no measurable difference with and without the plugin.

Not checked yet in a real game client: the look of the bar, the sound and the nausea.

## License

[MIT](LICENSE)
