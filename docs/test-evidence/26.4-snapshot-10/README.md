# Prüfstand: Minecraft 26.4 Snapshot 10

Abgeschlossene automatisierte Abnahme vom 18. November 2026 für Tessera
`004-alpha`, einschließlich der Änderungen aus Snapshot 9. Ausgangscommit:
`b8e9a42cede9c406612c79db54ed31d567347080`, Branch `ver/26.4.x`.

Artefakt: `build/libs/tessera-server-26.4-snapshot-10.build.004-alpha.jar`,
56.847.801 Bytes, SHA-256:

```text
6d344bbd63bf24f7bf57045e16bc98e5f7a8fcb4dd2f9790bfa574d9c10731c9
```

- Vollständiger Build mit Patchanwendung, Kompilierung, JUnit, Checkstyle,
  Scan auf verbotene Aufrufe und startbarer Paperclip-JAR: erfolgreich.
- JUnit: 11.131 bestanden, 89 unveränderte bestehende Skips, keine Fehler.
- 14 Laufzeitgruppen auf derselben JAR: bestanden; `snapshot10` enthält
  22 neue Prüfungen mit einem echten lokalen Protokollclient.
- Zusätzlich beide Startfälle mit fehlenden/beschädigten Weltgenerator-Daten:
  bestanden.
- 60 Node-Prüfungen, 25 Buildsupport-Prüfungen und 17 kompilierte API-Beispiele:
  bestanden.
- 24 API-Artikel und Changelog `0.0.4` samt Links: bestanden. Der globale
  Changelog-Validator meldet den unveränderten historischen Fehler in `0.0.2`.

[`manifest.json`](manifest.json) enthält die Prüfergebnisse sowie SHA-256 und
Größe der erfassten Nachweisdateien. `junit-*.xml.gz` und `native-*.log.gz`
sind gzip-komprimierte Originalprotokolle. `native-*.json` enthält die
Ergebnisse und JAR-Prüfsummen der einzelnen Läufe. Die ausführliche Einordnung
steht im [Portierungsbericht](../../PORTIERUNG-26.4-snapshot-10.md).

Die Server liefen in eigenen lokalen Testordnern ohne Diagnose-Agenten. Die
Prüfung authentifiziert kein echtes Microsoft-Konto und ersetzt keine Abnahme
des produktiven Plugin-Stacks. Client-Rendering ist nicht Teil dieser
Serverprüfung.
