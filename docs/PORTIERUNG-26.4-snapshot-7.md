# Portierung auf Minecraft 26.4 Snapshot 7

Stand: 04.11.2026. Die lokale Portierung und die unten beschriebene automatisierte
Abnahme sind abgeschlossen. Alle nativen Gruppen verwenden dieselbe unveränderte
JAR, ohne Diagnose-Agent oder Klassenersatz. Es wurde kein Root-Commit, Push,
Release oder produktiver Serverwechsel durchgeführt.

Arbeitsbranch: `ver/26.4.x`. Ausgangspunkt war der vollständige lokale,
teils gestagte, teils ungestagte Snapshot-5-Arbeitsbaum einschließlich neuer
Dateien. Root-HEAD `f41b829bdaa086a987f0eeae5a5ae381d6a51cae` allein ist
noch der historische 26.3-Stand. Die [Snapshot-5-Nachweise](PORTIERUNG-26.4-snapshot-5.md)
bleiben unverändert als Vergleichsbasis erhalten.

Die [Erhaltungsprüfung](test-evidence/26.4-snapshot-7/preservation.json) bestätigt
alle 5.345 Ausgangsdateien und 52 unveränderte historische Nachweisdateien.
Der Patch-Export hatte 61 Patchdateien zusätzlich beziehungsweise neu gestagt.
Nach Sicherung dieses Zustands wurde ausschließlich deren ursprüngliche
Staging-Auswahl wiederhergestellt; der gesamte Index-Diff entspricht wieder
bytegenau der Anfangssicherung. Die portierten Arbeitsdateien blieben dabei
unverändert ([Nachweis](test-evidence/26.4-snapshot-7/staging-preservation.json)).

## Gepinnte Quellen

Die [erneute Quellenprüfung](test-evidence/26.4-snapshot-7/verified-sources.json)
vom 04.11.2026 bestätigt:

