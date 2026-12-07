# Tessera auf Minecraft 26.4 Release Candidate 1

Tessera `008-alpha` setzt auf dem geprüften Pre-Release-3-Stand von
`ver/26.4.x` auf. [Portierungsbericht für Pre-Release 3](PORTIERUNG-26.4-pre-3.md)

| Bestandteil | Version |
| --- | --- |
| Minecraft | `26.4-rc-1` |
| Datenversion | `5134/main` |
| Netzwerkprotokoll | `1073742176` |
| Datapacks / Ressourcenpakete | `129.0` / `104.0` |
| Plugin-Metadaten / Java | `26.4` / `25` |

Der offizielle Vanilla-Server vom 3. Dezember 2026 hat 64.186.483 Bytes,
SHA-1 `5beed0a6d37bae91cc6553a71298a7c3db0af5e8` und
SHA-256 `3cff384938333e76ad06c2d33ba15f9a9addf6e284b9ab40d9879037f4e10a1b`.
[Mojangs Versionsmanifest](https://piston-meta.mojang.com/v1/packages/12da65c7bd9c13d0ab40073c7541139e828d7650/26.4-rc-1.json)

Der Build bezieht `io.papermc:mache:26.4-rc-1+build.1` aus PaperMCs
Maven-Repository. Das ZIP hat SHA-256
`1ae8bef8c10c2d2cf6220a5b6ecc82f121e455154d504a3fb4e7f5dc439aff50`.
Die Mojang-Bibliotheksliste samt Prüfsummen und Maches Abhängigkeitslisten
entsprechen Pre-Release 3.
[PaperMCs Modulmetadaten](https://repo.papermc.io/repository/maven-public/io/papermc/mache/26.4-rc-1%2Bbuild.1/mache-26.4-rc-1%2Bbuild.1.module)

Mojang begrenzt `power` und `uncertainty` für `minecraft:shoot_projectile`
im Datapack-Codec. Strohbetten spielen beim Zerfallen nach Benutzung oder
Verlassen das dafür vorgesehene Geräusch. Das integrierte Paper-Datapack
verwendet Format `129.0`.
[Release-Notes von Mojang](https://www.minecraft.net/en-us/article/minecraft-26-4-release-candidate-1)

## Patch-Anwendung

Paperweight wendete 106 Mache-Patches und 952 Paper-Dateipatches an. Der
generierte Minecraft-Quellbaum umfasst alle 80 nativen Folia-Feature-Patches.
Der Vergleich mit der Pre-Release-3-Basis ergab Änderungen in sieben nativen
Java-Dateien. Der Dispenser-Code enthält sowohl die neuen Codec-Grenzen als
auch die Bukkit-Callbacks mit Regionsprüfungen. Chunk-I/O läuft über Moonrise.
Der separate Sinopia-Arbeitsbaum wendete alle 53 Sinopia-Feature-Patches an.

## Build und Tests

Server, API und Testplugin wurden mit Java 25 gebaut. 11.137 Java-Tests
bestanden. Die 89 übersprungenen Tests entsprechen genau der Vorgängerbasis.
Die 19 API-Beispiele kompilierten gegen die neue API. Die Validierung der
24 API-Artikel, die 60 Node-Tests und die Prüfung von Changelog `0.0.8`
waren erfolgreich. Die Gesamtprüfung der Changelogs meldet beim historischen
[Eintrag `0.0.2`](builds/26.4/0.0.2.md) den bereits zuvor fehlenden Abschnitt
„Änderungen am Unterbau“.

## Laufzeitprüfung

Der Versionsspieltest bestand alle 35 Prüfungen auf dem lokalen Server.
Ein Datapack im Format `129.0` löste einen regulären Projektilabschuss mit
`BlockDispenseEvent` aus. Die Prüfungen aus Pre-Release 3, darunter die
Dispenser-Hacke, Containerfahrzeuge und Eisbälle, liefen ebenfalls erfolgreich.

Die vier Laufzeit-Testgruppen liefen mit derselben JAR. Der erste Lauf der
Chunk-Vorgenerierung scheiterte beim Veröffentlichen des Snapshot-Verzeichnisses.
Die separate Wiederholung bestand die Vorgenerierung samt Snapshot und
Fortsetzung nach dem Neustart. [Prüfnachweis](test-evidence/26.4-rc-1/manifest.json)

Eine Kopie der geprüften Pre-Release-3-Welt startete mit der neuen JAR,
führte einen Konsolenbefehl und einen Tick-Sprint aus und speicherte mit
Datenversion `5134`. Die Prüfsummen der Ausgangswelt entsprachen dem Stand
vor dem Test. Die Startprüfungen deckten außerdem fehlende und beschädigte
`worldgen_settings` ab.

## Server-JAR

`build/libs/tessera-server-26.4-rc-1.build.008-alpha.jar` hat 56.854.448 Bytes.
Die SHA-256-Prüfsumme lautet
`648222b276a688969b649317294c3d018a29ec6f8c7701170b66ddc026a3c512`.
Paperclip verwendet den geprüften RC-1-Download und die frisch gebaute
Tessera-API. Die 105 externen Bibliothekseinträge passen einschließlich ihrer
Prüfsummen zum Build für Pre-Release 3.
