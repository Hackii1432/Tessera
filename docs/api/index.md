---
title: "Tessera API für Pluginentwickler"
description: "Öffentliche Erweiterungen und regionsichere Nutzung der integrierten Paper-/Folia-Basis auf dem 26.4-Snapshot-Zweig."
navTitle: "Einstieg"
order: 0
updated: 2026-11-04
minecraftVersion: "26.4-snapshot-7"
badge: "Referenz"
---

Diese Referenz begleitet Tessera **26.4 Snapshot 7 Build 002-alpha**, Java **25**,
auf `ver/26.4.x`. Der aktuelle Stand der lokalen Build- und nativen Abnahme ist im Repository-Bericht
`docs/PORTIERUNG-26.4-snapshot-7.md` dokumentiert.
Sie ergänzt die geerbte Bukkit-,
Paper-, Folia- und Adventure-API, ersetzt aber nicht deren gesamte Javadoc.

## Herkunft der Schnittstellen

**Sinopia** ist die integrierte, Paper-abgeleitete Basis, keine separate
Plugin-Abhängigkeit oder zweite Laufzeit. Darauf liegen Folias Regionsmodell
und Tesseras eigene Patches. Beibehaltene `io.papermc.paper`-/`org.bukkit`-Pakete
beweisen deshalb allein weder öffentliche Tessera-Erweiterung noch allgemeine
Thread-Sicherheit.

| Oberfläche | Herkunft und Rolle |
| --- | --- |
| `TesseraCapabilities`, `RuntimeWorldManager`, Snapshot- und Restore-Verträge | Öffentliche Tessera-Erweiterungen |
| Region-/Entity-/Global-/AsyncScheduler, Ownership-Prüfungen, regionale TPS | Geerbte Paper-/Folia-Schnittstellen und Folia-Schicht |
| Scoreboards | Bukkit-Oberfläche mit Tesseras regionsicherem Modell |
| `GameRules.ALLOW_EYES_OF_ENDER_USE` | Tessera-Erweiterung der Bukkit-Gamerules |
| Portal-/Respawn-Events | Geerbte Events; Tessera bindet sie in regionsichere Transferpfade ein |
| `PlayerPostEffects` | Paper-API über Sinopia, mit Tessera-Ownership-Vertrag |
| Typisierte PDC-Schlüssel, Batch-Rezepte, Entity-Physik und Befehlsmarker | Neue geerbte Paper-APIs; Folia-Besitzregeln bleiben maßgeblich |

CraftBukkit-/NMS-Klassen, interne Save-Queues, Region-IDs und Restore-Schreibschranken
sind keine zusätzliche öffentliche Plugin-API. Der native Restore wird nur durch
explizite Transaktionsaufrufe gestartet, nicht automatisch für jeden SMP.

## Themen

- [Projekt-Setup](project-setup.md) und [Capability-Erkennung](capabilities.md)
- [Thread- und Ownership-Modell](ownership.md) sowie [Scheduler](scheduler.md)
- [Runtime-Welten](runtime-worlds.md), [Templates](world-cloning.md),
  [Snapshots](world-snapshots.md) und [Unload](world-unloading.md)
- [Nativer Spieler-Restore](player-restore.md)
- [Scoreboards und Entity-Tags](scoreboards.md)
- [Events](events.md), [regionale TPS](region-tps.md), [Gamerules](gamerules.md)
- [Spieler-Post-Effects](player-effects.md) und [Konsole/RCON](commands.md)
- [Typisierte Persistent Data](persistent-data.md) und [Rezeptkataloge](recipes.md)
- [Entity-Physik, Mob-, SulfurCube- und Poplar-Kompatibilität](entity-and-tree-compatibility.md)
- [Chunk-Generierungsstatus](chunk-generation-state.md) und [neue Paper-APIs ab Build 022](paper-api-022.md)
- [Plattformkompatibilität](compatibility.md) und [Fehlerbehandlung](error-handling.md)
- [Plugin-Anpassungen für den 26.4-Snapshot-Zweig](snapshot-26-4.md)

## Grundregeln für Beispiele

Welt-/Blockarbeit gehört zum Ort, Entity-Arbeit zum aktuellen Entity-Besitzer,
globale Einstellungen zum Global-Thread und blockierende I/O auf einen eigenen
Executor oder AsyncScheduler. Kein `get()`, `join()` oder `sleep()` auf Tick- oder
Netzwerkthreads. Ein Future-Callback besitzt nicht automatisch eine Region.

Signaturblöcke beschreiben existierende Methoden; kürzere Codeblöcke sind Ausschnitte
mit den im Text genannten Variablen. Vollständige Beispielklassen sind gesondert
gekennzeichnet und werden gegen die gebaute Tessera-API kompiliert. Sie sind
Plugin-Beispiele, keine neuen Server-APIs. Fehler- und Disable-Regeln bleiben auch
bei der Übernahme einzelner Ausschnitte verbindlich.

## Stand und Prüfgrenzen

Seit Build 010 besteht der native Spieler-Restore-Vertrag **1**. Server-/Protokolltests
belegen dessen native Abläufe; die gemeinsame MCC-/MVE-/TAB-/LuckPerms-Abnahme
bleibt separat. Die Dokumentationsprüfung startet keine neuen Spielserver und
verspricht keine allgemeine Plugin- oder Vanilla-Kompatibilität.

Ausführliche, datierte Nachweise bleiben in der
[Repository-Dokumentation](https://github.com/Hackii1432/Tessera/tree/ver/26.3.x/docs).
