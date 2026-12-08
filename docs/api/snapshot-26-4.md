---
title: "Plugin-Anpassungen für Minecraft 26.4"
description: "Block-Tags, Item-Tooltips, Dispenser, Partikel und Weltgenerierung für Minecraft 26.4."
navTitle: "Minecraft 26.4"
order: 145
updated: 2026-12-08
minecraftVersion: "26.4"
badge: "Beta"
---

Der Branch `ver/26.4.x` verwendet das finale Minecraft `26.4`, die Plugin-
Metadatenversion `26.4`, Tessera-Build `011-beta` und Java 25. Den Build- und
Teststand dokumentiert der Portierungsbericht im Repository.
Diese Änderungen betreffen geerbte Paper-/Bukkit-Schnittstellen. Tesseras
[Ownership-Regeln](ownership.md) gelten weiterhin.

## Änderungen im finalen Release

Minecraft `26.4` verwendet das Release-Protokoll `778`, Datenversion `5136`,
Datapack-Format `129.0` und Ressourcenpaket-Format `104.0`.

## Änderungen in Release Candidate 2

Release Candidate 2 verwendete das Protokoll `1073742177`, Datenversion
`5135`, Datapack-Format `129.0` und Ressourcenpaket-Format `104.0`.

## Änderungen in Release Candidate 1

Release Candidate 1 verwendete das Protokoll `1073742176`. In
`minecraft:shoot_projectile` akzeptiert der
Datapack-Codec für `power` und `uncertainty` Werte von `0` bis `128`
einschließlich. Der normale Projektilabschuss liefert weiterhin das
abbrechbare `BlockDispenseEvent` im zuständigen Thread.

## Änderungen in Pre-Release 3

Pre-Release 3 verwendete das Protokoll `1073742175`. Dispenser verwenden bei `transform_block`
die angeklickte Blockseite. Eine Hacke im Dispenser kann Erde deshalb nur von
einer zulässigen Seite bearbeiten. `BlockDispenseEvent` bleibt abbrechbar.
Bei einer Blockumwandlung im Dispenser ist auch `BlockSpreadEvent` abbrechbar.
Blockumwandlungen durch Spieler lösen `EntityChangeBlockEvent` aus.
Truhenboote, Truhenflöße, Truhenloren und Trichterloren lassen beim Zerstören
ihren Inhalt fallen, wenn `entity_drops` aktiviert ist.
Bei einer durch die Entity abgeschlossenen Interaktion endet die Verarbeitung
vor den Nachwirkungen des gehaltenen Gegenstands. Das gilt für das Aufsitzen
auf ein Sitzkissen mit einer Enderperle und für die Namensvergabe über die
Mob-Interaktion bei einem Namensschild mit eigener `USE_COOLDOWN`-Komponente.

## Änderungen in Pre-Release 2

Das Datapack-Format ist `128.2`, das Ressourcenpaket-Format `104.0` und das
Netzwerkprotokoll `1073742174`. Der Block-Tag `#minecraft:wall_side_shape_override`
bestimmt, bei welchen Blöcken oberhalb einer Mauer die Grundform für die Höhe
der Mauerarme zählt. In Vanilla enthält er den Honigblock. Plugins erreichen
ihn über `Tag.WALL_SIDE_SHAPE_OVERRIDE` oder `BlockTypeTagKeys.WALL_SIDE_SHAPE_OVERRIDE`.
Die Abfrage liest nach der Registry-Initialisierung die geladenen Datapack-Daten.

<!-- compile: WallSideShapeTagExample -->
```java
import io.papermc.paper.registry.keys.BlockTypeKeys;
import io.papermc.paper.registry.keys.tags.BlockTypeTagKeys;
import org.bukkit.Registry;

public final class WallSideShapeTagExample {
    public static boolean includesHoneyBlock() {
        return Registry.BLOCK.getTag(BlockTypeTagKeys.WALL_SIDE_SHAPE_OVERRIDE)
                .contains(BlockTypeKeys.HONEY_BLOCK);
    }
}
```

## Änderungen in Pre-Release 1

