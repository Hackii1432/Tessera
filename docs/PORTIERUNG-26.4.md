# Tessera auf Minecraft 26.4

Für die direkte Migration von Minecraft 26.3 auf 26.4 ist Build `011-beta`
erforderlich. [Korrektur für vorhandene Chunks](FIX-26.4-011-TERRAIN-MIGRATION.md)

Tessera `010-alpha` aktualisiert die Minecraft-Basis auf die finale Version
`26.4`. Der Ausgangspunkt ist der geprüfte Release Candidate 2 auf
`ver/26.4.x`. [Vorheriger Portierungsbericht](PORTIERUNG-26.4-rc-2.md)

| Bestandteil | Version |
| --- | --- |
| Minecraft | `26.4` |
| Datenversion | `5136/main` |
| Netzwerkprotokoll | `778` |
| Datapacks / Ressourcenpakete | `129.0` / `104.0` |
| Plugin-Metadaten / Java | `26.4` / `25` |

Der offizielle Vanilla-Server vom 8. Dezember 2026 hat 64.185.881 Bytes,
SHA-1 `61082a6d523bb729ae1e775a0c3c74bdee576c27` und SHA-256
`1b7108022d738aa558ae4834cc361f9fc0082f63b9d4962f21b191866e62465d`.
Die Minecraft-Metadaten kennzeichnen den Server als stabile Ausgabe.
[Mojangs Versionsmanifest](https://piston-meta.mojang.com/v1/packages/f28593f100192e4ff35c66734d29aad86fc7afd8/26.4.json)
· [Mojangs Release-Notes](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4)

Der Vergleich mit Release Candidate 2 zeigt Änderungen an den Vanilla-Klassen
`DetectedVersion` und `SharedConstants` und an den Metadaten und der
Signatur des Serverarchivs. In allen 1.511 Strukturdateien wechselt
ausschließlich die Datenversion von `5135` auf `5136`.

Der Build bezieht `io.papermc:mache:26.4+build.1` aus PaperMCs
Maven-Repository. Das ZIP hat SHA-256
`b3745298afe01577924bdb3232e442a46127599fbd71fadad11b24e455959f15`.
Die Compiler-Patches, Abhängigkeiten und Mojangs Bibliotheksliste entsprechen
Release Candidate 2. In `mache.json` wechseln die Minecraft- und Mache-Version.
[PaperMCs Modulmetadaten](https://repo.papermc.io/repository/maven-public/io/papermc/mache/26.4%2Bbuild.1/mache-26.4%2Bbuild.1.module)

## Patch-Anwendung

Auf der finalen Basis ließen sich 137 Mache-Compiler-Patches, 952
Paper-Quellpatches und 80 native Folia-Feature-Patches anwenden. Der separate
Sinopia-Arbeitsbaum wendete 53 native Feature-Patches an. Der generierte
Tessera-Minecraft-Quellbaum unterscheidet sich gegenüber RC 2 genau in
`DetectedVersion.java` und `SharedConstants.java`.

## Build und Tests

Der vollständige Gradle-Build mit Java 25 war erfolgreich. 11.137 Java-Tests
bestanden. Die 89 übersprungenen Tests entsprechen der Vorgängerbasis.
Die 19 API-Beispiele kompilierten gegen die neue API. Die Validierung der
24 API-Artikel, die 60 Node-Tests und die Einzelprüfung des Changelogs
`0.0.10` waren erfolgreich. Die Prüfung aller Changelogs meldet im
historischen Eintrag `0.0.2` die fehlende Überschrift „Änderungen am Unterbau“.

## Laufzeitprüfung

Die gebaute JAR bestand alle sieben lokalen Laufzeitsuiten. Die Prüfung
umfasste 35 Versionsregressionen, Spielerbeitritt und Disconnects über
Release-Protokoll `778`, Whitelist und RCON, Navigation, Weltsnapshots
und Chunk-Vorgenerierung mit Neustart. Zwei Snapshot-Läufe scheiterten auf
Windows mit einer `AccessDeniedException` beim Verschieben des
Ausgabeverzeichnisses. Die zweite isolierte Wiederholung mit derselben JAR
bestand alle Snapshot-Prüfungen.

Die Kopie einer RC-2-Testwelt startete, führte einen Konsolenbefehl und
einen Tick-Sprint aus und speicherte mit Datenversion `5136`. Die
Prüfsummen der Ausgangswelt blieben gleich. Getrennte Starttests prüften
die Wiederherstellung fehlender `worldgen_settings` und die Ablehnung
beschädigter Einstellungen. Alle 1.511 Strukturdateien im entpackten
Server entsprechen dem offiziellen Release.
[Prüfnachweis](test-evidence/26.4/manifest.json)

## Server-JAR

`build/libs/tessera-server-26.4.build.010-alpha.jar` hat 56.853.210 Bytes.
Die SHA-256-Prüfsumme lautet
`bff0ea2ca2e84bd1fb3fb3c6d8df720041bd3741b5d2761806059815ce3ca1fe`.
Paperclip verwendet den geprüften 26.4-Download und die frisch gebaute API.
Die 105 externen Bibliothekseinträge entsprechen einschließlich ihrer
Prüfsummen dem Build für RC 2.
