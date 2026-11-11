---
title: "Plugin-Anpassungen für 26.4 Snapshot 8"
description: "Änderungen an Sounds, Biomen und Weltgenerierungs-Callbacks im 26.4-Snapshot-Zweig."
navTitle: "26.4 Snapshot"
order: 145
updated: 2026-11-11
minecraftVersion: "26.4-snapshot-8"
badge: "Alpha"
---

Der Branch `ver/26.4.x` zielt auf Minecraft `26.4-snapshot-8` und die Plugin-
Metadatenversion `26.4`, Tessera-Build `003-alpha` und Java 25. Den tatsächlichen
Build- und Teststand dokumentiert der Portierungsbericht im Repository.
Das ersetzt keine Prüfung des eigenen Plugin-Stacks.
Diese Änderungen betreffen geerbte Paper-/Bukkit-Schnittstellen; Tesseras
[Ownership-Regeln](ownership.md) gelten weiterhin.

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
