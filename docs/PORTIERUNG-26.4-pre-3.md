# Tessera auf Minecraft 26.4 Pre-Release 3

Tessera `007-alpha` setzt auf dem geprüften Pre-Release-2-Stand von
`ver/26.4.x` auf. [Portierungsbericht für Pre-Release 2](PORTIERUNG-26.4-pre-2.md)

| Bestandteil | Version |
| --- | --- |
| Minecraft | `26.4-pre-3` |
| Datenversion | `5133/main` |
| Protokoll | `1073742175` |
| Datapacks / Ressourcenpakete | `128.2` / `104.0` |
| Plugin-Metadaten / Java | `26.4` / `25` |

Der offizielle Vanilla-Server vom 1. Dezember 2026 hat 64.186.300 Bytes,
SHA-1 `c19f7697bf750d90313bac9abf9cfd3a7f2bf4b1` und
SHA-256 `69c3fb4039183db5adfd9a31c9ae72d402508b21cb7515f9051311e729446d61`.
[Mojangs Versionsmanifest](https://piston-meta.mojang.com/v1/packages/03365050c3ad46eb1076671757526724243236ad/26.4-pre-3.json)

Der Build bezieht `io.papermc:mache:26.4-pre-3+build.1` aus PaperMCs
Maven-Repository. SHA-256 des ZIP-Archivs ist
`ddfb2c436ae518bce639b0c0f8ae374b82936d35c94afcefa38390dcfb1653a1`.
Die Maven-Metadaten enthalten die neuen Koordinaten von lz4-java, JNA,
JNA Platform und jTracy. Gradle bezieht die drei `-mojang`-Versionen direkt
aus `libraries.minecraft.net`. Das lokale Mache-Archiv aus Pre-Release 2
bleibt als historischer Nachweis erhalten.
[PaperMCs Modulmetadaten](https://repo.papermc.io/repository/maven-public/io/papermc/mache/26.4-pre-3%2Bbuild.1/mache-26.4-pre-3%2Bbuild.1.module)

Mojangs Änderungen betreffen unter anderem die Abwurfregeln für
Containerfahrzeuge, den Einfallswinkel beim Bearbeiten mit einer
Dispenser-Hacke, ortsabhängige Schwefelwürfel-Effekte und Eisball-Treffer.
[Release-Notes von Mojang](https://www.minecraft.net/en-us/article/minecraft-26-4-pre-release-3)

Fehlende Jigsaw-Zielpools werden jetzt von Mojangs Code protokolliert. Die
neue Vanilla-Prüfung übernimmt die Aufgabe des bisherigen Paper-Quellpatches.
`Player#interactOn` gibt Ergebnisse direkt zurück, wenn die Entity die Aktion
abgeschlossen hat. Dadurch endet die Verarbeitung vor den Nachwirkungen des
gehaltenen Gegenstands, etwa beim Aufsitzen mit einer Enderperle oder bei einem
Namensschild mit eigener Abklingzeit.

Der Spieltest zeigte einen Fehler im übernommenen Paper-Eventaufruf. Ein
Dispenser übergibt beim Umwandeln von Blöcken keinen Spieler an
`BlockTransformer`. Der Aufruf von `EntityChangeBlockEvent` ist deshalb an
einen vorhandenen Spieler gebunden. `BlockDispenseEvent` und
`BlockSpreadEvent` bleiben beim Dispenser abbrechbar.

## Build und Prüfung

Die lokale Patch-Anwendung umfasst 952 Paper-Dateipatches und 80 native
Folia-Feature-Patches. Der neue Sinopia-Arbeitsbaum wendete alle 106
Mache-Compiler-Patches und 53 Sinopia-Feature-Patches unabhängig an.
Der neu exportierte Folia-Patchsatz erzeugte beim erneuten Anwenden denselben
Minecraft-Quellbaum. Der anschließende Dispenser-Fix änderte in diesem Baum
nur `BlockTransformer.java`.

Server, API und Testplugin wurden mit Java 25 gebaut. 11.137 Java-Tests
bestanden. Die 89 übersprungenen Tests entsprechen genau Pre-Release 2.
Die 19 API-Beispiele kompilierten gegen die API-JAR. Die Prüfungen für 24
API-Artikel, 60 Node-Tests und 25 Build-Hilfsfunktionen waren erfolgreich.

Der Pre-Release-3-Spieltest bestand mit 34 Prüfungen. Die zusätzlichen Fälle
decken die Dispenser-Hacke samt Event-Abbruch, Inventardrops aller vier
Containerfahrzeuge, Eisball-Treffer am Wither, Dornen bei Schildblockaden und
das Aufsitzen mit einer Enderperle ab.

Alle 14 Laufzeit-Testgruppen bestanden mit derselben JAR. Dazu gehören
Spielerbeitritt, Whitelist, Disconnect, `/data`, Spielerwiederherstellung,
Weltsnapshots, Chunk-Vorgenerierung, Endportale, Navigation, Entity-Allianzen,
Regionsdiagnostik und spark. Die Läufe verwendeten lokale Testclients,
Testplugins und isolierte Welten. [Prüfnachweis](test-evidence/26.4-pre-3/manifest.json)

Eine Kopie der Pre-Release-2-Testwelt startete mit der neuen JAR, führte einen
Konsolenbefehl und einen Tick-Sprint aus und speicherte mit Datenversion
`5133`. Die Ausgangswelt mit Datenversion `5132` blieb unverändert. Separate
Starttests verifizierten die Neugenerierung fehlender `worldgen_settings` und
den kontrollierten Startabbruch bei einer beschädigten Einstellungsdatei.

Das Changelog `0.0.7` und seine Links bestehen die Validierung. Die Prüfung
aller Changelogs meldet beim historischen [Eintrag 0.0.2](builds/26.4/0.0.2.md)
den bereits vorher fehlenden Abschnitt „Änderungen am Unterbau“.

## Server-JAR

`build/libs/tessera-server-26.4-pre-3.build.007-alpha.jar` hat 56.853.521
Bytes. Die SHA-256-Prüfsumme lautet
`5c52d50bd242ecf95c09001487dfc41b4d647babec4ea9b516e369694e3b1398`.
Der Pre-Release-3-Spieltest bestätigte die Prüfsummen des von Paperclip
entpackten Servers und aller vier aktualisierten Mojang-Bibliotheken.
