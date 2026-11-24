# Tessera: Minecraft 26.4 Snapshot 10

Portierung der lokalen Snapshot-8-Basis auf Snapshot 10 einschließlich der
Serveränderungen aus Snapshot 9. Ausgangspunkt ist der saubere lokale Branch
`ver/26.4.x` bei `b8e9a42cede9c406612c79db54ed31d567347080`.
Portierung und die dokumentierte automatisierte Abnahme sind am
18. November 2026 abgeschlossen.

Ziel ist `tessera-server-26.4-snapshot-10.build.004-alpha.jar`, Java 25,
Plugin-Metadatenversion `26.4`. Die native Mojang-Version hat Datenversion
`5130/main`, Protokoll `1073742172`, Ressourcenformat `104.0` und Datapack-Format
`128.0`.

## Herkunft

Mojangs [aktualisierte Snapshot-9-/10-Mitteilung](https://www.minecraft.net/en-us/article/minecraft-26-4-snapshot-9)
beschreibt Snapshot 9 und den Snapshot-10-Hotfix. Die beiden geprüften
Server-JARs unterscheiden sich bei den 18.233 Klasseneinträgen ausschließlich
in `DetectedVersion` und `SharedConstants`. Datenressourcen und Versionsdaten
werden trotzdem aus Snapshot 10 übernommen.

Mache verwendet das offizielle Artefakt
`io.papermc:mache:26.4-snapshot-10+build.1` aus
[`511e7605c2bfa4448d3515c1359c96fd52fb5bf8`](https://github.com/PaperMC/mache/commit/511e7605c2bfa4448d3515c1359c96fd52fb5bf8).
Die [Kompatibilitätsanpassung](../sinopia/build-data/mache/snapshot-10/README.md)
ändert nur drei Patch-Header-Zeilennummern; alle 107 Compilerpatches lassen sich
strikt anwenden. Die offiziellen Gradle-Abhängigkeiten bleiben erhalten.

Paper `dev/26.4` wurde bei
`806b0db07c2c625f80cf47a1f6cab4d1735d1b8e` auf Snapshot 5 geprüft. Die lokale
Sinopia-Basis und ihre bisherigen selektiven Backports werden fortgeführt;
ein neuer vollständiger Paper-Gesamtstand wird nicht behauptet.

Die offiziellen Versionsmanifeste für
[Snapshot 9](https://piston-meta.mojang.com/v1/packages/21a3a608f14e325f4e0f589c96efeac6549988a1/26.4-snapshot-9.json)
und [Snapshot 10](https://piston-meta.mojang.com/v1/packages/cdbd48e283ee0b45167cc8e86d1265a4d6b7a292/26.4-snapshot-10.json)
wurden separat aufgelöst und ihre Serverdateien geprüft. Der Snapshot-10-
Bundler hat 63.998.326 Bytes, SHA-1
`d713516162441e0961e1ccfb85d8feeb01b50fd6` und SHA-256
`54648ab1ee76981c3aa27b2456f325f9e77be35098ebcd9493fd45fbce7b415d`.

| Bestandteil | Zielstand |
| --- | --- |
| Minecraft | `26.4-snapshot-10` / `26.4 Snapshot 10` |
| Tessera / Plugin-Metadaten / Kanal | `004-alpha` / `26.4` / `ALPHA` |
| Datenversion / Serie | `5130` / `main` |
| Protokoll | `1073742172` (`0x40000000 + 348`) |
| Ressourcenpaket / Datenpaket | `104.0` / `128.0` |
| Stable | `false` |
| Java / Gradle / Paperweight | `25.0.3` / `9.8.0` / `2.0.0-beta.24` |

## Snapshot 9 und bestehende Serververträge

Die vollständigen nativen Snapshot-10-Quellen bilden die Basis. Änderungen aus
Snapshot 9 werden damit auch dort übernommen, wo kein Tessera-Patch nötig
ist: unter anderem lokale 2D-Koordinaten, Befehls- und Scheduling-Korrekturen,
Fahrboost-Dauer und -Speicherung, neue Datenressourcen und Blockgeräusche.
Der zusätzliche Vergleich der Snapshot-9-/10-Klassen grenzt den Hotfix ab;
er ersetzt keinen Ressourcenvergleich und keinen Clienttest.

### Dispenser

Die alte Klassenhierarchie wurde durch die neue Registry `dispense_behavior`
und Verhaltenslisten ersetzt. Bukkit- und Folia-Verträge sind auf die neuen
Implementierungen übertragen: Vorereignisse, `BlockDispenseEvent`, Armor-,
InventoryMove-, Spawn-, Ignite-/TNT-, Dünge- und Scherereignisse sowie
Abbruch und geänderte Items. Die Verhaltenskette läuft nach einem normalen
Fehlschlag weiter; Abbruch und bereits erledigte Ersatzaktionen stoppen sie.

Item-Ersetzungen verwenden die Verhaltensliste des neuen Items. Ein begrenzter,
lokaler Aufrufkontext verhindert erneute Ereignisse für denselben Ersatzschritt
und unbegrenzte Rekursion. Dropper behalten ihre Itemausgabe und ihre
Inventartransfer-Semantik. Boote und Loren beachten den tatsächlichen Typ in
`entity_data`; die Projectile-Konfiguration berücksichtigt Datapack-Offsets,
Geschwindigkeit, Streuung und Geräusche.

Vor Regionszugriffen und nach Plugin-Rückrufen werden Quelle, Blockentity und
Ziel geprüft. Entfernte Quellen oder Ausrüstungsziele erlauben keine weitere
Inventaränderung. Ein Projectile-Offset in einen ungeladenen fremden Bereich
erzwingt keinen Chunkload. Knochenmehl verwendet weiterhin die regionslokale
Block- und Baumtyp-Erfassung.

Die neue Fluidimplementierung löst das passende Eimer-Item im Register auf.
Der bisherige mutationsfreie Paper-Prüfzugriff hatte dort keinen
Registerzugriff. Die Korrektur stellt ausschließlich das Register der
aufrufenden Welt bereit und hält Schreibzugriffe weiterhin wirkungslos;
Spieler- und Dispenser-Aufrufstellen sind angepasst. Wasser und Lava sind
gesondert abgesichert.

### Login und Verschlüsselung

Der neue native Austausch verwendet X25519/HKDF mit getrennten Schlüsseln und
IVs pro Richtung. `key-rotation-period-seconds` unterstützt den nativen
Standardwert 60 und pro Verbindung erzeugte Schlüssel bei 0. Papers asynchrone
Authentifizierung, Vor-Login-Ereignisse, Cookies und Velocity-Routing bleiben
in der bestehenden Verbindungslaufzeit eingebunden.

Die Velocity-Cipher-Factory 4.1 nimmt keinen unabhängigen IV an. Deshalb
übernimmt ein kleiner JDK-Cipher-Adapter die Verschlüsselung innerhalb der
bestehenden Netty-Pufferverarbeitung. Die native Kompression bleibt erhalten.
Die Regressionstests prüfen Schlüsselaustausch, Kontext-/Signaturprüfung,
Schlüsselrotation, fragmentierte verschlüsselte Netty-Daten in beiden
Richtungen und das neue Schlüsselpaket. Das ist kein Login mit einem echten
Microsoft-Konto und keine externe Proxy-Abnahme.

### Schadensverarbeitung, Daten und öffentliche API

Die native Schildrückgabe unterscheidet einen fehlenden Block von einem
vorhandenen Block mit null Schaden. Die Paper-Schadensbrücke erhält diese
Unterscheidung; der vorgesehene Rückstoß durch ungeblockte Schneebälle bleibt
möglich. Drachenfeuerbälle behalten die neuen Kollisions- und Entfernungsregeln
zusammen mit den Bukkit-Ereignissen. Die Ozelot-Migration erhält `Trusting`
über Vanilla-DFU und DataConverter.

`CURRENT_DOWN` und `BUBBLE_COLUMN_UP` besitzen die neuen `Float`-Parameter;
datenlose bisherige Bukkit-Aufrufe verwenden Radius 0,5 beziehungsweise
Pop-Chance 0. Drei entfernte native Level-Event-Geräusche sind für die
bisherigen Bukkit-`Effect`-Konstanten über Soundpakete überbrückt; die
Konstanten sind deprecated. Der neue Damage-Type-Tag ist als API-Schlüssel
enthalten. Die native Dispenser-Komponente bleibt ohne erfundenen typisierten
Bukkit-Builder; diese Grenze ist im API-Artikel dokumentiert.

## Patch-Erhalt und Reproduzierbarkeit

| Patchschicht | Ausgangsstand | Neuer Stand |
| --- | ---: | ---: |
| Sinopia-Features | 51 | 53 |
| Tessera-API-Features | 15 | 15 |
| Tessera-Server-Features | 74 | 75 |
| Tessera-Minecraft-Features | 80 | 80 |

Alle bisherigen Feature-Dateien bleiben vorhanden. Die zwei zusätzlichen
Sinopia-Features sichern Rückruf-/Schildverträge und die Eimer-Vorprüfung;
das zusätzliche Tessera-Server-Feature passt die vorhandene
Netzwerkregression an die neuen Richtungsschlüssel an. 953 Sinopia-
Quellpatches und zwei Tessera-Quellpatches werden angewendet.

Zwölf durch den Dispenser-Umbau abgelöste Originalpatches sind mit SHA-256
und Zuordnung ihrer Nachfolger
[bytegenau archiviert](../upstream-patches/sinopia/snapshot-8-dispensing/README.md).
42 bereits im Ausgangsstand versionierte alte `.rej`-Diagnosen bleiben
[ebenfalls unverändert archiviert](../upstream-patches/sinopia/snapshot-8-rejected/README.md),
außerhalb des aktiven Patchbaums. Die neue Patchanwendung benötigt keine
zurückgewiesenen Hunks.

Das offizielle Mache-ZIP hat SHA-256
`1934289d14879182cd8b772e7a6a3ec469de6e88d9d4292447d96e4bbed5ed5c`.
Die lokale Kompatibilitätsdatei hat SHA-256
`6c46391d661a233a3ffa4d947eb5e4a8a392885ceb4664394f76d5a9f2008aba`.
Von 108 ZIP-Einträgen ändern sich nur drei Patch-Header; Lizenz, Patchinhalt
und Bibliotheksmetadaten bleiben erhalten. Die versionierte Anleitung enthält
das Reproduktionsskript und den vollständigen Header-Diff.

Gebaut wird aus der kanonischen `sinopia/`-Quelle über `prepareSinopia`,
`applyAllPatches` und `buildTessera`. Native Änderungen wurden aus einem
gesicherten editierbaren Workspace als Patches exportiert und erneut
angewendet. Generierte Minecraft-Quellen gehören nicht in den Root-Index.
Der ursprüngliche leere Index und der Root-Commit bleiben erhalten;
Änderungen liegen zur Prüfung im Arbeitsverzeichnis.

## Automatisierte Prüfungen

Der vollständige `buildTessera`-Lauf nach der Eimer-Korrektur ist erfolgreich
(7 Minuten 52 Sekunden), einschließlich erneuter Patchanwendung, Java-
Kompilierung, JUnit, Checkstyle, Scan auf verbotene Aufrufe und Paperclip-JAR.

| JUnit-Bericht | Prüfungen | Bestanden | Übersprungen | Fehler |
| --- | ---: | ---: | ---: | ---: |
| Folia-API | 529 | 527 | 2 | 0 |
| Folia-Server | 10.688 | 10.601 | 87 | 0 |
| Paper-Checkstyle | 3 | 3 | 0 | 0 |
| Gesamt | 11.220 | 11.131 | 89 | 0 |

Die übersprungenen Prüfungen stimmen einzeln mit dem historischen
Snapshot-8-Nachweis überein; es wurden keine weiteren Prüfungen deaktiviert.
Die neuen Crypto-, Partikel-, Effekt- und Eimer-Regressionen wurden ausgeführt.
Zusätzlich bestanden 60 Node-Prüfungen, 25 Buildsupport-Prüfungen mit echten
temporären Git-Repositories und 17 gegen die fertige API kompilierte Beispiele.

Alle 14 Laufzeitgruppen bestanden mit der unten genannten unveränderten JAR,
ohne Diagnose-Agenten:

| Laufzeitgruppe | Geprüfter Bereich | Ergebnis |
| --- | --- | --- |
| `snapshot10` | 22 neue Snapshot-9-/10-Prüfungen, echter Protokollclient | bestanden |
| `october` | Bisherige Oktober-Backports und Snapshot-Funktionen | bestanden |
| `debug`, `alliance` | Debug- und Allianzzugriffe auf den zuständigen Regionen | bestanden |
| `snapshot`, `restore` | Weltsnapshots, Level-/NBT-Erhalt und Spieler-Restore | bestanden |
| `pregen` | Native Pregeneration, Freeze-Verhalten und Wiederanlauf | bestanden |
| `navigation` | Native Navigation und Besitzerwechsel | bestanden |
| `spark` | Native lokale Profiler-Aufzeichnung und Freeze-Verhalten | bestanden |
| `portal`, `flight` | Wiederholte End-Portal-Übergänge, Abbrüche und Flugzustände | bestanden |
| `data`, `whitelist`, `disconnect` | Datenbefehle, asynchrone Profile und Verbindungsabbau | bestanden |

Zusätzlich bestand der Weltstart mit fehlenden Weltgenerator-Daten
(Wiederherstellung) und mit absichtlich beschädigten Daten (Startabbruch,
Datei unverändert). Beide Versuche arbeiten auf einer eigenen Kopie der
bestandenen Oktober-Testwelt. Die einzelnen Ergebnisse, Laufzeiten und
Prüfsummen stehen im [Nachweismanifest](test-evidence/26.4-snapshot-10/manifest.json).

Die 24 API-Artikel und der neue Changelog `0.0.4` sind einschließlich ihrer
Links geprüft. Der globale Changelog-Validator scheitert weiterhin am bereits
vorher bestehenden fehlenden Abschnitt „Änderungen am Unterbau“ in
`docs/builds/26.4/0.0.2.md`. Diese historische Datei bleibt bytegleich;
die Validierungsregeln wurden nicht abgeschwächt.

## Artefakt und Nachweise

Die startbare JAR liegt unter
`build/libs/tessera-server-26.4-snapshot-10.build.004-alpha.jar` und hat
56.847.801 Bytes. SHA-256:

```text
6d344bbd63bf24f7bf57045e16bc98e5f7a8fcb4dd2f9790bfa574d9c10731c9
```

Ihre eingebettete `version.json`, die Paperclip-Zielversion, Mojangs
Download-URL und Bundler-Prüfsumme wurden direkt aus der JAR geprüft.
Die kanonischen Sinopia-Dateien stimmen bytegenau mit dem für den
erfolgreichen Build verwendeten Snapshot überein. Dessen Fingerprint ist
`54ccf96457baf7ec284a09043471f7f3515fffc0f902a9640c2434c3e57e43bd`.
Die generierten Git-Repositories haben keine unexportierten Änderungen.

Die neue Laufzeitprüfung ist unter
[`smoke-tests/snapshot-ten`](../smoke-tests/snapshot-ten/README.md)
reproduzierbar. Das Prüfplugin wurde nach dem Serverbuild nochmals mit
gültigen Einzelstapeln für nicht stapelbare Testitems gebaut; die Server-JAR
blieb dabei unverändert.

Die [gesammelten Nachweise](test-evidence/26.4-snapshot-10/README.md) enthalten
den vollständigen erfolgreichen Build-Log, komprimierte JUnit- und
Laufzeitprotokolle, Ergebnis-JSONs, Quell-/Artefaktprüfung und den Nachweis des
erhaltenen Ausgangsstands. Das Manifest enthält SHA-256 und Bytezahl jeder
erfassten Datei; `SHA256SUMS` nennt die startbare JAR.

## Prüfgrenzen

Die Laufzeitprüfung verwendet isolierte lokale Server, echte Regions-
besitzer und Protokollclients. Sie ersetzt keine Abnahme des produktiven Plugin-
Stacks MCC/MVE/TAB/LuckPerms und keinen Login mit einem echten Microsoft-Konto.
Client-Rendering und der clientseitige Mehrspielermenü-Hotfix werden nicht durch
einen Server-Smoke-Test geprüft.

Die [öffentlichen API-Anpassungen](api/snapshot-26-4.md) und der
[Changelog](builds/26.4/0.0.4.md) gehören zu diesem Stand. Der bisherige
Snapshot-8-Build und 437 historische Dokumentationsdateien bleiben erhalten.
Es wurden kein Root-Commit, Push, Release oder Produktivstart ausgeführt.
