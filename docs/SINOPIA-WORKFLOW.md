# Sinopia und Tessera – ein Repository

Sinopia ist die im Verzeichnis `sinopia/` versionierte Paper-abgeleitete Basis.
Tessera bleibt der darauf aufbauende regionsbasierte Server. Es gibt kein
Submodule, kein zweites zu klonendes Repository und keine notwendige separate
Paper-JAR-Veröffentlichung. Der Einstieg ist immer der Root-Gradle-Wrapper.

## Zentrale Befehle

Voraussetzungen: Git, Java/JDK 25 und die im Wrapper festgelegte Gradle-Version.
Build-Werkzeuge und Maven-Abhängigkeiten werden weiterhin benötigt; nur der
automatische Bezug der Paper-Git-Quellen entfällt.

`buildTessera` wendet die Patchschichten neu an. Eigene Änderungen in generierten
Tessera-Quellen deshalb vorher über die bisherigen Rebuild-Aufgaben in Patches
sichern – auch bereits dort lokal committete Feature-Änderungen. Zum reinen
Kompilieren/Testen eines bereits vorbereiteten, gerade bearbeiteten Arbeitsstands
ohne erneute Patch-Anwendung weiterhin `.\gradlew.bat test build` verwenden.

```powershell
# Lokale Sinopia-Basis -> alle Patches -> Tests -> Tessera-Paperclip
.\gradlew.bat buildTessera

# Nur alle Patchschichten vorbereiten (auch vor dem ersten IDE-Import sinnvoll)
.\gradlew.bat applyAllPatches

# Tests der neuen Build-/Git-Schutzmechanismen
.\gradlew.bat -p buildSrc selfTest
```

Auf Linux/macOS entsprechend `./gradlew` verwenden. Interne Modulnamen wie
`folia-server`, `paper-api` und die Paper-/Bukkit-Java-Pakete bleiben aus
Kompatibilitätsgründen erhalten. Sie bedeuten nicht mehrere separate Produkte.

Bei `Filename too long` unter Windows einen kurzen Checkout-Pfad verwenden oder
Git für lange Pfade konfigurieren. Für eine neue PowerShell-Sitzung ohne bereits
gesetzte `GIT_CONFIG_*`-Einträge genügt diese prozesslokale Einstellung vor dem
Gradle-Aufruf (sie verändert keine globale Git-Konfiguration):

```powershell
$env:GIT_CONFIG_COUNT = '1'
$env:GIT_CONFIG_KEY_0 = 'core.longpaths'
$env:GIT_CONFIG_VALUE_0 = 'true'
```

Das finale Artefakt liegt wie bisher unter `build/libs/tessera-server-*.jar`.
Ein fehlgeschlagener Build erzeugt keine Freigabe; vorhandene alte JARs in
diesem Verzeichnis sind kein Nachweis für einen erfolgreichen neuen Build.

### Gradle-Cache im Sinopia-Quellverzeichnis

Die Meldung `Generated/Git files must not be stored in sinopia: .gradle/...`
bedeutet, dass ein lokaler Gradle-Cache im versionierten Quellverzeichnis liegt.
Ein direkter Gradle-Aufruf in `sinopia/` kann diesen bereits anlegen, bevor
die dortige Schutzprüfung abbricht – auch bei `--dry-run`. Die Git-Ignore-Regel
verhindert das Einchecken, nicht die Prüfung beim Erstellen des Sinopia-Snapshots.

In diesem Fall laufende Gradle-Aufrufe für dieses Verzeichnis beenden und
ausschließlich `sinopia/.gradle/` aus dem Quellverzeichnis verschieben oder
entfernen. Keine Quellen, Patches oder `.git`-Verzeichnisse löschen. Anschließend
`buildTessera` im Tessera-Root ausführen. In IntelliJ das Root-Projekt verknüpfen,
nicht `sinopia/` als zusätzliches Gradle-Projekt importieren. Die Schutzprüfung
bleibt aktiv, damit Caches nicht in den versionierten Basis-Snapshot gelangen.

## Quellen und Arbeitskopien

| Ort | Bedeutung |
| --- | --- |
| `sinopia/` | Versionierte Basis einschließlich API, Servercode, Minecraft-Patches, Lizenzen |
| `folia-api/paper-patches/` | Bestehende Tessera-/Folia-API-Patches |
| `folia-server/paper-patches/` | Bestehende Implementierungs-Patches einschließlich Tessera-Branding |
| `folia-server/minecraft-patches/` | Bestehende Regions-/Gameplay-Patches auf Minecraft |
| `build/sinopia-snapshot/` | Automatisch erzeugter Git-Snapshot für Paperweight; nicht bearbeiten |
| `build/sinopia-workspace/` | Separater, generierter Arbeitsbereich zum Bearbeiten der Sinopia-Minecraft-Patches |
| `paper-api/`, `paper-server/`, `folia-server/src/minecraft/` | Generierte Tessera-Arbeitsquellen, nicht als vollständige Vanilla-Quellen einchecken |

