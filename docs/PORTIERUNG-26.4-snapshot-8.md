# Portierung auf Minecraft 26.4 Snapshot 8

Stand: 11.11.2026. Die lokale Portierung und die folgende automatisierte
Abnahme sind abgeschlossen. Arbeitsbranch `ver/26.4.x` mit
Tessera `003-alpha`, Plugin-API `26.4` und Java 25. Ausgangspunkt ist der
vollständige, saubere lokale Snapshot-7-Stand bei
`6725a9ca6d9717dd3988023a67a9e54fa7acc06d`, einschließlich der danach gegenüber
dem historischen Snapshot-7-Bericht hinzugekommenen Schlaf-, Tracking-,
Whitelist- und Verbindungs-Korrekturen.

## Gepinnte Quellen

- Mojang [26.4 Snapshot 8](https://www.minecraft.net/en-us/article/minecraft-26-4-snapshot-8),
  veröffentlicht am 10.11.2026; offizielles
  [Versionsmanifest](https://piston-meta.mojang.com/v1/packages/46f6dc6a5cefe084af0ce2ecf7f433c1222d4dd1/26.4-snapshot-8.json).
  Server: 63.590.880 Bytes, SHA-1
  `5c4d729eca710d0a83b2d54a2cc94216b568385c`, SHA-256
  `21d08c8496fa727fe434e861090e6c7d83ad9f6b0bf5b1c7183556c51f6d4c97`.
- Paper `dev/26.4` bei
  [`806b0db07c2c625f80cf47a1f6cab4d1735d1b8e`](https://github.com/PaperMC/Paper/commit/806b0db07c2c625f80cf47a1f6cab4d1735d1b8e)
  zielt beim Abgleich weiterhin auf Snapshot 5. `paperRef` bleibt
  Import-Provenienz; es wurde kein offizieller Paper-Snapshot-8-Port importiert.
- Mache `snapshot/26.4-snapshot-8` bei
  [`d7a39d8078f26e001bdf7c20083842ddf8ef6ff5`](https://github.com/PaperMC/mache/commit/d7a39d8078f26e001bdf7c20083842ddf8ef6ff5).
  [Upstream-CI 42841013015](https://github.com/PaperMC/mache/actions/runs/42841013015)
  scheitert an der Patch-Anwendung; Build und Deploy werden übersprungen.
  Die offizielle Snapshot-8-Modulkoordinate liefert beim Abgleich HTTP 404.

Deshalb enthält [Sinopias Build-Basis](../sinopia/build-data/mache/README.md)
den lokalen Compiler-Fork
`dev.tessera.mache:mache:26.4-snapshot-8+build.tessera.1` mit Lizenz,
vollständigem Quell-Diff, Reproduktionsanleitung und Gradle-Modulvarianten.
ZIP: 69.604 Bytes, SHA-256
`ba357e7224d35d803b81b0e36f360ec8b5bb24bef1f41fa00a78d43e1d9d344b`.
Seine 107 Compiler-Patches wurden angewendet und der vollständige Vanilla-
Quellbaum mit 5.135 Dateien kompiliert. Das ist keine PaperMC-Veröffentlichung.

| Bestandteil | Zielstand |
| --- | --- |
| Minecraft | `26.4-snapshot-8` / `26.4 Snapshot 8` |
| Tessera / Plugin-API / Kanal | `003-alpha` / `26.4` / `ALPHA` |
| Datenversion / Serie | `5128` / `main` |
| Protokoll | `1073742170` (`0x40000000 + 346`) |
| Ressourcenpaket / Datenpaket | `103.0` / `127.0` |
| Stable | `false` |
| Java / Gradle / Paperweight | `25.0.3` / `9.8.0` / `2.0.0-beta.24` |

## Technische Änderungen

- Die neue Mojang-Befehlsarchitektur mit `ParseContext`, Argument-Wrappern,
  kontextabhängiger Validierung und den neuen Parse-/Suggestion-Boxen ist
  übernommen. Paper verwendet weiterhin den lebenden Plugin-Befehlsbaum;
  eigene Parser, nachträgliche Registrierungen, Vorschläge und
  Bukkit-Berechtigungsprüfungen behalten ihre ursprüngliche Befehlsquelle.
- Die neuen nativen Einstiegspunkte führen durch Tesseras bestehende
  Regionsweiterleitung und Whitelist-Vorprüfung. Entity-/Blockargumente und
  signierbare Nachrichten werden auch hinter Argument-Wrappern erkannt.
  Datapack-Funktionsvalidierung bleibt im ursprünglichen Validierungskontext.
- Registry-Lookups, Compiler-Brücken, Terrain-Callbacks, Bewegung,
  Rückstoßübertragung und Datenfehlerprüfungen verwenden die neuen Signaturen.
  Restore weist weiterhin jeden gemeldeten Fehler zurück. Lokale
  Attribut-Sampler-Kopien erhalten Ebenenindizes und unabhängige deaktivierte
  Ebenen. Die Tooltip-Migration normalisiert versteckte Animations-Einträge
  vor Mojangs neuer Expansion und erzeugt dadurch keine Duplikate.
- Entity-Positionspakete übertragen die Kopfrotation als vollständigen Float.
  Das Spieler-Positionspaket behält sein eigenes Format. Die Protokollclients
  verwenden die tatsächlichen Paket-IDs sowie Login- und Kompressionsbestätigung.
- Das tatsächliche Register ergänzt `minecraft:entity.frostbite.throw`; beide
  neuen Ambient-Ice-Blocktags sind öffentlich abgebildet. Alle Untoten sind in
  den Standarddaten gegen Einfrieren immun. Cold-Cubes haben keinen Auftrieb
  und verändern nur Quellwasser. Die bestehenden Callback-/Besitzerprüfungen
  bleiben erhalten. Die übrigen nativen Snapshot-8-Korrekturen kommen aus der
  neuen Mojang-Basis. API-Verträge: [Snapshot-Artikel](api/snapshot-26-4.md).

## Dauerhafte Patchkette

Alle bisherigen Feature-Patches sind erhalten und einzeln über Betreff und
Hash zugeordnet. Normale API-/Adapterquellen liegen kanonisch in `sinopia/`;
native Änderungen und Tessera-Erweiterungen in ihren vorgesehenen Patchschichten.

| Schicht | Lokaler Snapshot 7 | Snapshot 8 |
| --- | ---: | ---: |
| Sinopia Minecraft-Features | 50 | 51 |
| Tessera API-Features | 15 | 15 |
| Tessera Server-Features | 73 | 74 |
| Tessera Minecraft-Features | 79 | 80 |

Hinzu kommen 939 Sinopia- und zwei Tessera-Minecraft-Dateipatches. Kein
bisheriger Dateipatch ist entfallen. Die Sinopia-Capture-Schutzprüfungen bleiben
aktiv; der bearbeitbare Arbeitsbereich ist nach den späteren kanonischen
Adapteränderungen veraltet und darf ohne erneute Vorbereitung nicht übernommen
werden. Historische Snapshot-5-/Snapshot-7-Berichte bleiben unverändert.

## Build und automatisierte Prüfungen

Der [vollständige Root-Build](test-evidence/26.4-snapshot-8/buildTessera.log)
mit erneuter Patch-Anwendung, Tests, Javadoc, Checkstyle, Bad-Calls-Prüfungen
und Testplugin besteht mit JDK 25.0.3. Die
[Nachweissammlung](test-evidence/26.4-snapshot-8/manifest.json) enthält
11.123 bestandene JUnit-Fälle und 89 vorhandene
Skip-Markierungen; keine neue Snapshot-8-Regression ist übersprungen.

| Modul | Fälle | Bestanden | Übersprungen | Fehler |
| --- | ---: | ---: | ---: | ---: |
| folia-api | 529 | 527 | 2 | 0 |
| folia-server | 10680 | 10593 | 87 | 0 |
| paper-checkstyle | 3 | 3 | 0 | 0 |

Die 17 neuen Fälle prüfen Befehlsargumente und Serialisierung einschließlich
Validierungskontext, Leser ohne Ausführungsquelle, Plugin-Vorschlägen und
Berechtigungen; volle Kopfrotation im Paket-Codec; neue Register/Tags und
Cold-Archetyp; signierbare Wrapper; unabhängige Attribut-Kopien. Bestehende
Bewegungs-, Callback-, Tracking-, Restore- und Befehlsregressionen bestehen
weiter. Kein Test wurde für diesen Port abgeschaltet oder abgeschwächt.

- [16 vollständige API-Beispiele](test-evidence/26.4-snapshot-8/api-examples.log)
  kompilieren gegen die tatsächlich gepatchte API.
- [25 Build-/Capture-Schutzprüfungen](test-evidence/26.4-snapshot-8/buildsupport-selftest.log)
  sowie [60 Validator-/Protokollclient-Unit-Tests](test-evidence/26.4-snapshot-8/validator-unit-tests.log)
  bestehen.
- Die [API-Dokumentation](test-evidence/26.4-snapshot-8/api-docs-validation.log)
  mit 24 Artikeln und der neue Changelog `0.0.3` bestehen ihre Prüfungen.
  Die vollständige historische Changelog-Prüfung meldet bereits im gesicherten
  Ausgangsstand den fehlenden Abschnitt „Änderungen am Unterbau“ in `0.0.2.md`.
  Dieser [nachgewiesene Bestandsfehler](test-evidence/26.4-snapshot-8/changelog-baseline.json)
  bleibt unverändert; die Gesamtprüfung wird nicht als bestanden ausgewiesen.

## Native Abnahme

Alle 13 Laufzeitgruppen und die zusätzliche Weltgenerierungs-Startprüfung
verwenden dieselbe unveränderte finale JAR, ohne Diagnose-Agent oder
Klassenersatz. Ausschließlich neu angelegte, lokal gebundene Testfixtures
unter `build/` wurden verwendet.

| Gruppe | Geprüfter Bereich | Ergebnis |
| --- | --- | --- |
| october | Snapshot-Metadaten, Inhalte, Cold-Cube-Callbacks und Protokollclients | bestanden |
| debug | Debug-Befehle und Regionsbesitzer | bestanden |
| alliance | Native Alliance-/Schadensabfragen | bestanden |
| pregen | Pregeneration, Freeze, Checkpoints, Fehlerpfade und Neustart | bestanden |
| snapshot | Welt-Snapshots mit Clients, NBT und gemeinsamen Level-Daten | bestanden |
| navigation | Regionssichere Navigation | bestanden |
| restore | Native Player-Restore-Transaktionen und Fehlerbehandlung | bestanden |
| spark | Native Profiling-Pfade und Regionsmetadaten | bestanden |
| flight | Endportal-Flugzustand | bestanden |
| portal | Endportal-Duplikationsschutz | bestanden |
| data | NBT-/Storage-Befehle einschließlich echter RCON-Sockets und Neustart | bestanden |
| whitelist | Nicht blockierende Profilauflösung und Whitelist-Befehle | bestanden |
| disconnect | Keepalive und Verbindungs-Lifecycle | bestanden |
| worldgen-startup | Fehlende Weltgenerierungsdaten wiederherstellen, beschädigte unverändert zurückweisen | bestanden |

Die [Matrix](test-evidence/26.4-snapshot-8/native-matrix.json), ihre Ergebnis-
JSONs und komprimierten Runner-Logs liegen in derselben Nachweissammlung.
Die [Weltgenerierungsprüfung](test-evidence/26.4-snapshot-8/native-worldgen.json)
verwendet eine Weltkopie aus der bestandenen Snapshot-8-Inhaltsprüfung. Sie erhält bei
beschädigten Daten die Originaldatei und prüft den expliziten Startabbruch.

## Artefakt und Erhaltung

Lokale Datei: `build/libs/tessera-server-26.4-snapshot-8.build.003-alpha.jar` (57.105.070 Bytes).
SHA-256:

```text
23ac9e62f5096f353a03241e54033366c053d63643aa46106d01204668a98842
```

[Archivprüfung](test-evidence/26.4-snapshot-8/artifact-verification.json) und
Laufzeitmarker bestätigen die oben genannten Versions-, Protokoll- und
Paketwerte sowie den gepinnten Mojang-Download. Die
[Quellprüfung](test-evidence/26.4-snapshot-8/build-source-verification.json)
bestätigt identische effektive Source-/Build-Daten zwischen dem vollständigen
Build und dem abschließenden kanonischen Snapshot; ausschließlich dessen
roher Fingerprint-Marker änderte sich durch LF-Normalisierung.

Die [Feature-Zuordnung](test-evidence/26.4-snapshot-8/patch-mapping.json) enthält
alle ursprünglichen Patches mit ihren finalen Hashes. Die
[Erhaltungsprüfung](test-evidence/26.4-snapshot-8/preservation.json) bestätigt
alle 5.422 Ausgangsdateien,
372 unveränderte historische
Dokumentationsdateien sowie den ursprünglichen lokalen Snapshot-7-Build mit
SHA-256 `96dd3e5aaa6748ff9abf3518c88fd4074d7f522666ab4e3ebd881ad0f5046de5`. Dieser spätere lokale Build ist
nicht mit dem JAR-Hash des historischen Snapshot-7-Berichts zu verwechseln.

Nach Sicherung des automatischen Export-Index wurden ausschließlich dessen
54 Patch-Einträge auf die ursprünglich leere
Staging-Auswahl zurückgesetzt. Alle portierten Arbeitsdateien blieben erhalten
([Nachweis](test-evidence/26.4-snapshot-8/staging-preservation.json)).
Root-HEAD und Branch sind unverändert; generierte Quellen bleiben außerhalb
der versionierten Root-Quellen. Die ursprünglichen Root-Logs sind erhalten.
Es wurde kein Root-Commit, Push, Release oder produktiver Serverwechsel
durchgeführt.

Dies ist ein lokaler Alpha-Port mit eigenem Mache-Compiler-Fork. Der vollständige
MCC/MVE/TAB/LuckPerms-Stack bleibt eine separate Integrationsabnahme.
Automatisierte Tests ersetzen keine Prüfung der eigenen Plugins und Welten
auf einer Kopie vor dem produktiven Snapshot-Wechsel.
