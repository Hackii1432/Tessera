# Tessera auf Minecraft 26.4 Pre-Release 2

Tessera `006-alpha` basiert auf dem geprüften Stand von Pre-Release 1 auf
`ver/26.4.x`. Die bisherige Integration ist im
[Portierungsbericht für Pre-Release 1](PORTIERUNG-26.4-pre-1.md) dokumentiert.

| Bestandteil | Version |
| --- | --- |
| Minecraft | `26.4-pre-2` |
| Datenversion | `5132/main` |
| Protokoll | `1073742174` |
| Datapacks / Ressourcenpakete | `128.2` / `104.0` |
| Plugin-Metadaten / Java | `26.4` / `25` |

Das [offizielle Versionsmanifest](https://piston-meta.mojang.com/v1/packages/c065b489e743461297dacc2c323dad80036a9d69/26.4-pre-2.json)
weist für den Vanilla-Server vom 27. November 2026 64.149.075 Bytes und
SHA-1 `63feac922579f0c3e0081bf1c41613de8feb5db9` aus. Die geprüfte Datei hat
SHA-256 `a399b130c868567012e853e8c6b0d46818a2b517794e86e7107dde702c1563cb`.
Die [Release-Notes von Mojang](https://www.minecraft.net/de-de/article/minecraft-26-4-pre-release-2)
gehören zu dieser Version.

Beim Abruf lieferte PaperMCs Maven-Repository HTTP 404 für
`io.papermc:mache:26.4-pre-2+build.1`. Der Build verwendet die veröffentlichte
Toolchain `io.papermc:mache:26.4-pre-1+build.1`. Die Bibliotheksliste in Mojangs
beiden Server-JARs einschließlich aller Prüfsummen ist bytegleich. Der geprüfte
Vanilla-Server für Build und Laufzeit ist `26.4-pre-2`.

Das lokale [Mache-Archiv](../sinopia/build-data/mache/pre-release-2/provenance.json)
passt die Zeilennummern in zwei Patch-Headern an. Patch-Inhalte und
Abhängigkeiten stammen aus dem unveränderten offiziellen Artefakt. Paperweight
konnte damit alle 106 Compiler-Patches auf die neuen Quellen anwenden.

Der Tag `#minecraft:wall_side_shape_override` beeinflusst die Form der Arme
einer Mauer. Standardmäßig enthält er Honigblöcke. Die
[API-Referenz](api/snapshot-26-4.md#änderungen-in-pre-release-2) beschreibt
die Verwendung in Plugins. Der [Changelog](builds/26.4/0.0.6.md) dokumentiert
die Änderungen am Server.

Die Portierung erhält Bukkit-Ereignisse und Entfernungsgründe bei den
geänderten Projektilen. Die Höhengrenze greift ab `getMaxY() + 31`. Folia
führt die Änderungen durch `/effect` weiterhin auf den Regionen der Ziele
aus und berücksichtigt bei der Rückmeldung auch nicht lebende Ziele.
Beim Lesen der globalen Weltdaten migriert der DataFixer die gespeicherte
Datenversion vor dem Dekodieren.

## Build und Prüfung

`buildTessera` lief mit JDK 25 vollständig durch. Von den Java-Tests waren
11.136 erfolgreich. Dieselben 89 Tests wie im Vorgänger wurden übersprungen.
Die 60 Node-Tests, 25 Prüfungen der Sinopia-Build-Werkzeuge, die Prüfung aller
24 API-Artikel und die Kompilierung aller 19 API-Beispiele waren erfolgreich.
`applySinopiaPatches` hat die Quellen im neu erzeugten Sinopia-Arbeitsbaum
einschließlich aller 53 Feature-Patches separat angewendet.

Die 29 Prüfungen der Snapshot-Suite liefen mit einem lokalen Testclient auf
der Server-JAR. Sie umfassen die neuen Mauerformen, den Entfernungsgrund des
Feuerballs an der Höhengrenze und das Scheren gezündeter Schwefelwürfel. Alle
14 Laufzeitsuiten mit derselben JAR bestanden, darunter Login, Whitelist,
Verbindungsabbau, Portalrouting, Chunk-Vorgenerierung, Laufzeit-Snapshots und
Wiederherstellung von Spielerdaten.
[Testnachweis](test-evidence/26.4-pre-2/manifest.json)

Eine kopierte Pre-Release-1-Welt wurde geladen, auf Datenversion `5132`
migriert und nach Ausführung von Konsolenbefehlen regulär gespeichert.
Der separate Starttest erzeugte fehlende Weltgenerierungsdaten erneut und
brach bei einer beschädigten Einstellungsdatei ab. Die beschädigte Datei
blieb dabei unverändert.

Der Changelog `0.0.6` erfüllt die Format- und Linkprüfung. Die Gesamtprüfung
meldet den bereits fehlenden Pflichtabschnitt „Änderungen am Unterbau“ in
[Changelog `0.0.2`](builds/26.4/0.0.2.md).

## Server-JAR

`build/libs/tessera-server-26.4-pre-2.build.006-alpha.jar` hat 56.852.692 Bytes.
SHA-256 `ec69d9c1ca87dc2c0f066b25e18413fc3f60938519a7f5419ed9a29438567ab8`.