`DataComponentTypes.TOOLTIP_DISPLAY` bietet mit `TooltipDisplay#splitLines()`
und `TooltipDisplay.Builder#splitLines(boolean)` Zugriff auf das neue Feld
`split_lines`. Der Standardwert `true` aktiviert die clientseitigen Zeilenumbrüche.
`false` deaktiviert sie. Beide Einstellungen lassen sich mit `hideTooltip` und
ausgeblendeten Komponenten kombinieren. Änderungen an Item-Flags oder an der
Tooltip-Sichtbarkeit über `ItemMeta` erhalten die Einstellung.

Der Builder arbeitet mit lokalen Daten. Ein isoliertes Item kann direkt
bearbeitet werden. Änderungen am Inventar eines Spielers gehören auf seinen
EntityScheduler oder den bereits zuständigen Thread.

<!-- compile: TooltipLineSplittingExample -->
```java
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.TooltipDisplay;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class TooltipLineSplittingExample {
    public static ItemStack createItem() {
        ItemStack item = ItemStack.of(Material.PAPER);
        item.setData(DataComponentTypes.TOOLTIP_DISPLAY,
                TooltipDisplay.tooltipDisplay().splitLines(false).build());
        return item;
    }
}
```

Pre-Release 1 führte das Datapack-Format `128.1` ein. Die
`upscale`-Dichtefunktion wertet ihre Achsen in der Reihenfolge X, Z, Y aus.
Serverkonsole und die Plugin-Schnittstellen für Dispenser verwenden die
nativen Änderungen dieses Pre-Releases. Die Anwendung von Konsolenbefehlen
beginnt nach der Initialisierung des Servers.

## Ergänzungen aus Snapshot 9 und 10

`Particle.CURRENT_DOWN` und `Particle.BUBBLE_COLUMN_UP` verwenden nun `Float`
als Datentyp. Für `CURRENT_DOWN` ist der Wert ein endlicher Radius ab `0.0F`;
für `BUBBLE_COLUMN_UP` eine endliche Zerplatzwahrscheinlichkeit von `0.0F` bis
`1.0F`. Ungültige Werte lösen `IllegalArgumentException` aus. Bestehende Aufrufe
ohne Daten beziehungsweise mit `null` bleiben gültig: der Standardradius ist
`0.5F`, die Standardwahrscheinlichkeit `0.0F`. Beide Werte ändern nur die
Darstellung des Partikels und keine Strömung oder Entity-Physik.

