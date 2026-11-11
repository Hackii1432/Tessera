# Sinopia – Tesseras integrierte Paper-Basis

Dieses Verzeichnis ist versionierter Quellcode im Tessera-Repository, kein
Submodule und kein separat zu pflegendes Projekt. Der zentrale Einstieg ist
der Gradle-Wrapper im Tessera-Hauptverzeichnis.

Importiert aus PaperMC/Paper, Commit
`38b0bfeb67855206ede9cb1df4f3354c4611c4c2` (Minecraft 26.3-rc-2).
Ursprüngliche Lizenzen und Autorenhinweise bleiben erhalten. Dekompilierter
Minecraft-Code ist nicht enthalten; Änderungen daran bleiben Patches.

## Aktueller Portierungsstand: 26.4 Snapshot 8

Der Branch `ver/26.4.x` führt die lokale Snapshot-7-Basis einschließlich der
danach lokal committeten Korrekturen auf Minecraft `26.4-snapshot-8` weiter.
Tessera verwendet Build `003-alpha`, Plugin-API `26.4` und Java 25.
Die Mojang-Basis hat Datenversion `5128/main`, Protokoll `1073742170`
und Paketformate `103.0` / `127.0`.

Paper `dev/26.4` steht beim Quellenabgleich vom 11.11.2026 weiterhin auf
`806b0db07c2c625f80cf47a1f6cab4d1735d1b8e` und Snapshot 5. Es wurde kein
Paper-Snapshot-8-Commit importiert. Mache bei
`d7a39d8078f26e001bdf7c20083842ddf8ef6ff5` scheitert upstream bereits an
seiner Patchanwendung; ein veröffentlichtes Snapshot-8-Artefakt fehlt.
Deshalb enthält [build-data/mache](build-data/mache/README.md) den nachvollziehbar
gepinnten lokalen Compiler-Fork
`dev.tessera.mache:mache:26.4-snapshot-8+build.tessera.1` samt Lizenz,
Quellpatch und Reproduktionsanleitung. Er ist keine PaperMC-Veröffentlichung.

Die bisherige Paper-main-/Moonrise-Integration bis
`e415f5e030435d3108d7b623b41b9e47901e9d12`, Leafpile 1.3.2, DataConverter
und alle bisherigen Feature-Schichten bleiben erhalten. `paperRef` dokumentiert
weiterhin die ursprüngliche Herkunft; `oldPaperCommit` bleibt deaktiviert.
Den Prüfstand dokumentiert der [Snapshot-8-Portierungsbericht](../docs/PORTIERUNG-26.4-snapshot-8.md).
Die Berichte für [Snapshot 7](../docs/PORTIERUNG-26.4-snapshot-7.md) und
[Snapshot 5](../docs/PORTIERUNG-26.4-snapshot-5.md) bleiben historische Nachweise.
Die folgenden Abschnitte beschreiben die frühere 26.3-Integration.

Lokale Integrationsänderungen:

- Name der Basis: Sinopia. Tessera bleibt das finale Serverprodukt.
- Papers historische `oldPaperCommit`-Updatehilfe ist deaktiviert: deren
  Commit existiert nicht im generierten lokalen Git-Snapshot.
- Die 34 ursprünglich zurückgestellten Minecraft-Feature-Patches sind auf
  26.3-rc-2 portiert und unter `paper-server/patches/features/` aktiviert.
  Patch 0035 ergänzt die 26.3-Datenmigration und Quellkompatibilität.
  Patch 0036 korrigiert die rekursive Schlaf-Aufrufkette bei normalen Betten und
  Strohbetten. `CraftHumanEntity#sleep` reicht `force` wieder weiter; zwölf
  Regressionstestfälle sichern diese Korrekturen ab (13. September 2026).
  Patch 0037 korrigiert Gamerule-Befehlsrückmeldungen nach erfolgreicher Änderung
  und berücksichtigt Plugin-Abbrüche sowie angepasste Werte. Elf Regressionstests
  prüfen Befehlsstatus, Rückgabewert und Rückmeldung (13. September 2026).
  Patch 0038 ergänzt die Bukkit-Zuordnung der drei Vanilla-Poplar-Farben für
  natürliches Wachstum und Knochenmehl. API und CraftRegionAccessor unterstützen
  dieselben Typen; Tesseras Folia-Basispatch hält die Zuordnung threadlokal.
  22 Regressionstestfälle prüfen Zuordnung, Platzierungspfad, Farbauswahl und
  Thread-Isolation (13. September 2026).
  Dies ist keine Produktionsfreigabe; Prüfstand: `../docs/PORTIERUNG-26.3-rc-2.md`.
