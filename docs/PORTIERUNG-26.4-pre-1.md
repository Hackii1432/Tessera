# Tessera auf Minecraft 26.4 Pre-Release 1

Tessera `005-alpha` baut auf dem lokal geprüften Snapshot-10-Arbeitsstand von
`ver/26.4.x` auf. Die Ausgangs-JAR ist im
[Snapshot-10-Prüfstand](test-evidence/26.4-snapshot-10/README.md) dokumentiert.

| Bestandteil | Version |
| --- | --- |
| Minecraft | `26.4-pre-1` |
| Datenversion | `5131/main` |
| Protokoll | `1073742173` |
| Datapacks / Ressourcenpakete | `128.1` / `104.0` |
| Plugin-Metadaten / Java | `26.4` / `25` |

Mojang veröffentlichte die Version am 24. November 2026. Das
[Versionsmanifest](https://piston-meta.mojang.com/v1/packages/b7d892d55548ef421d5f9b846a27462eff4ae749/26.4-pre-1.json)
weist für den Vanilla-Server 64.146.748 Bytes und SHA-1
`7ade6b7bb19a6ffbc3185c9227ab1871bf17e00e` aus. Die geprüfte Datei hat
SHA-256 `e82d51679154e4e5ea5e26a0bde7a44156f3329d3f08cae2e2d595f955a4715f`.
Die offiziellen [Release-Notes](https://www.minecraft.net/en-us/article/minecraft-26-4-pre-release-1)
beschreiben unter anderem die Korrekturen für Item-Interaktionen, Dispenser,
Schildblockierung und die Dichtefunktion `upscale`.

Der Build verwendet `io.papermc:mache:26.4-pre-1+build.1` von
[PaperMC/Mache](https://github.com/PaperMC/mache/commit/7ed6689b1566821be390586903fb5c52264b379b).
Das veröffentlichte ZIP hat SHA-256
`ef3e9e4d8daac419973feb8d082e0d18aab704ff12af9e933da685dd83caa9c5`.
Alle 106 Compiler-Patches lassen sich anwenden. Die
[Mache-Anpassung für Snapshot 10](../sinopia/build-data/mache/snapshot-10/README.md)
bleibt im historischen Prüfstand dokumentiert. Paper `dev/26.4` zeigte beim
Abgleich weiterhin auf Snapshot 5 bei
[`806b0db`](https://github.com/PaperMC/Paper/commit/806b0db07c2c625f80cf47a1f6cab4d1735d1b8e).
Die vorhandene lokale Sinopia-Basis trägt den Port.

Die optimierten Perlin-Routinen von Moonrise schreiben ihre Dichtepuffer in
derselben X/Z/Y-Reihenfolge wie die Vanilla-Routinen von Pre-Release 1. Die
Paritätstests vergleichen beide Varianten auch für unterschiedliche Weltkoordinaten,
Schrittweiten und parallele Abfragen.

Die Admin-Rückmeldung verwendet die Gamerules der Befehlswelt. Wenn der Server
selbst eine Meldung erzeugt, etwa beim Abschluss eines Tick-Sprints, gelten die
Regeln der Oberwelt. Dadurch funktionieren Befehle mit Admin-Rückmeldung wie
`/stop` und `/tick freeze` weiterhin mit den weltbezogenen Gamerules.

Die [API-Referenz](api/snapshot-26-4.md#änderungen-in-pre-release-1)
beschreibt die Anbindung der neuen Tooltip-Option. Der
[Changelog](builds/26.4/0.0.5.md) führt die Änderungen dieser Version auf.

## Laufzeitprüfung

Eine Kopie der geprüften Snapshot-10-Welt startete mit Pre-Release 1 und
aktualisierte die gespeicherte Datenversion von `5130` auf `5131`. Der
Prüfsummenvergleich aller Dateien der ursprünglichen Testwelt war erfolgreich.
In der Serverkonsole liefen `say`, ein Tick-Sprint mit Abschlussmeldung und
`stop` durch. Der Prozess endete nach dem Speichern aller Welten mit Code `0`.

Der Server erzeugte auf einer weiteren Kopie fehlende Weltgenerierungsdaten aus
`server.properties`. Bei einer absichtlich beschädigten Datei brach er den
Weltstart ab und bewahrte die Datei zur Diagnose auf.

Die Laufzeittests verwendeten lokale Offline-Instanzen, Test-Plugins und
simulierte Protokoll-Clients. Der Portaltest verwendet eine Welt ohne generierte
Strukturen. Beim ersten Durchlauf hatte der Aufbau einer Ankunftsplattform in
einer Endstadt reguläre Purpur-Drops ausgelöst und dadurch die Item-Zählung des
Tests beeinflusst.

Alle 14 Laufzeitszenarien bestanden, darunter Join und Disconnect, Whitelist,
`/data`, Chunk-Vorgenerierung, Welt-Snapshots und Wiederherstellung, Portale,
Navigation und spark. Der Pre-Release-Durchlauf absolvierte 26 Gameplay- und
Datapack-Prüfungen und bestätigte die Ablehnung eines Konsolenbefehls während
des Starts.

## Automatisierte Prüfungen

Die Gradle-Tests meldeten 11.134 bestandene Tests und 89 bereits in Snapshot 10
übersprungene Tests. Die sechs Konsolen- und Rückmeldungstests, neun Perlin- und
Puffertests sowie 16 Schildplatzierungstests liefen vollständig durch. Dazu
kamen 60 JavaScript-Tests, 25 Selbsttests der lokalen Build-Unterstützung und
18 kompilierte API-Beispiele.

Die 24 API-Dokumentationsseiten und der Changelog `0.0.5` bestanden ihre
Validierung. Die projektweite Changelog-Prüfung meldet weiterhin den fehlenden
Abschnitt `Änderungen am Unterbau` im historischen
[Changelog `0.0.2`](builds/26.4/0.0.2.md).

## Server-JAR

Der reguläre Gradle-Build mit `buildTessera` endete erfolgreich. Der Abgleich
mit der für die Laufzeittests verwendeten JAR bestätigte identische Klassen,
Ressourcen und Bibliotheken. Die interne Buildzeit und die daraus folgenden
Paket-Prüfsummen unterschieden sich. Die bytegenau geprüfte JAR liegt unter
`build/libs/tessera-server-26.4-pre-1.build.005-alpha.jar` und benötigt Java 25.

SHA-256 `a40ec4c1ff556311efe1b00937b8ac900e1cfc34fb04c063ccf4d221bf34ce84`

Die [Testergebnisse](test-evidence/26.4-pre-1/manifest.json) enthalten die
Prüfsumme, die Build-Version, die Testzahlen und die lokalen Ergebnisdateien.
