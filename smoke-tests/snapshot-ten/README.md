# Laufzeitprüfung für Minecraft 26.4

Nach `./gradlew.bat buildTessera` mit Java 25 aus dem Repository-Root starten:

```powershell
node smoke-tests/snapshot-ten/run.mjs "$env:JAVA_HOME/bin/java.exe" build/libs/tessera-server-26.4.build.010-alpha.jar 26.4
```

Der Runner erstellt einen eigenen Ordner unter `build/snapshot-ten-*`, bindet
den Server an einen freien Loopback-Port und verbindet einen echten
Protokollclient. Er lädt ein eigenes Dispenser-Datapack und führt die 22
Prüfungen aus Snapshot 9 und 10 weiterhin
auf dem zuständigen Regionsthread beziehungsweise Spielerscheduler aus:

- Snapshot-Metadaten und Ozelot-Migration mit Vanilla-DFU und DataConverter;
- Datapack-Verhaltenskette, Fallback, Abbruch und geänderte Itemmenge/-art;
- Dropper-Ausgabe und Abbruch eines Inventartransfers;
- abgebrochene Wasser-/Lavaeimer, unveränderte Quellflüssigkeit;
- gültige und ungültige `entity_data` für Boote sowie TNT-Loren;
- fremde ungeladene Projectile-Ziele und während Ereignissen entfernte Quellen/Ziele;
- Drachenfeuerball-Entfernung und kompatible Partikel-Standardwerte;
- Schneeball-Rückstoß ohne Schaden und die Blockierung durch ein aktives Schild.

Seit Pre-Release 1 prüft der Runner zusätzlich abgelehnte Konsolenbefehle beim
Start, den Dispenser-Fallback für ungeeignete Projektil-Items, das Platzieren
einer zusätzlichen Schneeschicht und die Abklingzeit nach einer
Item-Interaktion mit einer Entity. Ein weiterer Test prüft das Schild bei einem
Nahkampftreffer durch einen Gegner mit einem Schneeball in der Hand.

Für Pre-Release 2 prüft er die Mauerform unter Honig, die Höhengrenze für
Feuerbälle und die Scherregel für gezündete Schwefelwürfel.
Pre-Release 3 ergänzt die Dispenser-Hacke, Inventardrops aller vier
Containerfahrzeuge, Eisball-Schaden in beiden Wither-Phasen, Dornen bei
geblockten sowie ungeblockten Eisbällen und den Cooldown beim Aufsitzen.
Seit Release Candidate 1 prüft der Runner außerdem den Pfeilabschuss mit einem
geladenen `shoot_projectile`-Eintrag im Datapack-Format `129.0` und das
Bukkit-Event. Die finale Version 26.4 durchläuft alle 35 Prüfungen.

Erfolg erfordert alle Prüfmarker, einen erfolgreichen Clientbeitritt,
geordnetes Herunterfahren und dieselbe JAR-SHA-256 vor und nach dem Lauf.
`result.json`, `snapshot-ten-checks.txt` und `server-run.log` bleiben im
Testordner erhalten; ein fehlgeschlagener Lauf liefert einen Exitcode ungleich
null. Die Fixture verwendet gültige Einzelstapel für nicht stapelbare Items.

Die Verbindung verwendet den lokalen Offline-Modus. Den neuen verschlüsselten
Login prüfen zusätzlich `SnapshotLoginCryptoTest` und die bestehende native
Netzwerkregression; dieser Runner authentifiziert kein Microsoft-Konto.
