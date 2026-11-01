# Build 024 – regionsichere native Debugdaten

Stand: 01.11.2026. Tessera `26.3-024-beta`, Minecraft/API `26.3`, Java 25.

## Quellbasis und Umfang

Ausgangscommit auf `ver/26.3.x`:
`7f52925f40d25b35750ea54f7404084979ae6a13`.
Die Korrektur benötigt die zusätzlichen versionierten Patchdateien,
Testhelfer und Arbeitsbaumänderungen dieses Auftrags. Der Ausgangscommit
allein enthält den Fix nicht. Kein automatischer Commit oder Push im
Tessera-Hauptrepository.

Build 024 behebt die gemeinsame Debug-Subscriber-Map und die damit verbundenen
weltweiten Synchronizer. Es werden keine unabhängigen Paper-Änderungen
übernommen. Sinopia, Minecraft/API 26.3, Java 25 und Kanal beta bleiben erhalten.
MCC-/MVE-Produktcode und produktive Welten werden nicht verändert.

## Ursache und Besitzergrenzen

Vorher konnte jede Region dieselbe `ServerDebugSubscribers`-Map leeren,
befüllen und gleichzeitig darüber iterieren. Eine `ConcurrentHashMap` allein
wäre unzureichend: Die enthaltenen Spielerlisten, weltweiten Debug-Caches,
Quellgetter und gespeicherten Entity-Referenzen benötigen ebenfalls klare
Besitzergrenzen.

Spieler veröffentlichen deshalb auf ihrem Besitzer unveränderliche
Abonnementmengen. Ein Global-Tick erstellt daraus eine unveränderliche
serverweite Empfängerübersicht. Der Global-Thread liest weder fremde
Spielerwelten noch deren lebende Debug-Abonnements. UUID und native
Instanzidentität verhindern, dass eine alte Respawn-/Restore-Instanz eine
neuere Veröffentlichung überschreibt oder beibehält. Wiederverwendete
numerische Entity-IDs werden nicht als Instanzidentität verwendet.

Jede `RegionizedWorldData` besitzt einen eigenen Synchronizer-Zustand.
Chunk-, Blockentity-, Entity-, POI- und Dorfquellen werden ausschließlich bei
passender Zuständigkeit ausgewertet. Der Welt-Synchronizer ist nur noch ein
besitzerprüfender Verteiler. Fremde, ungeladene oder nicht zugeordnete optionale
Benachrichtigungen bleiben ohne Weltzugriff; es gibt keine synchrone Übergabe
an eine andere Region und keine zusätzlichen Chunk-Tickets.

Beim Aufwachen werden nur die geladenen Chunks und Entities des Besitzers
besucht. Der in Folia ausdrücklich gesperrte weltweite Tracking-Iterator
wird nicht verwendet. Split und Merge verwerfen Caches unter dem
Regionizer-Lock ohne lebende Weltzugriffe; der neue Besitzer baut seine
Quellen wieder lokal auf. Quellen werden vor und nach ihrer Auswertung
revalidiert. Unveränderliche Schlüssel-/Wert-Snapshots verhindern auch, dass
ein Getter seine eigene ersetzte Quelle nachträglich als aktuell ausgibt.

Lokale Empfänger werden zusätzlich anhand ihrer nativen Spielerinstanz
erkannt. Abonnementwechsel und Instanzersatz übertragen anfängliche Werte
erneut. Leere Werte werden ausdrücklich gesendet, statt alte Clientdaten
wegen eines ersten Nullwerts stehen zu lassen.

## Asynchroner Paketversand und optionale Fehler

Native Debugwerte können veränderliche Listen, Bounding Boxes und gemeinsam
genutzte Wegfindungsdaten enthalten. Der Besitzer serialisiert ihren
tatsächlichen Drahtwert und übernimmt einen unabhängigen, dekodierten
Paket-Snapshot. Netty liest danach nicht die ursprünglichen KI-Listen oder
Wegknoten. Wiederverwendete veränderliche Nachbarupdate-Positionen werden
ebenfalls festgehalten. Gleiche Drahtwerte unterdrücken unnötige Wiederholungsupdates.

Eine fehlerhafte optionale Quelle oder ihr Codec beendet keinen Gameplay-Tick.
Der Synchronizer verwirft den alten Wert und kann einen späteren gültigen
Wert erneut liefern. Die Diagnose wird serverweit auf höchstens eine
Meldung pro 30 Sekunden begrenzt. VM-Fehler werden nicht pauschal verschluckt.

