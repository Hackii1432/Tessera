# Tessera auf Minecraft 26.4 Release Candidate 2

Tessera `009-alpha` setzt auf dem geprüften RC-1-Stand von `ver/26.4.x` auf.
[Portierungsbericht für Release Candidate 1](PORTIERUNG-26.4-rc-1.md)

| Bestandteil | Version |
| --- | --- |
| Minecraft | `26.4-rc-2` |
| Datenversion | `5135/main` |
| Netzwerkprotokoll | `1073742177` |
| Datapacks / Ressourcenpakete | `129.0` / `104.0` |
| Plugin-Metadaten / Java | `26.4` / `25` |

Der offizielle Vanilla-Server vom 7. Dezember 2026 hat 64.186.392 Bytes,
SHA-1 `da315bf704ae877f94da7f535e7ce13fdc88fe05` und
SHA-256 `66938343a3d5ec3db3a4baf0c7926e2c1ab028a00e261275cb929adf62618080`.
[Mojangs Versionsmanifest](https://piston-meta.mojang.com/v1/packages/e0008fc873d2f1e18376c0a0f9afe84c04507275/26.4-rc-2.json)

Von den Vanilla-Serverklassen änderten sich `DetectedVersion` und
`SharedConstants`. In den 1.511 aktualisierten Strukturdateien wechselt die
Datenversion von `5134` auf `5135`. Mojangs Release-Notizen beschreiben eine
clientseitige Korrektur am Abbautempo.
[Release-Notes von Mojang](https://www.minecraft.net/en-us/article/minecraft-26-4-release-candidate-2)

Der Build bezieht `io.papermc:mache:26.4-rc-2+build.1` aus PaperMCs
Maven-Repository. Das ZIP hat SHA-256
`5260741b6fe109066e87af78ec3e524fc6d236c360a7054db7da62ba6013de81`.
Die Mojang-Bibliotheksliste einschließlich Prüfsummen und Maches
Abhängigkeitslisten entsprechen RC 1. Das neue Mache-Archiv enthält weitere
Korrekturen am dekompilierten Quelltext, unter anderem an Winkelumrechnungen.
[PaperMCs Modulmetadaten](https://repo.papermc.io/repository/maven-public/io/papermc/mache/26.4-rc-2%2Bbuild.1/mache-26.4-rc-2%2Bbuild.1.module)

## Patch-Anwendung

Mache wendete 137 Compiler-Patches an. Der Paper-Patch für `SignBlockEntity`
verwendet die aktualisierte Winkelumrechnung als Kontext für die API zur
Bestimmung der Vorder- und Rückseite eines Schilds.
Der Vergleich des generierten Minecraft-Quellbaums mit RC 1 führt alle
34 geänderten Java-Dateien auf Mojangs Metadaten oder Maches Korrekturen
zurück. Die Prüfung umfasst 952 Paper-Dateipatches und 80 native
Folia-Feature-Patches.
Der separate Sinopia-Arbeitsbaum wendete alle 53 Sinopia-Feature-Patches an.

## Build und Tests

Server, API und Testplugin wurden mit Java 25 gebaut. 11.137 Java-Tests
bestanden. Die 89 übersprungenen Tests entsprechen der Vorgängerbasis.
Die 19 API-Beispiele kompilierten gegen die neue API. Die Validierung der
24 API-Artikel, die 60 Node-Tests und die Prüfung von Changelog `0.0.9`
waren erfolgreich.

## Laufzeitprüfung

Der Versionsspieltest bestand alle 35 Prüfungen auf dem lokalen Server.
Navigation, Paper-Regressionsprüfungen, Chunk-Vorgenerierung und
Weltsnapshots wurden mit derselben JAR erfolgreich geprüft. Windows
verweigerte beim ersten parallelen Snapshot-Test den Zugriff beim Verschieben
eines Verzeichnisses. Die separate Wiederholung mit derselben JAR bestand.
Der entpackte Server enthält das geprüfte Paper-Datapack im Format `129.0`.
[Prüfnachweis](test-evidence/26.4-rc-2/manifest.json)

Eine Kopie der geprüften RC-1-Welt startete mit der neuen JAR, führte einen
Konsolenbefehl und einen Tick-Sprint aus und speicherte mit Datenversion
`5135`. Die Prüfsummen der Ausgangswelt entsprachen dem Stand vor dem Test.
Die Startprüfungen deckten außerdem fehlende und beschädigte
`worldgen_settings` ab.

## Server-JAR

`build/libs/tessera-server-26.4-rc-2.build.009-alpha.jar` hat 56.853.725 Bytes.
Die SHA-256-Prüfsumme lautet
`78e0b868a7c9c69a520019128dc3bb0f6ac3d349109bd80a0d45f9e032c1c6b7`.
Paperclip verwendet den geprüften RC-2-Download und die frisch gebaute
Tessera-API. Die 105 externen Bibliothekseinträge passen einschließlich ihrer
Prüfsummen zum Build für RC 1.
