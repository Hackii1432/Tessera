# Terrain beim Upgrade von Minecraft 26.3 auf 26.4 erhalten

Bei der Migration eines fertigen 26.3-Chunks berechnet Minecraft 26.4 die
Blockbiome neu. Danach setzt `ChunkStep` den gespeicherten Chunk-Status auf
den Zielstatus. In Tessera 010 setzte Moonrise ihn anschließend auf
`biomes` zurück. Die folgenden Stufen behandelten das gespeicherte Terrain
als unfertig und erzeugten Grundblöcke und Features erneut. Gespeicherte
Blockentitäten und Tiere wurden weiterhin an ihren alten Positionen geladen.

Tessera `011-beta` übernimmt den von Minecraft berechneten Status. Moonrise
führt die regulären Ladeschritte einschließlich der Beleuchtung und der
Umwandlung in einen spielbaren Chunk aus. Der betroffene Aufruf entspricht
der finalen Paper-Implementierung für 26.4.
[Sinopia-Patch](../sinopia/paper-server/patches/features/0054-Preserve-retrogen-status-after-chunk-generation.patch)
· [Paper-Quellpatch](https://github.com/PaperMC/Paper/blob/8e3e4c95a16a56368d7c466a7225ca67d4e40a97/paper-server/patches/features/0003-Moonrise-optimisation-patches.patch)

## Reproduktion

Eine bearbeitete Welt aus Tessera 26.3 wurde gespeichert und getrennt mit
Tessera `010-beta` und Mojangs 26.4-Server geöffnet. Vier vollständig
gespeicherte Chunks enthalten zusammen 393.216 Blockpositionen. Tessera
`010-beta` änderte 11.598 Blockzustände und verlor die gespeicherten
Blockentitäten für einen Sculk-Katalysator und eine Truhe. Ein oberhalb
des ursprünglichen Terrains platzierter Obsidianblock blieb erhalten.
Mojangs 26.4-Server erhielt alle verglichenen Blockzustände. Für diesen
Vergleich wurden die vorhandenen Generator-Einstellungen in der
Vanilla-Testkopie an den von Mojang erwarteten Pfad kopiert.

Die frühere Freigabeprüfung verwendete eine Testwelt aus Release Candidate 2.
Die neue Prüfung startet direkt mit Datenversion `5023` aus Minecraft 26.3.

## Prüfung von Build 011-beta

Nach dem Upgrade und nach einem weiteren Start der migrierten Welt waren
alle 393.216 Blockzustände gleich. Alle vier Chunks waren vollständig und
mit Datenversion `5136` gespeichert. Neun Laufzeitprüfungen deckten
unter anderem zwei ausgehobene Bereiche, gesetzte Blöcke, den
Sculk-Katalysator, die Truhe mit Inhalt und eine Kuh ab. Die Prüfsummen
der 26.3-Ausgangswelt blieben gleich. Der Gradle-Build war erfolgreich.
11.137 Java-Tests bestanden und 89 wurden übersprungen.
[Prüfnachweis](test-evidence/26.4-011-terrain/manifest.json)

`build/libs/tessera-server-26.4.build.011-beta.jar` hat 56.854.398 Bytes
und SHA-256 `f1054ae15904b7ea3aef8648bbac3fab494e3b80549873d398d32e6953f5b49d`.

## Betroffene Welten

Für die Wiederherstellung ist eine Sicherung vor dem Update auf 26.4
erforderlich, wenn die veränderten Chunks bereits gespeichert wurden.
Sichere die betroffene Welt und die Sicherung aus 26.3 getrennt. Teste den
Hotfix mit einer Kopie der vollständigen Sicherung aus 26.3, einschließlich
Regionen, Entitäten und POI-Daten, bevor du diese Welt wieder freigibst.