- Technische Paper-/Bukkit-Paketnamen und interne Modulpfade bleiben erhalten.

Normale API-/Serverdateien können direkt hier bearbeitet werden. Für Minecraft
den generierten Sinopia-Arbeitsbereich verwenden, siehe
`../docs/SINOPIA-WORKFLOW.md`.

Künftige Upstream-Änderungen mit den lokalen Änderungen zusammenführen und
den Herkunftscommit hier sowie im root-`paperRef` dokumentieren. `paperRef`
ist kein automatischer Download-/Updatebefehl mehr.

## Selektive Paper-Backports vom 14. September 2026

Der Importstand bleibt `38b0bfeb67855206ede9cb1df4f3354c4611c4c2`.
Aus `dev/26.3` wurden gezielt Korrekturen bis
`e285a336a6bc7ccdec8803d528c67c80d431760a` übernommen, kein vollständiger Rebase.
API-/Adapteränderungen liegen direkt in Sinopia; Minecraft-Patch 0039 enthält
die Laufzeitkorrekturen für Braustand, Zeitbefehl, Notenblock, Bett-Explosion,
Struktur-Seed, NBT, Blocktransformation und Schild-Zeichenlimit.
Die Folia-spezifische Abbruch-Zuständigkeit liegt in Tesseras Minecraft-Patch
0037. Der vorhandene Schildplatzierungs-Patch 0036 bleibt erhalten.

Original-Commits, bewusst ausgelassene Änderungen, Tests und Build-Anleitung:
[Paper-Backports](../docs/PAPER-BACKPORTS-2026-09-14.md).

## Minecraft 26.3-rc-3

Mit Build 001 wurde die lokale Minecraft-Basis auf `26.3-rc-3` umgestellt, mit
`io.papermc:mache:26.3-rc-3+build.1` aus dem offiziellen Mache-Release.
Mache-Herkunft: `88f922b9326db08bb96c6ca7aef80a92a9cc83ef`.
Die Paper-Importreferenz und die oben beschriebenen selektiven Backports bleiben
erhalten; es wurde kein neuer Paper-Gesamtstand importiert.

Alle vorhandenen Minecraft-Patches ließen sich unverändert auf RC3 anwenden.
Der Vergleich der vollständigen erzeugten Tessera-Minecraft-Quellen mit RC2
zeigt ausschließlich die erwarteten Änderungen in `DetectedVersion` und
`SharedConstants`: Datenversion `5022`, Snapshot-Protokoll `338` beziehungsweise
`1073742162` auf der Verbindung. Die Minecraft-Versionsressource wurde ebenfalls
aus der offiziellen RC3-Basis übernommen. Die Plugin-API-Version bleibt `26.3`.

`MinecraftRc3VersionTest` prüft die tatsächlichen Laufzeit-Versionsdaten und
Minecraft-Konstanten, nicht nur den Namen des Build-Artefakts.

## Minecraft 26.3 Release – Build 005

Die aktuelle lokale Minecraft-Basis ist das offizielle Release `26.3` mit
`io.papermc:mache:26.3+build.1`. Mache-Herkunft ist Commit
`56bbc351c83dd071f69a1a0f79c3ccfad8ca618e` im Branch `release/26.3`.
Die Datenversion ist `5023`, das Release-Netzwerkprotokoll `777`.
Ressourcenpakete verwenden Format `97.1`, Datenpakete Format `121.0`.

Root- und Sinopia-Version sind gemeinsam umgestellt; der zugehörige
Tessera-Gradle-Patch verweist auf denselben Mache-Build. `paperRef` bleibt die
ursprüngliche Importreferenz. Es wurde kein vollständiger Paper-Rebase vorgenommen.
Die bisherigen selektiven Backports und Folia-/Tessera-Patches bleiben erhalten.

Der bisherige RC3-Test wurde durch `MinecraftReleaseVersionTest` ersetzt.
Er prüft Versionskennung, Datenversion, Versionsserie, Release-Protokoll,
Paketformate und den Stable-/Snapshot-Status der tatsächlichen Laufzeitdaten.
Java 25, Plugin-API-Version `26.3` und Gradle `9.4.1` bleiben unverändert.
Tessera bleibt trotz der veröffentlichten Minecraft-Basis im Alpha-Kanal.