Der Snapshot enthält auch noch nicht im Root-Git gestagte Änderungen an
`sinopia/`. Seine Revision wird aus dem Inhalt erzeugt. Ein gleichbleibender
Inhalt liefert dieselbe Git-Revision. Der technische Paperweight-Upstream
heißt intern weiterhin `paper`, wird aber aus diesem lokalen Snapshot gespeist.

Die zusätzliche [Sinopia-Backport-Sicherung](../upstream-patches/sinopia/README.md)
bewahrt Basisänderungen auch als Git-Patch auf. Die kanonischen Quellen bleiben
in `sinopia/`; diese Sicherung wird **nicht** als zweite Patchschicht im Build
angewendet. Sie nur auf ihrer dokumentierten, unveränderten Ausgangsbasis
benutzen, nicht erneut auf dem bereits integrierten Tessera-Stand.

Beim Übernehmen des Umbaus in Git gehören die neuen Ordner `sinopia/` und
`buildSrc/` sowie die Build-, Dokumentations- und Branding-Patchänderungen in
denselben Tessera-Commit. Die Arbeitskopien unter `build/`, Caches und
generierte Minecraft-Quellen bleiben dagegen außerhalb der Versionsverwaltung.

`paperRef` dokumentiert nur noch die Herkunft. Eine andere Hash-Zeichenfolge
allein lädt keine neue Basis herunter. Root- und Sinopia-`mcVersion` müssen
übereinstimmen; andernfalls bricht die Vorbereitung mit einer Diagnose ab.

## Sinopia bearbeiten

Normale API-/Serverquellen und Buildkonfigurationen direkt unter `sinopia/`
ändern. Diese Änderungen gehören dann zum selben Tessera-Commit wie die dazu
passenden Folia-/Tessera-Patches.

Für Änderungen an Minecraft:

```powershell
.\gradlew.bat applySinopiaPatches
```

Dieser Befehl erstellt einen eigenen generierten Arbeitsbereich. Bei bereits
vorhandenem, passendem Arbeitsbereich bleiben Änderungen erhalten. Die
Patch-Anwendung selbst nur auf einem sauberen Minecraft-Arbeitsstand starten;
sie ist kein Ersatz für das Sichern eigener Änderungen.

Bearbeitbare Minecraft-Dateien liegen anschließend unter
`build/sinopia-workspace/paper-server/src/minecraft/java`.
Papers bestehender Feature-/Dateipatch-Workflow gilt dort weiterhin: Änderungen
an bestehende Patches anheften beziehungsweise als eigene Git-Feature-Commits
anlegen. Die Anleitung steht in `sinopia/CONTRIBUTING.md`.

Zum Anheften einfacher Änderungen an bestehende Minecraft-Dateipatches steht
der Root-Befehl `.\gradlew.bat fixupSinopiaSourcePatches` bereit. Dieser führt
Papers `fixupSourcePatches` ausdrücklich im Sinopia-Arbeitsbereich aus, nicht
in Tesseras Minecraft-Patchschicht. Neue Feature-Commits benötigen diesen
Fixup-Schritt nicht.

Danach:

```powershell
# Minecraft-Änderungen im Sinopia-Arbeitsbereich zu Patches zurückführen
.\gradlew.bat rebuildSinopiaPatches

# Erst nach erfolgreichem Rebuild: Patches in die versionierte Basis übernehmen
.\gradlew.bat captureSinopiaPatches
```

Der Capture-Schritt exportiert ausschließlich `paper-server/patches/` und
`build-data/`. Normale Java-Dateien aus einem falschen Arbeitsbereich werden
nicht versehentlich übernommen. Generierter Minecraft-Quellcode wird niemals
exportiert. Ein Capture schreibt einen lokalen Kontroll-Commit nur im
generierten Arbeitsbereich, nicht in Tesseras Hauptrepository.

Die Sauberkeitsprüfung des Minecraft-Arbeitsrepositories berücksichtigt dessen
Git-Zeilenendenkonfiguration, damit reguläre Windows-CRLF-Checkouts erkannt
werden. Die erzeugten Sinopia-Snapshots verwenden weiterhin ihre festgelegte
Zeilenendenkonfiguration für reproduzierbare Revisionen.