- Paper `dev/26.4` steht auf
  [`806b0db07c2c625f80cf47a1f6cab4d1735d1b8e`](https://github.com/PaperMC/Paper/commit/806b0db07c2c625f80cf47a1f6cab4d1735d1b8e)
  und weiterhin auf Snapshot 5. Es wurde kein Paper-Snapshot-7-Commit importiert.
  Die 37 zurückgestellten Paper-Minecraft-Features werden weiterhin durch
  unsere gepflegte aktive Patchkette abgedeckt.
- Mache `snapshot/26.4-snapshot-7`:
  [`0a8522bb9fbc8773facbe85e6f5b74682e91cc91`](https://github.com/PaperMC/mache/commit/0a8522bb9fbc8773facbe85e6f5b74682e91cc91),
  Koordinate `io.papermc:mache:26.4-snapshot-7+build.1`.
  ZIP: 68.241 Bytes, SHA-256
  `936aae5fb7953d05fcf95ea82310d54f8ea2c168dd26fd4766394f39f31e9f0b`.
- Mojangs Server: 63.476.160 Bytes, SHA-1
  `0870c02432ef2391ba7c586c3e113e98406aea20`, erneut mit dem offiziellen
  [Versionsmanifest](https://piston-meta.mojang.com/mc/game/version_manifest_v2.json)
  abgeglichen. Die Änderungen aus
  [Snapshot 6](https://feedback.minecraft.net/hc/en-us/articles/49936802465805-Minecraft-Java-Edition-26-4-Snapshot-6)
  und [Snapshot 7](https://www.minecraft.net/en-us/article/minecraft-26-4-snapshot-7)
  sind in der gemeinsamen Portierung berücksichtigt.

Die Paper-main-/Moonrise-Korrekturen bis
`e415f5e030435d3108d7b623b41b9e47901e9d12` und alle Snapshot-5-Fixes bleiben
Teil der Basis. `paperRef` ist Herkunftsdokumentation. Die historische
`oldPaperCommit`-Updatehilfe bleibt deaktiviert.

| Bestandteil | Geprüfter Stand |
| --- | --- |
| Minecraft | `26.4-snapshot-7` / `26.4 Snapshot 7` |
| Plugin-API / Kanal | `26.4` / `ALPHA` |
| Tessera | `002-alpha` |
| Java / Gradle / Paperweight | `25.0.3` / `9.8.0` / `2.0.0-beta.24` |
| Datenversion / Serie | `5127` / `main` |
| Protokoll | `1073742169` (`0x40000000 + 345`) |
| Ressourcenpaket / Datenpaket | `102.0` / `126.0` |
| Stable | `false` |

Diese Werte wurden aus der tatsächlichen JAR und auf dem laufenden Server
geprüft. Die Protokollclients verwenden die aktuellen Paket-IDs und behalten
Login-Options- und Kompressionsbestätigung bei.

## Technische Änderungen

- Die tatsächlichen Register enthalten 17 neue Blöcke, 18 neue Items und acht
  neue Sounds. Material, BlockType/ItemType, typisierte Schlüssel, Tags,
  BlockData, Legacy-Fallback und die öffentlichen Cold-/Flurry-Konstanten sind
  darauf abgestimmt. Vollständigkeitsprüfungen vergleichen echte Register.
  Die endgültigen Tags ersetzen alte Namen; Details zur API-Kompatibilität
  stehen im [Snapshot-Artikel](api/snapshot-26-4.md).
- Native Location-Effekte vorhandener Sulfur-Cube-Archetypen bleiben bei
  Registry-Anpassungen erhalten. Die öffentliche Builder-API stellt diese
  Effektliste noch nicht bereit; nur neu angelegte Archetypen beginnen ohne
  solche Effekte. Cold-Cube-Blockänderungen prüfen vor dem Zugriff den
  Blockbesitzer und nach Plugin-Callbacks erneut Entity, Welt und Besitzer.
  Entfernen oder Teleportieren beendet die alte Callback-Fortsetzung.
- Die Besitzerprüfungen werden durch Bewegung, Fall-/Blockeffekte,
  Equipment-Wechsel und die äußere Entity-Tickkette weitergegeben. Die neue
  Effect-Command-Tag-Unterstützung bleibt regionsweise geplant und prüft
  zwischen Effekten erneut die Zuständigkeit.
- Snapshot 7 versendet Entity-Änderungen nach Entity- und Blockentity-Ticks.
  Tessera trennt deshalb Moonrises Sichtbarkeitsaktualisierung von diesem
  neuen Versandzeitpunkt. Der Versand verwendet ausschließlich die aktuelle
  Regionsliste, prüft Besitzer/Welt/Entfernung und bereinigt Iterations- und
  Profilerzustand auch bei Fehlern. Ein globaler Entity-Map-Zugriff entfällt.
- ChunkTerrainBuilder und Carving verwenden die neuen Signaturen und den
  passenden Höhenkontext. Die Reihenfolge bleibt Noise → Plugin-Noise →
  Surface → Plugin-Surface/Bedrock → Carving → Plugin-Caves; Schalter,
  Folgephasen, Ressourcenbereinigung und der normale Vanilla-Pfad bleiben
  erhalten. `NOISE_BIOMES` und die Bereinigung im FEATURES-Ladepfad bleiben aktiv.
- Die neue LookControl-/StandardLookControl-Struktur und Bewegungs-APIs sind
  in die vorhandenen Paper-/Moonrise-/Folia-Pfade integriert. Containerziele
  werden frisch aufgelöst; beide Hälften eines Doppelcontainers behalten ihre
  Regionsprüfungen.
- Vanilla-DFU übernimmt weiterhin Datenversionen oberhalb der eigenen
  DataConverter-Schemas. Regressionen für die neue Sound-Komponentenmigration
  prüfen historische Defaults und bereits gültige optionale Werte.
  Fehlende Weltgenerierungsdaten werden nativ wiederhergestellt; beschädigte
  Daten werden mit eindeutiger Fehlermeldung unverändert zurückgewiesen.

## Dauerhafte Patchkette

Die [vollständige Feature-Zuordnung](test-evidence/26.4-snapshot-7/patch-mapping.json)
vergleicht mit den gesicherten vollständigen Snapshot-5-Dateien, nicht mit dem
alten Root-Commit. Jeder ursprüngliche Feature-Patch ist als portiert seinem
finalen Patch samt Hash zugeordnet. Keine bisherige Funktion oder Testgruppe
wurde für einen grünen Build deaktiviert.

| Schicht | Snapshot 5 | Snapshot 7 |
| --- | ---: | ---: |
| Sinopia Minecraft-Features | 50 | 50 |
| Tessera API-Features | 15 | 15 |
| Tessera Server-Features | 71 | 73 |
| Tessera Minecraft-Features | 77 | 79 |

Zusätzlich bleiben 931 Sinopia- und zwei Tessera-Minecraft-Dateipatches aktiv.
Neue Tessera-Features ergänzen die Location-/Fall-Callback-Absicherung, den
regionalen Versand nach dem Tick und die zugehörigen Regressionen. Normale
API-/Serverquellen liegen unter `sinopia/`; Minecraft-Anpassungen sind in
den vorgesehenen Patchschichten gespeichert und erneut angewendet worden.
Die Capture- und Sauberkeitsprüfungen bleiben aktiv. Der frühere bearbeitbare
Sinopia-Arbeitsbereich ist nach den späteren kanonischen Quellenänderungen
veraltet und darf nicht ohne erneute Vorbereitung übernommen werden.

## Build und automatisierte Prüfungen

Der [vollständige Root-Build](test-evidence/26.4-snapshot-7/buildTessera.log)
aus den dauerhaften Patches besteht mit explizitem JDK 25.0.3:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25.0.3'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:GIT_CONFIG_COUNT = '1'
$env:GIT_CONFIG_KEY_0 = 'core.longpaths'
$env:GIT_CONFIG_VALUE_0 = 'true'
.\gradlew.bat buildTessera --console=plain --max-workers=2 --no-parallel
```

Javadoc, Checkstyle, Bad-Call-Prüfungen und Testplugin-Kompilierung bestehen.
Die reguläre Gradle-Cache-Nutzung ist im Buildlog ausgewiesen.
Die Server-Test-JVM erhält jetzt 2 GiB Heap. Der erste vollständige Lauf traf
bei Gradles Standardgrenze von 512 MiB auf einen belegten OutOfMemoryError
während Mockito-Instrumentierung; der vollständige Wiederholungslauf mit der
dauerhaften Testkonfiguration ist die maßgebliche Abnahme. Die Server-
Laufzeitkonfiguration und die Werkzeugversionen wurden dafür nicht geändert.

| Modul | Fälle | Bestanden | Skips | Fehler |
| --- | ---: | ---: | ---: | ---: |
| folia-api | 529 | 527 | 2 | 0 |
| folia-server | 10.663 | 10.576 | 87 | 0 |
| paper-checkstyle | 3 | 3 | 0 | 0 |

Vollständige JUnit-Berichte und alle Ausgaben sind im
[Nachweisverzeichnis](test-evidence/26.4-snapshot-7/) gespeichert.
Die neuen Snapshot-7-Klassen laufen tatsächlich, einschließlich der Klassen
im Minecraft-Package über eine eigene JUnit-Suite. Die geerbten bedingten Skips
bleiben sichtbar; neue Portierungsprüfungen sind nicht deaktiviert.
Der [Vergleich der Skips](test-evidence/26.4-snapshot-7/skip-comparison.json)
zeigt exakt dieselben zwei API- und 87 Server-Fälle wie bei Snapshot 5.

Zusätzlich bestehen 57 Dokumentationsvalidator-Unitprüfungen, die drei
Protokollclient-Tests, API-/Changelog-Validatoren, alle 16 kompilierten
API-Dokumentationsbeispiele und die 25 Build-/Git-Schutzprüfungen.

Während der Umsetzung wurden Patchkonflikte, geänderte Signaturen und ein
verbliebener globaler Tracker-Zugriff korrigiert. Ein gefilterter Testlauf
scheiterte ausschließlich an drei dadurch leeren bestehenden Suites; außerdem
deckte die Testinventur die zunächst nicht ausgewählten Minecraft-Package-Tests
auf. Die Suite-Einbindung wurde ergänzt und die vollständige Testsuite danach
ausgeführt. Die Grenzen der Teilprüfungen wurden nicht als Gesamterfolg gewertet.
Ein kombinierter Apply-/Compile-Aufruf verwendete aufgrund der Gradle-Reihenfolge
noch alte Testquellen; Anwendung und Kompilierung wurden danach getrennt.

## Laufzeitbibliotheken

Die [Artefaktprüfung](test-evidence/26.4-snapshot-7/artifact-inspection.json)
liest die Bibliotheksliste der ausführbaren JAR: Netty einschließlich HAProxy
`4.2.19.Final`, LZ4 `1.12.1`, JNA/JNA-Platform `5.19.1`, SLF4J
`2.0.20`, Velocity-Native `4.1.0` und OSHI Common/Core-FFM `7.7.2`.
Das alte `oshi-core` ist nicht gleichzeitig enthalten. Das ausführbare
Manifest aktiviert Native Access. Der native spark-Lauf prüft die tatsächlich
gebündelte regionsichere Integration und speichert zwei Profile lokal.

Auf diesem Windows-11-System meldet OSHI-FFM beim Lesen von
`Perflib/009/Counter` den Win32-Fehler `0x00000057` und kann den
`Process`-Leistungszähler nicht abfragen (`0xc0000bb8`). Das bleibt eine
Einschränkung der ergänzenden System-/Prozessdiagnose. Derselbe Fehler ist mit
der hashgeprüften, unveränderten Mojang-Snapshot-7-JAR und `--initSettings`
[reproduziert](test-evidence/26.4-snapshot-7/vanilla-ffm-probe.log), ebenfalls
mit aktiviertem Native Access. Es ist somit kein ausschließlich von Tessera
verursachter Startfehler. Serverstart, alle nativen Gruppen und spark-Sampling
bestehen trotzdem. Der Vergleichslauf lädt keine Welt und gehört nicht zur
nativen Tessera-Testmatrix; deren JAR blieb unverändert.

## Native Abnahme

Alle zehn Gruppen der [Matrix](test-evidence/26.4-snapshot-7/native-matrix.json)
sowie die beiden Weltgenerierungs-Startfälle bestehen. Frische markierte
Testwelten unter `build/`, Loopback-Clients und derselbe SHA-256 verhindern
eine Verwechslung mit dem alten Snapshot-5-Artefakt. Kein Lauf ersetzt Klassen
oder lädt einen Diagnose-Agent.

| Gruppe | Nachweis |
| --- | --- |
| paper-october-update | Laufzeitversion, neue 17 Block-/Item-Zuordnungen, Flurry/Sounds, Cold-Cube-Effekt einschließlich Cancel/Entfernung/Dimensionswechsel, Terrain und Snapshot-APIs |
| debug-ownership / alliance-ownership | Unabhängige Regionen, tatsächlicher Merge/Split, Besitzer-/Callback-Pfade und Build-023/024-Regressionen |
| runtime-snapshot | Runtime-Lifecycle, Chunkladen/-speichern, sechs echte Level-Root- und drei Snapshot-NBT-Prüfungen |
| native-player-restore | Öffentliche Restore-Transaktion mit Spielern, Fehler/Rollback und erhaltener Generatorbindung |
| native-pregeneration | Native Pregen-Planung, Save/Reload sowie echter Prozess-Stop/Neustart und Generatorbindung |
| native-navigation | Navigation und Besitzerwechsel auf echten Tick-Threads |
| native-spark | Zwei Spieler auf verschiedenen Regionen, Freeze/Keepalive/Netzwerkkommando, Dimensionsteleport, echte Stack-Samples und lokale Profile |
| end-portal-duplication | Opt-in-Duplikation und deaktivierter Modus, jeweils 46 Fälle einschließlich Drachen-Eiern |
| end-portal-flight | 20 native Fallblock-Fälle: fünf Materialien in vier Richtungen, gedrehter Impuls, Flugstrecke, Drops und Hopperaufnahme |
| worldgen.mjs | Fehlende Einstellungen regeneriert; beschädigte Einstellungen abgelehnt und Datei erhalten |

Der Cold-Cube-Test ruft den echten nativen Blockwechsel-Einstieg auf dem
besitzenden Region-Thread bei eingefrorener Simulation auf. Die äußeren
Tick-/Callback-Fortsetzungen sind zusätzlich durch gezielte Regressionstests
abgedeckt.

## Artefakt und Grenzen

- Datei: `build/libs/tessera-server-26.4-snapshot-7.build.002-alpha.jar`
- Größe: 57.009.593 Bytes
- SHA-256: `8172c58fd860c1b01f45e7ef5d571daaa63b5b3172a0c3671590bb4f397d77aa`
- Maschinenlesbare Ergebnisse: [Manifest](test-evidence/26.4-snapshot-7/manifest.json),
  [Version](test-evidence/26.4-snapshot-7/version.json) und
  [Prüfsumme](test-evidence/26.4-snapshot-7/SHA256SUMS).

Die Abnahme ist eine lokale automatisierte Snapshot-Abnahme. Ein kompletter
MCC-/MVE-/TAB-/LuckPerms-Pluginverbund, Microsoft-Online-Login, grafischer
Vanilla-Client, Produktionswelt-Upgrade und Langzeitlast sind hier nicht geprüft.
Es gibt keine fertige Paper-Snapshot-7-Freigabe als zusätzliche Absicherung.
`002-alpha` bleibt ein lokaler ALPHA-Build.