Änderungen und abschließender Prüfstand:
[Build-005-Changelog](../docs/builds/26.3/0.0.5.md).

## Selektive Paper-Backports vom 21. September 2026

Aus dem geprüften `dev/26.3`-Stand `c13e3c9f0a79d0a117af4273d872c767f05b0751`
sind acht empfohlene Korrekturgruppen und die kleine Region-Dateicache-Verbesserung
übernommen. Minecraft-Patch 0044 enthält die allgemeinen Laufzeitkorrekturen;
API-/Adapteränderungen und allgemeine Regressionstests liegen direkt in Sinopia.
Tesseras ergänzende Regionsanpassungen stehen in den Minecraft-Patches 0040–0042.
Es handelt sich nicht um einen vollständigen Rebase. Importreferenz, DataConverter
und Minecraft-/Werkzeugversionen bleiben unverändert. Die Korrekturen sind
Tessera Build `006-alpha` zugeordnet.

Umfang, Original-Commits, Kompatibilitätsgrenzen und Build-Befehl:
[Backport-Dokumentation](../docs/PAPER-BACKPORTS-2026-09-21.md).
Veröffentlichungsnotizen: [Build-006-Changelog](../docs/builds/26.3/0.0.6.md).

## Paper main vom 25. September 2026

Die 17 Commits zwischen dem zuvor geprüften c13e3c9 und
`a15fed9c16a5cc93e4ff38d6e2135623e2dc9daa` wurden inhaltlich integriert:
Laufzeit-/API-Korrekturen, Moonrise-Paletten- und NBT-I/O-Optimierungen,
Unload-Kopieroptimierung, Leafpile 1.2.2 sowie Gradle 9.8.0 mit Paperweight beta24.
Gleichwertig vorhandene Änderungen wurden nicht doppelt übernommen.
Minecraft-/Mache-Basis, ursprüngliche Importreferenz und DataConverter bleiben erhalten.
Die obsolete Brain-Memory wird im bestehenden 26.3-DFU-Pfad entfernt.

Sinopia-Minecraft-Patches 0045 und 0046 enthalten die allgemeinen Änderungen;
ergänzende Tessera-Patches sichern die Regionszuständigkeit.
Umfang, Quellen und Prüfergebnisse:
[Paper-main-Integration](../docs/PAPER-MAIN-INTEGRATION-2026-09-25.md).

## Selektive Paper-Beta-Integration vom 28. September 2026

Verglichen wurde `a15fed9c16a5cc93e4ff38d6e2135623e2dc9daa` mit
`c27ca36bf1d9d705e260f1cfb866c97de1ac537d`. Die funktionalen Backports liegen in
Sinopia-Minecraft-Patch 0047 und den direkt versionierten API-/Adapterquellen.
Leafpile 1.2.4 verwendet einzelne Module; Tesseras Gradle-Patch ergänzt den
Folia-Profiler. Dazu kommen zwei ältere API-Lücken: `TreeType.POPLAR` und
SulfurCube-Ausrüstung. Farbige Poplar-Typen und die natürliche Eventzuordnung
bleiben erhalten. Die lokale Vanilla-DFU-Migration und der bestehende
Region-Dateicache werden nicht durch einen unvollständigen Upstream-Rebase ersetzt.

Tessera Build `011-beta` setzt den Beta-Kanal in beiden Buildschichten. Paper-eigene
CI-Infrastruktur und README-Sponsoren wurden nicht übernommen. `paperRef` bleibt
Import-Provenienz. Original-Commits, Regionsanpassungen und tatsächliche Prüfungen:
[Beta-Integration](../docs/PAPER-BETA-INTEGRATION-2026-09-28.md).

## Selektive Paper-Integration vom 6. Oktober 2026

Geprüfter Bereich: `c27ca36bf1d9d705e260f1cfb866c97de1ac537d` bis
`4728a906edb501c3749dfcc437a419094a95a2c7` (26 Commits). 21 funktionale
Änderungen einschließlich expliziter Snapshot-Übergabe, Chunk-Unload-Konfiguration
und JLine 4.4.6 sind übernommen. Vier Paper-eigene CI-/CODEOWNERS-Änderungen
bleiben bewusst ausgelassen; der Schutz vor doppeltem Spieler-Entfernen beim
Konfigurationswechsel ist in Folia bereits gleichwertig vorhanden.

