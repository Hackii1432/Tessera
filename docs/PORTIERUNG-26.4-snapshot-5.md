# Portierung auf Minecraft 26.4 Snapshot 5

Stand: 04.11.2026. Arbeitsbranch `ver/26.4.x`, Ausgangscommit
`f41b829bdaa086a987f0eeae5a5ae381d6a51cae`, Ausgangsbuild `26.3-024-beta`.
Die Arbeit erfolgt lokal; es wurde nichts veröffentlicht.

**Die lokale Portierung und die unten beschriebene automatisierte Abnahme sind abgeschlossen.**
Der vollständige Build und alle nativen Testgruppen bestehen auf derselben JAR.

## Gepinnte Quellbasis

Paper `dev/26.4` wurde am 04.11.2026 erneut geprüft und steht weiterhin auf
[`806b0db07c2c625f80cf47a1f6cab4d1735d1b8e`](https://github.com/PaperMC/Paper/commit/806b0db07c2c625f80cf47a1f6cab4d1735d1b8e).
Der Stand hat sich gegenüber der Vorprüfung nicht verändert.

| Bestandteil | Ziel |
| --- | --- |
| Minecraft | `26.4-snapshot-5` / `26.4 Snapshot 5` |
| Plugin-API | `26.4` |
| Mache | `io.papermc:mache:26.4-snapshot-5+build.2` |
| Tessera | `001-alpha` |
| Java / Gradle / Paperweight | `25` / `9.8.0` / `2.0.0-beta.24` |
| Datenversion / Serie | `5125` / `main` |
| Protokoll auf der Verbindung | `1073742167` (`0x40000000 + 343`) |
| Ressourcenpaket / Datenpaket | `100.2` / `125.0` |
| Stable | `false` |

Die Versionswerte stammen aus der erzeugten Minecraft-Ressource `version.json`
und `SharedConstants` und sind zusätzlich auf der laufenden finalen JAR geprüft.
Die verbundenen Clients melden `Tessera 26.4 Snapshot 5` und Protokoll
`1073742167`; die Werte werden nicht aus dem JAR-Dateinamen abgeleitet.

Sinopia wurde gezielt gegen den gemeinsamen Paper-Vorfahren
`8c0b8396d676f6abef3df8ab992ac726f6e01c9c` aktualisiert. Bereits integrierte
Paper-main-Korrekturen bis `e415f5e030435d3108d7b623b41b9e47901e9d12` bleiben
Teil der lokalen Basis. Die ursprüngliche Importreferenz `paperRef` bleibt
Herkunftsdokumentation; sie löst keinen Import aus.

Paper führt auf diesem Snapshot alle 37 Minecraft-Feature-Patches unter
`features_unapplied`. Tesseras aktive Moonrise-, DataConverter- und weitere
Feature-Patches müssen deshalb separat portiert werden. Papers letzter
geprüfter CI-Lauf scheitert vor der Kompilierung an `Invalid remote: old`.
Die historische `oldPaperCommit`-Updatehilfe bleibt in Sinopia deaktiviert.
Eine isolierte Referenzgeneration ohne diese Hilfe hat alle 942 Paper-
Dateipatches erfolgreich angewendet.

## Technische Änderungen und erhaltene Funktionen

- Die Sinopia-Dateipatches sind auf dem Snapshot angewendet (931 Patches).
- Moonrise registriert die neue Stufe `NOISE_BIOMES` mit Schreibradius 0 und
  paralleler Ausführung. Beim Laden bleibt die neue Bereinigung temporärer
  Noise-Biome in `FEATURES` aktiv. Beide Pfade haben eigene Regressionstests.
- Moonrise erhält seine Chunk-, Entity-, POI-, Licht- und Palettenpfade.
  Blockbiome haben nun 4096 Einträge je Abschnitt; Noise-Biome weiterhin 64.
  Ungecachte Plugin-Biomanbieter bleiben ohne gemeinsam veränderlichen Sampler.
- `RetroGen` ersetzt `BelowZeroRetrogen`; die aktuellen Chunk- und Lichtpfade
  verwenden den neuen NBT-Schlüssel `status`. Historische DataConverter-Schemas
  behalten ihre ursprünglichen Schlüssel. Migrationen oberhalb der nativen
  DataConverter-Version werden weiterhin an Vanilla-DFU übergeben.
- Der Snapshot vereinheitlicht fließende und ruhende Fluidtypen. Moonrises
  Fluidzustands-Cache verwendet die neuen `SOURCE`-/`LEVEL`-Eigenschaften.
- Verschlüsselung wird im Login erst nach der neuen Optionsbestätigung
  aktiviert; die Velocity-Natives bleiben eingebunden.
- Der frühere Sinopia-Patch 0042 ist als separater alter Patch entfallen, da
  Paper dieselben Callback-Einstiege bereits mitbringt. Seine erforderliche
  Phasenreihenfolge wird durch einen neuen Snapshot-Patch erhalten:
  Vanilla-Noise → Plugin-Noise → Vanilla-Oberfläche → Plugin-Oberfläche/
  Bedrock → Vanilla-Carving → Plugin-Caves. Jede Vanilla-Phase behält ihren
  eigenen Schalter. Weltgenerierung ohne Bukkit-Generator verwendet weiterhin
  Vanillas gemeinsame Snapshot-Pipeline.
- Überschneidende Backports für Bett-Explosionsursachen und die Zuordnung von
  Rüstungständer-/Blockentity-Schaden verwenden die entsprechenden aktuellen
  Upstream-Pfade. Die übrigen Korrekturen ihrer Feature-Patches bleiben erhalten.
- Die neuen Eisblöcke, Eisball, Frostbite, Biome, Effekte, Sounds und das
  Jukebox-Menü besitzen echte Bukkit-/CraftBukkit-Zuordnungen. Die Registry-
  Prüfungen vergleichen diese mit den tatsächlichen nativen Registern.
  Neue Materialien ohne historische numerische IDs werden ausdrücklich auf
  den dokumentierten Legacy-Fallback geprüft.
- Der neue Verzauberungspfad von Wurfprojektilen prüft nach Schadenscallbacks
  erneut die Zuständigkeit aller Beteiligten sowie Welt und Entfernungsstatus.
  Ein Callback darf keinen anschließenden Zugriff auf den neuen Besitzer
  auslösen. Der Regressionstest reproduziert vor der Korrektur fünf Fehler;
  mit Korrektur bestehen alle sechs Fälle einschließlich des lokalen Pfads.
- Für Frostbite werden außerdem die geerbten Nahkampf- und Projektilpfade
  nach Callbacks abgesichert: keine nachträglichen Waffen-, Verzauberungs-,
  Gefrier-, Ton- oder Schwunganimationseffekte auf einem verlorenen Besitzer.
  Die gezielten Tests behalten erfolgreiche lokale Treffer und Schüsse bei.

## Dauerhafte Patchkette

Die [vollständige Zuordnung](test-evidence/26.4-snapshot-5/patch-mapping.json)
ordnet jeden bisherigen Feature-Patch und alle 37 zurückgestellten Paper-
Komponenten seiner aktiven Umsetzung zu. Sie enthält außerdem SHA-256-Werte
aller finalen Feature-Patches. Keine Funktion oder Testgruppe wurde für den
Build deaktiviert.

| Schicht | Vorher | Jetzt |
| --- | ---: | ---: |
| Sinopia Minecraft-Features | 48 | 50 |
| Tessera API-Features | 15 | 15 |
| Tessera Server-Features | 65 | 71 |
| Tessera Minecraft-Features | 72 | 77 |

Dazu kommen 931 Sinopia-Quelldateipatches und zwei Tessera-Minecraft-
Dateipatches. Normale Sinopia-API-/Serverquellen bleiben unter `sinopia/`;
Minecraft-Änderungen sind ausschließlich als Patches gesichert. Die
[dokumentierte Sinopia-Patchübernahme](test-evidence/26.4-snapshot-5/sinopia-capture.log)
und der [explizite Tessera-Rebuild](test-evidence/26.4-snapshot-5/tessera-rebuild.log)
sind erfolgreich. Generierte Minecraft-Quellen werden nicht eingecheckt.

## Vollständiger Build und Regressionstests

Der [Root-Build](test-evidence/26.4-snapshot-5/buildTessera.log) aus den
Dauerpatches besteht in **21 min 13 s** mit folgendem Befehl, JDK 25.0.3:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.3'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:GIT_CONFIG_COUNT = '1'
$env:GIT_CONFIG_KEY_0 = 'core.longpaths'
$env:GIT_CONFIG_VALUE_0 = 'true'
.\gradlew.bat buildTessera --console=plain --max-workers=2 --no-parallel
```

Sinopia-Snapshot des Builds: `0b3d6f8b20f3b56730669b3583b98700cb0a4c17`.
Javadoc, Checkstyle, API-/Server-Prüfungen auf verbotene Aufrufe und die
Testplugin-Kompilierung sind erfolgreich. Gradles reguläre Cache-Nutzung
ist im Log ausgewiesen; insbesondere stammen die unveränderten drei
Checkstyle-Selbsttests aus dem Cache.

| Modul | Fälle | Bestanden | Bestehende Skips | Fehler |
| --- | ---: | ---: | ---: | ---: |
| API | 529 | 527 | 2 | 0 |
| Server | 10.560 | 10.473 | 87 | 0 |
| Checkstyle-Selbsttests | 3 | 3 | 0 | 0 |
| Gesamt | **11.092** | **11.003** | **89** | **0** |

Die vollständigen JUnit-Berichte liegen komprimiert für
[API](test-evidence/26.4-snapshot-5/junit-folia-api.xml.gz),
[Server](test-evidence/26.4-snapshot-5/junit-folia-server.xml.gz) und
[Checkstyle](test-evidence/26.4-snapshot-5/junit-paper-checkstyle.xml.gz) vor.
Die geerbten Skips entsprechen den bisherigen Läufen; neue Snapshot-
Prüfungen werden tatsächlich ausgeführt.

Neue Regressionen prüfen Versionsdaten, Register-/Material-/Entity-Zuordnung,
Blockbiome in Chunk-Snapshots, die Terrain-Phasen, Fluid-/Chunkmigration und
Snapshot-Netzwerkschnittstellen. Besonders relevant sind reproduzierte
Fehler mit Vorher-/Nachher-Nachweis:

- Chunkplanung: Ein erster nativer Start fand den fehlenden Schreibradius
  von `NOISE_BIOMES`. Zwei Tests scheitern vor Sinopia 0050 und bestehen
  danach; der zweite prüft die echte Bereinigung der temporären Noise-Biome
  im `FEATURES`-Ladepfad.
- Wurfprojektile: fünf fehlerhafte Callback-Fortsetzungen vor der Korrektur;
  danach bestehen alle sechs Ownership-Fälle einschließlich des lokalen
  Erfolgsfalls.
- Frostbite/Zombie: sechs fehlerhafte Nahkampf-Fortsetzungen vor der
  Korrektur; anschließend bestehen elf Nahkampf-/Fernkampf-Fälle, darunter
  Weltwechsel, Entfernung und Besitzerverlust während Callbacks.
- Sinopia-Capture: Ein Real-Git-Test reproduziert die fälschlich als geändert
  erkannte saubere Windows-CRLF-Arbeitskopie. Die Sauberkeitsprüfung nutzt
  jetzt die Git-Konfiguration dieses nativen Arbeitsrepositories; echte
  Quelländerungen bleiben geschützt. Die reguläre
  [Build-Workflow-Prüfung](test-evidence/26.4-snapshot-5/buildsupport-check.log)
  besteht alle 25 Fälle.

Die entsprechenden Vorher-/Nachher-Logs sind im
[Nachweisverzeichnis](test-evidence/26.4-snapshot-5/) enthalten. Vorläufige
Diagnoseläufe mit einem ersetzten Scheduler gelten ausdrücklich nicht als
finale native Abnahme.

## Native Abnahme

Alle zehn Gruppen der [Testmatrix](test-evidence/26.4-snapshot-5/native-matrix.json)
enden mit Exit 0. Zwei zusätzliche Startprüfungen bestehen ebenfalls. Jeder
Lauf verwendet die unten angegebene JAR mit identischem SHA-256, ohne
Diagnose-Agent oder ausgetauschte Klassen. Neue, markierte Testwelten liegen
unter `build/`; Verbindungen sind auf `127.0.0.1` beschränkt. Produktive
Welten werden nicht verwendet. Der Hash wurde nach jedem Matrixlauf erneut
verglichen.

| Gruppe / versionierter Runner unter `smoke-tests/` | Tatsächlich geprüfter Umfang | Nachweis |
| --- | --- | --- |
| `paper-october-update` | Laufzeit-Version, neue Eis-/Frostbite-/Eisball-/Jukebox-APIs, benachbarte Blockbiome, deterministische vollständige Block-/Biompaletten in getrennten Regionen, normale/Nether-Runtime-Welten, Plugin-Callbacks, Metadaten-I/O, Rezepte und Entladen | [JSON](test-evidence/26.4-snapshot-5/native-october.json) |
| `debug-ownership` | Drei Clients, OP/Gast-Grenzen, echte Regionsbesitzer, durch Brücken-Tickets ausgelöster Merge und Split, native Debugquellen, unveränderliche Pakete, Freeze, Abonnement-/Dimensionswechsel, Disconnect-Bereinigung; 41 protokollierte Prüfungen | [JSON](test-evidence/26.4-snapshot-5/native-debug.json) |
| `alliance-ownership` | Build-023-Regressionspfade für Allianzen und Besitzer-Kampfregeln, lokale und fremde Entities, Änderungen während Callbacks und Transfers bei zwei verbundenen Clients | [JSON](test-evidence/26.4-snapshot-5/native-alliance.json) |
| `runtime-snapshot` | Sechs Snapshots mit null/einem/mehreren Spielern, Regionen und Dimensionen, Wiederholung, Kopierfehler und Disconnect; echte komprimierte NBT-Daten für Levelwurzel, globale Speicher, Inventar, XP, Position und Dimension geprüft | [JSON](test-evidence/26.4-snapshot-5/native-snapshot.json) |
| `native-player-restore` | Öffentliche Prepare/Apply/Complete-Transaktionen, Idempotenz, Wiederholung, aktuelle Backups, echter Rollback, Transfer-Veto, fehlende Spielerdateien, Save-/Windows-Dateifreigabefehler, Tod/Schlaf, Generatorbindung und erneuter Snapshot ohne Reconnect | [JSON](test-evidence/26.4-snapshot-5/native-restore.json) |
| `native-pregeneration` | Parallele Dimensionen, Tick-Freeze, bereits gespeicherte Chunks, Pause/Resume/Cancel, Custom-Generator, absichtliche Save-/Checkpoint-Fehler, Runtime-Unload/Snapshot mit aktivem Job; sauberer Stop und echter Neustart mit Wiederaufnahme und erneuter Prüfung gespeicherter Chunks | [JSON](test-evidence/26.4-snapshot-5/native-pregen.json) |
| `native-navigation` | Nativer Wegfinder in getrennten Regionen, Paket-/Besitzerpfade und Rücksetzungen beim Regions-/Dimensionswechsel | [JSON](test-evidence/26.4-snapshot-5/native-navigation.json) |
| `native-spark` | Zwei lokale Profildateien mit tatsächlichen Stack-Samples, mehrere Tick-Worker und Netty, Spieleridentität, Regions-/Dimensionswechsel, Befehlsantworten und Keepalives während Freeze; keine Profilveröffentlichung | [JSON](test-evidence/26.4-snapshot-5/native-spark.json) |
| `end-portal-duplication` | Je 46 Portal-/Fallblock-Fälle mit deaktivierter und aktivierter Duplizierungsoption, Event-Vetos, Redirect, Retirement, Rücktransfer, Drop und Drachenei-Pfade | [aus](test-evidence/26.4-snapshot-5/native-portal-1.json), [an](test-evidence/26.4-snapshot-5/native-portal-2.json) |
| `end-portal-duplication`, Modus `end-portal-flight` | 20 echte Flug-/Portal-Fälle für fünf Fallblockmaterialien in vier Richtungen | [JSON](test-evidence/26.4-snapshot-5/native-flight.json) |
| `paper-october-update/worldgen.mjs` | Fehlende dimensionseigene Weltgenerierungsdaten werden aus den Einstellungen wiederhergestellt; beschädigte Daten verhindern einen betriebsbereiten Start und bleiben bytegleich erhalten | [JSON](test-evidence/26.4-snapshot-5/native-worldgen.json) |

Die komprimierten Laufzeitlogs liegen neben den JSON-Dateien als
`native-<Gruppe>.log.gz`. Der Restore hält beide Client-Verbindungen durchgehend
offen: je ein Login, null Kicks/Disconnects sowie erneute Stats-/Advancement-
Übertragung. Debug enthält genau den absichtlich ausgelösten Disconnect eines
Clients. Protokollierte Einzelprüfungen enthalten Wiederholungen; sie sind
nicht ebenso viele unterschiedliche Spielszenarien.

Die Versionsprüfung verwendet native Laufzeitdaten. Der Snapshot-Test prüft
unter anderem XP 73/147, sieben Diamanten, drei gespeicherte Spieler,
Overworld/Nether und eine Position jenseits von X=4096. Pregen prüft tatsächlich
einen zweiten Serverprozess mit denselben zuvor gespeicherten Testwelten.
Fehlerlogs der absichtlich injizierten Save-/Kopier-/Checkpoint-Fehler gehören
zur Abnahme; deren Wiederherstellung und Ergebnis werden ausdrücklich geprüft.

Die versionierten Runner werden jeweils mit Java-25-Pfad und JAR aufgerufen,
beispielsweise:

```powershell
node smoke-tests/debug-ownership/run.mjs 'C:\Program Files\Java\jdk-25.0.3\bin\java.exe' build/libs/tessera-server-26.4-snapshot-5.build.001-alpha.jar
```

Der Flugtest verwendet zusätzlich `TESSERA_SMOKE_MODE=end-portal-flight`.
`worldgen.mjs` erhält als drittes Argument eine vom October-Runner erzeugte,
sauber gestoppte und als disponibel markierte Testwelt. Die JVM-Läufe waren
mit `-XX:ActiveProcessorCount=4` begrenzt. Kein verwendeter Runner wird in
einem produktiven Serververzeichnis gestartet.

## Dokumentation und Testclient

Alle [16 vollständigen API-Beispiele](test-evidence/26.4-snapshot-5/api-examples.log)
kompilieren gegen die gebaute Snapshot-API und deren echten Classpath.
Die [Protokollclient-Tests](test-evidence/26.4-snapshot-5/protocol-client-tests.log)
bestehen drei Loopback-Fälle für bisherige Kompression, neue Login-Optionen
und die explizite Bestätigung vor Aktivierung der Kompression.

Die [Dokumentationsvalidatoren](test-evidence/26.4-snapshot-5/documentation-validator-tests.log)
bestehen 57 Fälle. Die [abschließende Artikel-/Changelog-Prüfung](test-evidence/26.4-snapshot-5/documentation-validation.log)
besteht mit 24 API-Artikeln/79 lokalen Links und 41 Releases/81 lokalen Links.
Die API-Referenz beschreibt neue Inhalte,
optionale Sounds, entfernte Schnittstellen, Fluid-Aliase, Blockbiome und
Generator-Callbacks mit ihren Ownership-Verträgen.

Für die bestehenden Validatoren wurden 13 bereits vorher ungültig formatierte
26.2-Changelogs normalisiert und ein veralteter relativer Berichtlink
korrigiert. Der Build-016-Bericht verweist nach der Patch-Neunummerierung auf
den weiterhin vorhandenen October-Backport. Bestehende Versionsnummern, Daten und historische Aussagen bleiben
erhalten; nicht getrennt dokumentierte Kategorien sind ausdrücklich so
gekennzeichnet. Kein Release wurde veröffentlicht.

## Artefakt und Prüfgrenzen

Artefakt: `build/libs/tessera-server-26.4-snapshot-5.build.001-alpha.jar`,
**56.934.637 Bytes**. SHA-256:

```text
08aef22ceeb788fe563ebfd3526513c0b082958ed0f3305213920dda45333534
```

Der [Nachweisindex](test-evidence/26.4-snapshot-5/manifest.json) enthält die
Hashes und Größen aller gesicherten Nachweise; die
[Prüfsummendatei](test-evidence/26.4-snapshot-5/SHA256SUMS) bezeichnet die JAR.
Der Ausgangscommit allein enthält die Portierung nicht: Die lokalen,
noch nicht committeten Quell-/Patchänderungen gehören zu diesem Ergebnis.

Die angeforderte lokale Build-/Native-Abnahme ist vollständig. Nicht geprüft
sind produktive 26.3-Weltmigrationen, der vollständige MCC-/MVE-/TAB-/LuckPerms-
Stack, Microsoft-Online-Authentifizierung, ein grafischer Vanilla-Client und
langfristige Last-/Leistungsvergleiche. Die Protokollclients verwenden Offline-
Identitäten ausschließlich in den lokalen Testwelten. Das ist keine allgemeine
Freigabe jeder Vanilla-Interaktion oder jedes Plugins.

Die Windows-Umgebung meldet fehlende OSHI/Perflib-Leistungszähler; spark wurde
mit seiner Java-Engine und echten gespeicherten Samples geprüft. Moonrise
protokolliert bei einzelnen Generierungsstufen noch nicht abgeschlossene
Status-Futures; die geprüften Jobs, Speicherungen und Neustarts schließen ab.
Sinopia wurde als gepflegte Quell-/Patchbasis geprüft, nicht als eigenständig
freigegebener Server: Einzelne dortige Helfer werden durch die bestehende
Tessera-Schicht ergänzt. Maßgeblich ist die vollständig angewendete und
geprüfte Tessera-Patchkette. Der Build bleibt ein lokaler Snapshot im
Alpha-Kanal, ohne Push oder Veröffentlichung.