Wenn sich `sinopia/` seit der Erstellung bzw. letzten Übernahme verändert hat,
wird die Übernahme verweigert. Die Änderungen müssen dann bewusst zusammengeführt
werden. Ein Arbeitsbereich auf einer anderen Basis wird ebenfalls nicht
automatisch zurückgesetzt: nach Sicherung/Übernahme beiseitelegen und neu
vorbereiten. Mehrere gleichzeitig laufende Snapshot-/Capture-Vorgänge werden
durch eine lokale Sperre abgefangen.

Patch-Anwendung und Rebuild für denselben Sinopia-Arbeitsbereich nicht aus
mehreren separaten Gradle-Prozessen gleichzeitig starten. Bei gemeinsamem
Aufruf in einem Prozess erzwingen die Root-Aufgaben die Reihenfolge
Anwendung -> Fixup (falls gewählt) -> Rebuild -> Übernahme.

## Tessera-Patches bearbeiten

Die vorhandenen API-, Implementierungs- und Minecraft-Patchserien bleiben
getrennt bestehen. Ihre bisherigen Rebuild-Aufgaben gelten weiterhin; Sinopia-
Minecraft-Änderungen gehören nicht in einen Tessera-Gameplay-Patch.

Nach Feature-Commits in den jeweiligen generierten Arbeitsrepositories können
die drei Tessera-Serien mit den expliziten Aufgaben neu geschrieben werden:

```powershell
.\gradlew.bat rebuildPaperApiFeaturePatches :folia-server:rebuildMinecraftFeaturePatches :folia-server:rebuildPaperServerFeaturePatches
```

Der kurze Name `rebuildPatches` ist im Tessera-Root mehrdeutig. Diese Befehle
ersetzen nicht das vorherige Sichern uncommitteter Änderungen als Feature-
beziehungsweise Dateipatches.

Bei Basisänderungen erst die Patch-Anwendbarkeit prüfen und dann die betroffenen
Tessera-Patches aktualisieren. Keine manuelle Bearbeitung der generierten
`build.gradle.kts` als alleinige Änderung: Änderungen dort müssen weiterhin in
die entsprechenden `.patch`-Dateien zurückgeführt werden.

## Künftige Upstream-Updates

1. Gewünschten Paper-Commit ausdrücklich auswählen und den Unterschied zum
   Herkunftsstand in `sinopia/BASELINE.md` prüfen.
2. Änderungen in `sinopia/` mit den dortigen Sinopia-Anpassungen zusammenführen;
   nicht den gesamten Ordner blind ersetzen.
3. Herkunftsangaben sowie Minecraft-/Mache-/Werkzeugversionen konsistent pflegen.
4. Sinopia-Patches und dann sämtliche Tessera-Patchschichten prüfen.
5. Vollständig bauen und Gameplay-, Regions- und Datenmigrationsregressionen
   auf separaten Testwelten ausführen.

Papers historische `oldPaperCommit`-Updatehilfe braucht eine passende Git-
Historie. Der lokale Snapshot besitzt diese Upstream-Historie nicht. Die
entsprechende Updatehilfe ist deshalb in der importierten Basis deaktiviert.
Das ist ausdrücklich KEINE Erklärung, dass die Minecraft-Portierung fertig ist.

## 26.3-Status