KI-Erinnerungen können fremde Entities behalten. Deren lebende Namen und
Weltzustände werden für Debugbeschreibungen nicht gelesen; stattdessen gilt
die UUID-basierte Vanilla-Debugbezeichnung. Lokale Namen bleiben erhalten.
Raid-Debugquellen prüfen ihren Besitzer vor der weiteren Zentrumsauswertung;
Dorf-Nachbarschaftsabfragen prüfen jeden Abschnitt vor dem POI-Zugriff.

Die Client-Tickzeitgrafik erhält Tick-, Task-, Gesamt- und Idle-Zeiten des
tatsächlichen besitzenden Regions-Schedulers. Sie ist keine globale
Summenmessung. Bestehende OP-Prüfungen bleiben aktiv. Verbindungspflege und
Debug-Anfragen laufen bei Tick-Freeze weiter, ohne Gameplay freizugeben.
Ohne aktive Debug-Abonnements werden die Quellgetter nicht gepollt und ihre
zusätzlichen Paket-Snapshots nicht erzeugt.

## Dauerhafte Patchsicherung

- [Minecraft 0072](../folia-server/minecraft-patches/features/0072-Region-own-native-debug-sources-and-publish-immutabl.patch)
  sichert die nativen Korrekturen in zehn Quelldateien.
- [Server 0065](../folia-server/paper-patches/features/0065-Test-region-owned-debug-subscriptions-sources-and-li.patch)
  sichert die neuen Debug-/Ownership-Regressionstests.
- Die versionierten Helfer unter `smoke-tests/debug-ownership` und
  `test-plugin` üben die echten nativen Paket-, Regions- und Quellpfade aus.

Der Rebuild exportiert insgesamt 72 Minecraft- und 65 Server-Feature-Patches.
Nur generierte Arbeitsquellen aufzubewahren reicht nicht. Der bestehende
Buildworkflow verwendet die dauerhaften Patches erneut:

```powershell
.\gradlew.bat buildTessera --console=plain --max-workers=2 --no-parallel
```

## Öffentliche Auswirkungen