Das Beispiel wird auf dem aktuellen Spieler-Besitzer aufgerufen. Es registriert
keine Tasks und hält keine Entity-Referenzen über den Aufruf hinaus. Bei späterer
Ausführung den [EntityScheduler](scheduler.md#entityscheduler) und dessen
Retirement-Vertrag verwenden.

<!-- compile: SnapshotParticleExample -->
```java
import org.bukkit.Particle;
import org.bukkit.entity.Player;

public final class SnapshotParticleExample {
    public static void show(Player player) {
        player.spawnParticle(Particle.CURRENT_DOWN, player.getLocation(), 5,
                0.0, 0.0, 0.0, 0.0, 0.75F);
        player.spawnParticle(Particle.BUBBLE_COLUMN_UP, player.getLocation(), 5,
                0.0, 0.0, 0.0, 0.0, 0.25F);
    }
}
```

Dispenser verwenden ab Snapshot 9 das Datapack-Register
`minecraft:dispense_behavior` und die gleichnamige Item-Komponente. Eine Liste
von Verhaltensschritten wird der Reihe nach ausgewertet. Ein Fehlschlag kann
zum nächsten Schritt führen; ein Erfolg oder ein stoppender Fehlschlag beendet
die Liste. Boots- und Loren-Items verwenden zusätzlich `minecraft:entity_data`
für ihren Entity-Typ. Plugins dürfen das Verhalten daher nicht allein aus dem
Materialnamen ableiten. Das Dispenser-Register gehört auch zum
Datapack-Format `129.0`.

`BlockPreDispenseEvent`, `BlockDispenseEvent`, `BlockDispenseArmorEvent` und
`InventoryMoveItemEvent` bleiben die geerbten Plugin-Ereignisse. Ihre Callbacks
laufen auf dem zuständigen Besitzer; ein Callback verleiht keine Zuständigkeit
für andere Regionen. Abbrechen verhindert den jeweiligen Vorgang. Entfernt ein
Plugin den Dispenser im Callback, wird die Fortsetzung auf dessen altem
Blockentity beendet. Bereits abgeschlossene Änderungen werden nicht pauschal
zurückgerollt. Das neue native Register stellt hier keine neue typisierte
Paper-Registry- oder DataComponent-Builder-API dar.

Der Login verwendet den nativen X25519-Schlüsselaustausch mit getrennten
Richtungsschlüsseln. Proxies und Protokoll-Plugins müssen das Release-Protokoll
`778` unterstützen. Für `api-version` in Plugin-Metadaten gilt
weiterhin `26.4`. Die Servereigenschaft
`key-rotation-period-seconds` hat den Vanilla-Standard `60`; `0` erzeugt für
jeden Verbindungsaufbau ein neues Schlüsselpaar. Snapshot 10 übernimmt die
Server-Spiellogik aus Snapshot 9 und korrigiert zusätzlich einen clientseitigen
Absturz im Mehrspielermenü.

Die alten Welteffekt-IDs für `Effect.DISPENSER_PROJECTILE_LAUNCH`,
`FIREWORK_SHOOT` und `WIND_CHARGE_SHOOT` entfallen in Minecraft. Die Konstanten
bleiben deprecated erhalten; `World#playEffect` und `Player#playEffect` spielen
dafür passende Soundpakete in der Kategorie `BLOCKS`. Neue Plugins verwenden
`Sound.BLOCK_DISPENSER_LAUNCH`, `Sound.ENTITY_FIREWORK_ROCKET_SHOOT` und
`Sound.ENTITY_WIND_CHARGE_THROW` über die Sound-API. Bei Welt- und Spielerzugriffen
gelten weiterhin die jeweiligen Besitzer; Empfängerauswahl und Radius der
bestehenden Effekt-Aufrufe bleiben erhalten.

`DamageTypeTagKeys.CANNOT_HURT_PERCHING_ENDER_DRAGON` bildet den neuen nativen
Damage-Type-Tag ab. Der Schlüssel ist Metadatum; sein Erzeugen oder Lesen
verändert keine Schadensregel und verleiht keine Regionszuständigkeit. Den
Inhalt des Tags bestimmen die geladenen Datapacks.

## Optionale Geräusche

Ein fehlender Sound ist nun ein regulärer Wert. Plugins dürfen ihn nicht
ungeprüft an eine Wiedergabe-Methode übergeben.

`Sound.INTENTIONALLY_EMPTY` existiert nicht mehr im Minecraft-Register und
wurde entfernt. Für Schnittstellen mit optionalem Sound wird stattdessen
`null` verwendet; bei einer Wiedergabe-Methode den Aufruf auslassen.

| Schnittstelle | Vertrag auf 26.4 |
| --- | --- |
| `SoundGroup.breakSound()`, `stepSound()`, `placeSound()`, `hitSound()`, `fallSound()` | Liefern `Sound` oder `null`, wenn die Gruppe für diese Aktion keinen Sound hat |
| Alte `SoundGroup.getBreakSound()` usw. | Seit 26.4 deprecated; liefern bei fehlendem Sound den passenden Stone-Sound als Kompatibilitätsersatz |
| `Consumable.sound()` / `Builder.sound(Key)` | Getter darf `null` liefern; `sound(null)` entfernt den Sound |
| `Equippable.equipSound()` und `shearSound()` | Getter dürfen `null` liefern; zugehörige Builder akzeptieren `null` für keinen Sound |
| `EquippableComponent.getEquipSound()` / `setEquipSound(Sound)` | Getter darf `null` liefern; Setter akzeptiert `null` |
| `SulfurCubeArchetypeRegistryEntry.SoundSettings` | `hitSound()` und `pushSound()` sind optional; `of(...)` akzeptiert für diese Argumente `null` |

Die alte Klasse `com.destroystokyo.paper.block.BlockSoundGroup` und
`Block#getSoundGroup()` wurden upstream entfernt. Für einen platzierten Block
`Block#getBlockSoundGroup()` auf dessen Regionsbesitzer verwenden. Für bereits
isolierte Blockdaten steht `BlockData#getSoundGroup()` bereit. Ein gegen die
entfernte Klasse kompiliertes Plugin muss angepasst und neu gebaut werden.

Das vollständige Beispiel arbeitet mit vom Aufrufer bereitgestellten,
isolierten Blockdaten. Es liest keine Welt und spielt keinen Sound ab. Das
Erzeugen der Consumable-Komponente verändert kein lebendes Inventar; dessen
spätere Änderung gehört wieder auf den jeweiligen Besitzer. Es werden keine
Tasks oder Listener angelegt, daher ist keine Disable-Bereinigung erforderlich.

<!-- compile: SnapshotSoundExample -->
```java
import io.papermc.paper.datacomponent.item.Consumable;
import java.util.Optional;
import org.bukkit.Sound;
import org.bukkit.block.data.BlockData;

public final class SnapshotSoundExample {
    public static Optional<Sound> stepSound(BlockData detachedData) {
        return Optional.ofNullable(detachedData.getSoundGroup().stepSound());
    }

    public static Consumable withoutConsumeSound(Consumable original) {
        return original.toBuilder().sound(null).build();
    }
}
```

## Snapshot-Inhalte und Kompatibilität

`Material`, `BlockType`, `ItemType` und die zugehörigen typisierten Registry-
Keys enthalten die neuen Eisblöcke, `ICE_BALL` und `FROSTBITE_SPAWN_EGG`.
Die Blockdaten von `BRITTLE_ICE` implementieren `Ageable`; `ICICLE` verwendet
`Icicle` mit den Speleothem-Eigenschaften und `isAttached()`/`setAttached()`.
`ICE_CRYSTAL` verwendet `IceCrystal` mit Richtung und Wasserfüllung.
Treppen, Stufen und Mauern aus Packeis verwenden die bekannten `Stairs`-,
`Slab`- und `Wall`-Verträge. Änderungen an isolierten Blockdaten verändern
keinen platzierten Block; deren Anwendung gehört auf die besitzende Region.

`EntityType.FROSTBITE` liefert `Frostbite` als `Zombie` und `RangedEntity`.
`EntityType.ICE_BALL` liefert `IceBall` als `ThrowableProjectile`; es kann
auch über `LivingEntity#launchProjectile(IceBall.class)` erzeugt werden.
Lebende Entity-Zugriffe und das Abschießen erfolgen auf dem jeweiligen
Entity-Besitzer. Die neuen Wrapper behalten die geerbten Threadprüfungen.

Außerdem stehen `Biome.ICE_CAVES`, `PotionEffectType.FREEZING`,
`Particle.FREEZING`, die neuen Sound-Einträge und `MenuType.JUKEBOX` bereit.
Das Jukebox-Menü erzeugt eine Ansicht mit 27 Playlist-Plätzen. Das bestehende
Einzelplatten-Inventar des Jukebox-Blocks bleibt eine separate Schnittstelle.
Die Blockdaten `Jukebox` bieten zusätzlich `isPlaylistMode()` und
`setPlaylistMode(boolean)`. Dieses Flag beschreibt die Nutzung des Containers
darüber als Playlist; das Setzen des Flags erzeugt keinen Container.
Das Erzeugen und Öffnen einer Menüansicht gehört auf den Spieler-Besitzer.

Minecraft hat fließendes Wasser und Lava mit ihren jeweiligen Quelltypen
zusammengeführt. `Fluid.FLOWING_WATER` und `Fluid.FLOWING_LAVA` bleiben als
deprecated Aliase für `WATER` und `LAVA` erhalten. Die alten Registry-Keys
`minecraft:flowing_water` und `minecraft:flowing_lava` existieren nicht mehr.
Den Fließzustand anhand der Blockdaten bestimmen, nicht anhand der Fluid-
Konstante. `Particle.ITEM_SNOWBALL` bleibt als deprecated Kompatibilitätspfad
erhalten und erzeugt einen nativen Item-Partikel mit einem Schneeball;
neuer Code verwendet `Particle.ITEM` mit einem entsprechenden `ItemStack`.

## Neue Inhalte aus Snapshot 6 und 7

Die Zuordnungen enthalten zusätzlich 17 Blöcke und 18 Items: Snow Bricks samt
Treppe, Stufe und Mauer; Calcite-Treppe/-Stufe/-Mauer und Calcite Pillar;
Polished Calcite und Polished Calcite Bricks jeweils mit ihren drei Varianten;
Chiseled Soulshale sowie die Musikplatte Flurry.

`Material.CALCITE_PILLAR.createBlockData()` liefert `Orientable`, die neuen
Treppen, Stufen und Mauern liefern `Stairs`, `Slab` beziehungsweise `Wall`.
Für Flurry stehen `Material.MUSIC_DISC_FLURRY`, `ItemType.MUSIC_DISC_FLURRY`,
`JukeboxSong.FLURRY` und die entsprechenden Registry-Keys bereit. Die neuen
Sounds, darunter `Sound.BLOCK_ICE_CRYSTAL_AMBIENT`,
`Sound.ENTITY_PARROT_IMITATE_FROSTBITE` und `Sound.MUSIC_DISC_FLURRY`, sind
reguläre Sound-Einträge. Die Wiedergabe gehört auf den Besitzer des Spielers
beziehungsweise der betroffenen Weltposition.

`Tag.FLUIDS_SWIMMABLE` und `FluidTagKeys.SWIMMABLE` bilden den endgültigen
Vanilla-Tag ab; standardmäßig enthält er Wasser, keine Lava. Der alte
`Tag.ENTITY_TYPES_FREEZE_IMMUNE_ENTITY_TYPES` bleibt als deprecated Alias für
`ENTITY_TYPES_IMMUNE_TO_FREEZING` erhalten. Der bisherige kombinierte Tag
`ENTITY_TYPES_IGNORES_POISON_AND_REGEN` entfällt: für Gift und Regeneration
die getrennten Tags `ENTITY_TYPES_IMMUNE_TO_POISON` und
`ENTITY_TYPES_IMMUNE_TO_REGENERATION` verwenden. Die generierten Tag-Key-
Klassen folgen den tatsächlichen Vanilla-Namen; eine Vereinigung alter und
neuer Namen ist kein Kompatibilitätsvertrag.

## Ergänzungen aus Snapshot 8

`Sound.ENTITY_FROSTBITE_THROW` und `SoundEventKeys.ENTITY_FROSTBITE_THROW`
bilden `minecraft:entity.frostbite.throw` ab. Die Wiedergabe erfolgt wie bei
den übrigen Sounds auf dem Besitzer der betroffenen Weltposition oder Entity.
Die Block-Tags `Tag.TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS` und
`Tag.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS` sowie die gleichnamigen
`BlockTypeTagKeys` bilden die neuen Vanilla-Tags ab. Die Standarddaten nehmen
alle Untoten in `ENTITY_TYPES_IMMUNE_TO_FREEZING` auf; Datapacks können
Tag-Inhalte verändern. Bukkit-Material- und Entity-Zuordnungen aus Snapshot 7
bleiben erhalten.

Die geerbte Brigadier-API behält ihre öffentlichen Typen. Primitive
Brigadier-Argumente und deklarierte native Typen eines `CustomArgumentType`
werden mit den neuen Minecraft-Argumentformaten serialisiert. Eigene Parser,
Vorschläge und Berechtigungsprüfungen laufen weiterhin mit ihrer ursprünglichen
serverseitigen Befehlsquelle. `ArgumentTypes.resourceKey(...)` liefert einen
typisierten Schlüssel; dieser allein bestätigt nicht, dass ein Registry-Eintrag
existiert. Die neue Vanilla-Validierung von Datapack-Funktionen bleibt aktiv.
Registrierung und Ausführung vergeben keine zusätzliche Regionszuständigkeit;
es gelten weiterhin die [Befehlsgrenzen](commands.md) und Lifecycle-Regeln.

## Cold-Sulfur-Cube und Registry-Anpassungen

`SulfurCube.Archetype.COLD` und `SulfurCubeArchetypeKeys.COLD` bezeichnen den
neuen nativen Archetyp. Seine Orts-Effekte können ab Snapshot 8 ausschließlich Quellwasser unter dem
Cube in Frosted Ice verwandeln; fließendes Wasser bleibt unverändert. Der
native Cold-Archetyp ist nicht mehr auftriebsfähig. Beim Bearbeiten eines vorhandenen Registry-Eintrags
über `SulfurCubeArchetypeRegistryEntry.Builder` bleiben diese nativen Effekte
erhalten. Die öffentliche Builder-API bietet dafür keinen eigenen Getter oder
Setter. Ein neu angelegter Eintrag startet ohne Orts-Effekte; durch dieselben
Items oder Sound-Einstellungen erbt er sie nicht von einem anderen Eintrag.
Registry-Anpassungen gehören in die vorgesehenen Registry-Bootstrap-Callbacks,
nicht in einen laufenden Entity-Tick.

Die Blockbildung löst `EntityBlockFormEvent` auf dem aktuellen Besitzer aus.
Abbrechen verhindert die jeweilige Änderung. Entfernt oder teleportiert ein
Plugin den Cube im Callback, endet der Effekt auf dem bisherigen Besitzer vor
der nächsten Blockänderung, dem Folge-GameEvent und weiteren Entity-Mutationen.
Bereits erlaubte frühere Änderungen werden nicht zurückgerollt. Fremde
Regionspositionen werden ausgelassen; der Effekt lädt dafür keine Chunks
synchron nach. Auch ein erfolgreicher Callback oder ein abgeschlossenes
Teleport-Future ersetzt keine neue Ownership-Prüfung. Siehe
[SulfurCube-Ausrüstung](entity-and-tree-compatibility.md#sulfurcube-ausrüstung)
und [EntityScheduler](scheduler.md#entityscheduler).

## Biome und Chunk-Snapshots

Minecraft speichert sichtbare Biome jetzt pro Block statt nur in einem
4×4×4-Raster. Bukkit-Koordinaten bleiben Blockkoordinaten. Plugins dürfen
benachbarte Blöcke nicht mehr pauschal als dasselbe Biom behandeln oder ihre
Koordinaten vor einem Bukkit-Aufruf durch vier teilen. Die internen Noise-
Biome der Weltgenerierung haben weiterhin ein eigenes gröberes Raster.

`ChunkSnapshot#getBiome(x, y, z)` und `getRawBiomeTemperature(x, y, z)` verwenden
dieselbe Blockauflösung, auch in Abschnitten unter Y=0. Die Erzeugung eines
Snapshots erfolgt auf dem Chunk-Besitzer; die isolierte Momentaufnahme ist
keine Berechtigung für spätere Zugriffe auf den lebenden Chunk. Getter-Parameter,
Höhengrenzen und Fehler bei nicht enthaltenen Snapshot-Daten bleiben erhalten.

## Weltgenerierung

Die Callback-Reihenfolge bleibt Noise → Surface/Bedrock → Caves. Die jeweiligen
`shouldGenerateNoise`, `shouldGenerateSurface` und `shouldGenerateCaves`
entscheiden über die entsprechende Vanilla-Phase; der zugehörige Plugin-
Callback wird auch bei `false` ausgeführt. Vanilla-Surface verarbeitet den
Chunk nach `generateNoise`, Vanilla-Carving den Chunk nach `generateSurface`.
Dadurch bleibt eine Plugin-Landschaft mit abgeschalteter Vanilla-Noise und
eingeschalteter Vanilla-Oberfläche möglich.

Die Callbacks laufen innerhalb des zugewiesenen Generierungsjobs. Sie dürfen
keinen Chunk synchron nachladen und keine fremde Region berühren. `ChunkData`
ist nur während des jeweiligen Callbacks gültig; nicht speichern und später
verändern. Parallelfähige Generatoren müssen ihren eigenen Zustand passend
isolieren. Die [Regionszuständigkeit](ownership.md) wird durch die neue interne
Vanilla-Pipeline nicht erweitert.