Die aktuelle Minecraft-Basis ist das Release `26.3` mit Mache
`26.3+build.1` und Tessera Build `019-beta`. Java 25 und die
Plugin-API-Version `26.3` bleiben erhalten. Seit der Paper-main-Integration
vom 25. September werden Gradle `9.8.0` und Paperweight `2.0.0-beta.24`
gemeinsam verwendet. Der Build erzeugt die ausführbare JAR unter
`build/libs/tessera-server-26.3.build.019-beta.jar`.
Der Beta-Kanal ersetzt keine Abnahme mit dem eigenen Plugin-Stack. Änderungen und
Prüfstand: [Build 019](builds/26.3/0.0.19.md) und
[Paper-/Moonrise-Integration mit nativer Abnahme](BUILD-26.3-019.md).
Build 017 ergänzt regionslokale Block-NBT-Änderungen, Entity-Abfragen und
atomaren CommandStorage. Die [Paper-Korrekturen aus Build 016](BUILD-26.3-016.md)
bleiben unverändert enthalten.
Die [Paper-Integration vom 6. Oktober](PAPER-INTEGRATION-2026-10-06.md)
ergänzt die lokale Basis selektiv; ein Wechsel von `paperRef` allein bleibt
kein Upstream-Update. Pregen und Endportal-Anpassungen aus den vorherigen Builds
bleiben erhalten.
Die [Integration vom 11. Oktober](PAPER-INTEGRATION-2026-10-11.md) ergänzt alle
folgenden fachlichen Änderungen bis `99867f8`, einschließlich beider Moonrise-
Synchronisierungen und öffentlicher APIs. Folia-Rezeptkataloge werden atomar
global publiziert; Spieler-Resets laufen auf den aktuellen Entity-Besitzern.
Die [Restore-Metadaten-Prüfung aus Build 012](BUILD-26.3-012.md) bleibt erhalten.
Die [Paper-Beta-Integration](PAPER-BETA-INTEGRATION-2026-09-28.md) bleibt der
historische Nachweis der unveränderten Basis aus Build 011.
**Build 010 implementiert den nativen Restore-Vertrag 1**
und wurde mit verbundenen Protokollclients auf eigenen Testservern geprüft.
Die gemeinsame MCC-/MVE-/TAB-/LuckPerms-Integration bleibt eine separate Folgeabnahme;
native Tests ersetzen weder diesen Plugin-Stack noch eine visuelle Vanilla-Client-Prüfung.
Die finalen Nachweise stehen im [Buildbericht](BUILD-26.3-010.md), die Verträge und
Prüfgrenzen im
[Restore-Status](mcc-player-restore-status.md). Die Wolfs-KI-Korrektur aus
[Build 009](builds/26.3/0.0.9.md) bleibt erhalten. Die Paper-main-Integration ist unter
[Build 008](builds/26.3/0.0.8.md), die TPS-Übersicht unter
[Build 007](builds/26.3/0.0.7.md) beschrieben. Die vorherigen Paper-Backports sind unter
[Build 006](builds/26.3/0.0.6.md) dokumentiert. Die Umstellung auf das Minecraft-Release
ist weiterhin unter [Build 005](builds/26.3/0.0.5.md) dokumentiert.

Die Sinopia-Basis wurde ursprünglich aus Paper 26.3-rc-2 importiert und lokal
auf Minecraft 26.3-rc-3 mit Mache `26.3-rc-3+build.1` umgestellt. Der Paper-
Herkunftscommit und die selektiven Backports bleiben erhalten. Die 34 ursprünglich
zurückgestellten Feature-Patches wurden portiert und aktiviert, einschließlich
Moonrise, Starlight und DataConverter. Sinopia-Patch 0035 ergänzt die Vanilla-
Datenmigration für 26.3. Die nachfolgenden Sinopia-Korrekturen, selektiven
Paper-Backports und Folia-/Tessera-Patchserien bleiben erhalten und ließen sich
konfliktfrei auf die RC3-Basis anwenden.

RC3-Änderungen und Prüfergebnisse:
[Build 001: RC3-Update](builds/26.3/0.0.1.md#minecraft-263-rc-3).
Die ursprüngliche Portierung und ihre Laufzeit-Prüfgrenzen sind unter
[PORTIERUNG-26.3-rc-2.md](PORTIERUNG-26.3-rc-2.md) dokumentiert. Diese Vorabversion ist nicht
allein durch einen erfolgreichen Build als produktionsreif einzustufen.

Siehe auch `MIGRATION-26.3-rc-2.md` für den historischen Migrationsversuch.
Der vollständige 26.2-Vergleichsbuild der neuen Infrastruktur war erfolgreich;
Details und Testzahlen stehen in [der Integrationsprüfung](SINOPIA-INTEGRATION-VALIDATION.md).

## Öffentliche API-Dokumentation

Die gepflegte [Plugin-Referenz](api/index.md) liegt flach unter `docs/api/` und
wird von der Website aus `ver/26.3.x` importiert. Bei öffentlichen API- oder
Vertragsänderungen die betroffenen Artikel gemeinsam mit Code und dauerhaften
Patches aktualisieren, auch bei Übernahmen aus Sinopia. Metadaten, Links,
Threadannahmen und vollständige Beispiele nach der
[Pflegeanleitung](api/README.md) prüfen. Alte Referenzdateien bleiben kurze
Weiterverweise, keine zweite vollständige Dokumentation.

## Release-Dokumentation

Neue Changelogs ausschließlich unter `docs/builds/<minecraftVersion>/<version>.md`
anlegen. Sinopia erhält keine eigene Versionshistorie; seine Änderungen gehören
zum jeweiligen Tessera-Release. Vorlage, YAML-Stil und Importgrenzen stehen in
[der Pflegeanleitung](builds/README.md). Die Build-CI prüft das Format und lokale
Release-Links mit `node scripts/validate-changelogs.mjs`; die Testfälle dafür laufen
über `node --test scripts/validate-changelogs.test.mjs`. Es gibt keinen bestehenden
automatischen Release-Generator, der darüber hinaus umgestellt werden müsste.