Es gibt keine neue öffentliche Plugin-API, keine neue Capability und keine
Aufweichung bestehender Ownership-Prüfungen. Die internen NMS-Debugklassen
sind keine stabilen Plugin-Schnittstellen. Die
[API-Dokumentation](api/region-tps.md#native-client-debugdaten) trennt diese
nativen Clientdaten von der öffentlichen Region-TPS-API und der
serverweiten `/tps`-Kapazitätsanzeige.

## Java-Tests und vollständiger Build

Der [abschließende gezielte Lauf](test-evidence/26.3-024/targeted-tests.log)
besteht in **3 min 39 s** mit **105 Fällen**, ohne Fehler oder Skips:
26 neue Debug-/Ownership-Prüfungen, die 19 bisherigen Allianzprüfungen und
alle 60 Wolf-Besitzer-Kampfprüfungen. Die
[JUnit-Dateien](test-evidence/26.3-024/targeted/) sichern die Ergebnisse.
Im selben Lauf kompilieren alle **15 vollständigen API-Java-Beispiele**.

Die neuen Fälle prüfen unter anderem konkurrierende Veröffentlichungen und
unveränderliche Snapshots, falsche Regions-/Weltkontexte, lokale Initialwerte,
Abmelden/Wiederanmelden und native Spielerersatzgenerationen. Weitere Fälle
prüfen fremde und entfernte Quellen, reentrantes Entfernen/Ersetzen,
POI-Grenzen, Raid-Besitz, fremde KI-Erinnerungen, Tickzeitdimensionen sowie
unabhängige Listen-, Bounding-Box-, Wegknoten- und Nachbarupdate-Paketwerte.
Ein ungültiger optionaler Codec muss leeren und sich erholen können.

Ein neuer Testfixture-Vorlauf scheiterte an verschachteltem Mockito-Stubbing
eines UUID-Getters. Die UUID wird nun vor dem Stubbing erfasst; die
Ownership-/Instanzwechsel-Assertions bleiben unverändert.

Der [finale vollständige `buildTessera`](test-evidence/26.3-024/buildTessera.log)
besteht nach erneuter Anwendung aller Patchschichten in **9 min 15 s**,
einschließlich Javadoc, Checkstyle und Bad-Call-Prüfungen. Gradles reguläre
Cache-Nutzung ist im Log ausgewiesen.

| Modul | Fälle | Bestanden | Übersprungen | Failures / Errors |
| --- | ---: | ---: | ---: | ---: |
| Server | 10.479 | 10.392 | 87 | 0 / 0 |
| API | 529 | 527 | 2 | 0 / 0 |
| Checkstyle | 3 | 3 | 0 | 0 / 0 |
| Gesamt | **11.011** | **10.922** | **89** | **0 / 0** |

Zusätzlich bestehen 57 Tests der Dokumentationsvalidatoren. Die API-Referenz
enthält 23 Artikel mit 75 geprüften lokalen Links. Frontmatter und Links des
neuen Changelogs und dieses Berichts werden separat geprüft; historische
Changelogs werden in diesem Auftrag nicht umgeschrieben.

## Native Debug-Abnahme auf der finalen JAR

Der [Debug-Lauf](test-evidence/26.3-024/native-debug.json) besteht mit
**41 protokollierten Einzelprüfungen** auf der unten angegebenen JAR.
Wiederholte Scene-/Transferprüfungen sind nicht ebenso viele verschiedene
Spielszenarien. Der [Laufzeitlog](test-evidence/26.3-024/native-debug.log)
belegt den regulären Stop mit Exit 0.

- Drei verbundene Protokollclients: zwei OPs und ein unberechtigter Gast.
  Drei Logins, null Kicks und genau ein absichtlich ausgelöster normaler
  Disconnect von `DebugBeta`. Die beiden anderen Clients bleiben bis PASS
  verbunden; keine künstlichen Reconnects.
- Zwei echte Regionsbesitzer mit 128 Chunks Abstand. 127 ausschließlich in
  der Testwelt auf ihren Besitzern hinzugefügte und wieder entfernte
  Brücken-Tickets erzwingen einen tatsächlichen Merge und anschließenden
  Split. Ein Spielerteleport allein wird nicht als Regions-Merge gewertet.
- Native Chunk-/Blockentity-/Entity-Quellen, ein lebender Wegfinder,
  KI-Erinnerungen an einen fremden Spieler und normale Debug-Anfragen über
  das Minecraft-Protokoll. Der kontrolliert registrierte Quellgetter wird
  im regulären Regions-Tick ausgewertet; fremde und entfernte Getter bleiben
  bei null Auswertungen.
- Tick-Freeze lässt Debug- und Verbindungsarbeit weiterlaufen, während der
  Tickzähler eines vorher normal tickenden Cow-Sentinels unverändert bleibt.
- Abmelden/Wiederanmelden von Abonnements, OP-Entzug/-Rückgabe, echte
  Regions-/Dimensionswechsel, Neuaufbau des lokalen Debugzustands und
  Bereinigung nach dem normalen Disconnect bestehen.
- **49.483 empfangene Debugpakete** mit zusammen 590.103 Payload-Bytes:
  Chunk-, Block-, Entity-, Ereignis- und Tickzeit-Pakete sind nachgewiesen.
  Der Gast erhält keine Debugpakete. Die JSON-Datei behält exakte,
  nicht gesampelte Zähler pro Spieler/Phase/Pakettyp und alle
  Verbindungsereignisse statt zehntausender identischer Metadatenzeilen.

Keine `ConcurrentModificationException`, Cross-Region-Ausnahme, nicht
unterstützte Tracking-Operation oder Fehlerdiagnose eines nativen
Quell-Snapshots im bestandenen Lauf. Die Windows-Testumgebung meldet beim
Boot eine bestehende OSHI-/Perflib-Diagnose zu fehlenden englischen
Performance-Countern; sie ist kein Debug-/Regionsfehler und kein
fehlgeschlagener Test.

## Bestehende Mob- und Besitzerpfade

Der unveränderte [Mob-/Besitzerlauf](test-evidence/26.3-024/native-alliance.json)
besteht auf derselben finalen JAR mit **171 Einzelprüfungen**, zwei Logins,
null Kicks und null Disconnects bis PASS; regulärer Stop mit Exit 0.
Der [Laufzeitlog](test-evidence/26.3-024/native-alliance.log) gehört zu dieser
Prüfung. Er erhält die bestehenden Prüfungen aus Build 023:

- Native Warden-/ElderGuardian-Auren in getrennten Regionen.
- Besitzer-UUIDs und Rückkehr gezähmter Tiere über Regions-/Dimensionswechsel.
- Vex-/Evoker-Besitzer, gespeicherte Warden-/Creaking-/Vergeltungsziele und
  lokale sowie entfernte Fangs-Besitzer.
- Lokaler Sweep-/Keulenschaden und Gruppenalarm sowie Callback-Vetos und
  das Entfernen beteiligter Entities während der Auswertung.

Auch hier sind wiederholte Callback-Prüfungen nicht ebenso viele unterschiedliche
Spielszenarien. Die Debug-Korrektur ersetzt oder schwächt diese Assertions nicht.

## Bestehender Online-Spieler-Restore

Der unveränderte [native Transaktionslauf](test-evidence/26.3-024/native-restore.json)
besteht ebenfalls auf derselben JAR; sein
[Log](test-evidence/26.3-024/native-restore.log) endet mit Exit 0 und bestätigtem
öffentlichem Vertrag 1. Dies ist eine Regression des bestehenden Backends,
keine neue Restore-Implementierung in Build 024.

Beide Clients haben jeweils genau einen Login, null Kicks und null Disconnects.
`RestoreOne` erhält 34, `RestoreTwo` 37 bestätigte Transfers, beide acht
Statistik-Resets und zwölf Advancement-Resets. Zwei öffentliche
Prepare-/Apply-/Complete-Zyklen mit erneutem Save, ein tatsächlich publizierter
Rollback, Transfer-Veto, frischer Fallback-Spieler, Drain/Cancellation und
idempotente Completion bestehen. Reale Statistik-Flush- und Windows-
Dateifreigabefehler werden explizit abgefangen und durch Rollback/Completion
abgeschlossen. Tote und schlafende verbundene Spieler sowie vorbereitete
Desert-/Nether-Generatorbindungen bleiben korrekt; der abschließende
Runtime-Snapshot funktioniert ohne Reconnect.

## Nachweisgrenzen

Alle nativen Läufe verwenden Java 25, eigene freie Loopback-Ports und frisch
angelegte, markierte Testwelten. Produktionswelten und vorhandene Saves wurden
nicht als Fixtures benutzt. Die
[maschinenlesbare Zusammenfassung](test-evidence/26.3-024/build-summary.json)
enthält Modulzahlen, Patchhashes und die Ergebnisse aller drei Läufe auf
demselben JAR-Hash.

Die Protokollclients rendern keine Vanilla-Oberfläche. Eine manuelle visuelle
Prüfung der F3-Debuganzeige und ein Lasttest mit der vollständigen SMP-
Spielerzahl wurden nicht durchgeführt. Das Netzwerkprofil einer WAN-
Verbindung wird hiermit nicht bewertet. Der vollständige MCC-/MVE-/TAB-/
LuckPerms-Stack wurde nicht erneut ausgeführt. Seine Produktdateien bleiben
unverändert; für diesen Fix wird kein neuer öffentlicher API-Vertrag benötigt.
Native Tests gelten nicht automatisch als Abnahme aller Fremdplugins.

Nach Sicherung der Ergebnisse wurden ausschließlich die fünf in diesem
Auftrag neu angelegten, auf Marker und Pfad geprüften Testserver-Verzeichnisse
entfernt: 987,28 MiB. Die Testskripte erzeugen diese Fixtures bei Bedarf neu;
JAR, Patchdateien, Prüflogs und Arbeitsnotizen bleiben erhalten. Alte
Nutzer-Testdaten und andere Notizen wurden nicht bereinigt.

## Artefakt und reproduzierbare Quelle

- Ausführbare Datei: `build/libs/tessera-server-26.3.build.024-beta.jar`.
- Größe: **56.736.332 Bytes**.
- SHA-256: `e5957f86a0238f1d74d2f6edb35b2239c79b60451d10b6bb0fc9849697ae84be`.
- Native Patchprojektion: `8c84280996f408c07ecd5f999a9faa801b7647c2`.
- Server-Patchprojektion: `2d3a51677ff5a8fea538cd09a710d096f3ab8619`.
- API-Patchprojektion: `85fb7dad2cba96e9c48096cfea2e5a211ecc791b`.

Die Projektionscommits entstehen durch den regulären Patchworkflow und
ersetzen keinen Tessera-Rootcommit. Für dieselbe Quelle sind der oben
genannte Ausgangscommit und die versionierten Änderungen dieses Auftrags
erforderlich. Es wurde kein Rootcommit oder Push erstellt.

[Changelog](builds/26.3/0.0.24.md)