Sinopia-Minecraft-Patch 0048 enthält die Laufzeitänderungen. Öffentliche API und
CraftBukkit-Adapter liegen direkt in Sinopia; zusätzliche Folia-Ownership-Prüfungen
werden in Tessera-Patches gesichert. Der bisherige Snapshot-ThreadLocal-Patch
entfällt zugunsten expliziter Parameter, nicht zugunsten ungeschützter Zugriffe.
Der Patch-Rebuild normalisiert mehrere historische Ganzdatei-/Zeilenende-Diffs;
ihre bestehenden Funktionen bleiben erhalten. Kein vollständiger Paper-Rebase
und keine neue Minecraft-, Mache-, Leafpile- oder DataConverter-Version.

Umfang, Original-Commits und Nachweise:
[Integration und Build 016](../docs/PAPER-INTEGRATION-2026-10-06.md).

## Vollständige fachliche Paper-Integration vom 11. Oktober 2026

Die 19 folgenden Paper-Commits bis
`99867f8f9207d3164696e469435a067330473743` sind fachlich integriert. Beide
Moonrise-Synchronisierungen, neue öffentliche APIs und Datenmigrationen gehören
zu Tessera `019-beta`. Der reine Patch-Rebuild und die bereits gleichwertig
vorhandene DragonBattle-Korrektur benötigen keine zweite Verhaltensänderung.

API-/Adapterquellen und kleine Quellpatches sind direkt in Sinopia versioniert.
Die größeren nativen Änderungen liegen in den Tessera-Minecraft-Patches 0062–0064;
deren Export sichert ausdrücklich die bestehenden Folia-Änderungen. Das ersetzt
weder die vollständige historische Moonrise-Basis noch Tesseras DataConverter-
Brücke: Die neuen typisierten Migrationen laufen im bereits verwendeten Vanilla-
DFU-Pfad. Runtime-Rezeptänderungen publizieren unveränderliche Kataloge auf dem
Global-Besitzer; Client-/RecipeBook-Arbeit läuft auf dem aktuellen Spielerbesitzer.

Spark wird auf `1.10.191` aktualisiert, JOML nutzt standardmäßig den Pfad ohne
`sun.misc.Unsafe`, und die Server-JAR erklärt ihre erforderliche Native-Access-
Berechtigung. Minecraft/Mache, Java 25, Gradle, Paperweight, Leafpile und die
ursprüngliche `paperRef`-Importprovenienz bleiben unverändert.

Quellen, Folia-Anpassungen und Prüfumfang:
[Paper-Integration 019](../docs/PAPER-INTEGRATION-2026-10-11.md).

## Fachliche Paper-/Moonrise-Integration vom 26. Oktober 2026

Der geprüfte Bereich nach `99867f8f9207d3164696e469435a067330473743`
bis `e415f5e030435d3108d7b623b41b9e47901e9d12` umfasst 54 Commits.
Die empfohlenen Laufzeitkorrekturen und öffentlichen APIs sowie beide großen
Moonrise-Updates sind in Tessera `022-beta` integriert. Leafpile verwendet
`1.3.2` einschließlich `ioutil` und des weiterhin benötigten Folia-Profilers.
Minecraft/Mache, API 26.3, Java 25 und der Beta-Kanal bleiben unverändert.
Papers Stable-Promotion wird nicht als Tessera-Stable-Freigabe übernommen.

Die nativen Änderungen liegen als eigene Tessera-Minecraft-Patches vor;
API-/Adapterquellen sind direkt in dieser Basis versioniert. Der Quellvergleich
wurde aus vollständig angewendeten alten und neuen Paper-Patches gewonnen,
nicht durch Ersetzen der Folia-Implementierung. Die Spieler-/Regionsbesitzer,
atomaren globalen Rezeptkataloge, lokalen Baumgenerator-Kontexte, Map-Sperren,
Restore-Schreibschranken und Runtime-Weltbindungen bleiben erhalten.

Chunk-Statusabfragen verwenden veröffentlichte Metadaten und asynchrones I/O,
keine synchronen Fremdregions- oder Global-Weltzugriffe. JLine-Hooks laufen erst
nach dem Log-Drain; der bisherige idempotente Shutdown bleibt aktiv. Der
Scheduler-Abbruchfix gilt auch für den echten Folia-Regionsscheduler.

Herkunft, vollständige Commitzuordnung und tatsächlich ausgeführte Prüfungen:
[Paper-Integration 022](../docs/PAPER-INTEGRATION-2026-10-26.md) und
[Buildbericht 022](../docs/BUILD-26.3-022.md).
