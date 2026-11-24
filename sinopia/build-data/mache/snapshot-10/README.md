# Mache für Snapshot 10

Die Buildabhängigkeit ist das offiziell veröffentlichte
`io.papermc:mache:26.4-snapshot-10+build.1`, basierend auf
[`511e7605c2bfa4448d3515c1359c96fd52fb5bf8`](https://github.com/PaperMC/mache/commit/511e7605c2bfa4448d3515c1359c96fd52fb5bf8).
[Upstream-CI 44231852752](https://github.com/PaperMC/mache/actions/runs/44231852752)
ist erfolgreich. Die Gradle-Modulvarianten mit 44 Compile- und 41 Laufzeit-
Abhängigkeiten werden unverändert aus der offiziellen Veröffentlichung verwendet.

Paperweight `2.0.0-beta.24` erwartet exakte Zeilenpositionen für Compiler-Patches.
Drei Hunk-Header im veröffentlichten ZIP sind um eine beziehungsweise vier Zeilen
versetzt. Der vollständige Patchkontext stimmt jeweils exakt und eindeutig mit
dem dekompilierten Quelltext überein. `offsets.json` dokumentiert die Korrekturen;
Patch-Inhalte und alle übrigen ZIP-Einträge bleiben unverändert.

Nur der ZIP-Eingang des Tasks `SetupMinecraftSources` wird durch
`mache-paperweight.zip` ersetzt. Die deklarierte Mache-Abhängigkeit und ihre
Metadaten bleiben erhalten. Dadurch gehen die Minecraft-Laufzeitbibliotheken
nicht durch eine reine Dateidependency verloren. Herkunft und Hashes stehen in
`provenance.json`; die ursprüngliche LGPL-3.0-Lizenz liegt unter
[`../license.txt`](../license.txt). Das ZIP enthält Compiler-Patches und
Werkzeugmetadaten, keinen dekompilierten Minecraft-Code.

## Reproduzieren

Das offizielle ZIP anhand des in `provenance.json` genannten Hashes prüfen und
mit PowerShell ausführen:

```powershell
./repack-mache.ps1 -InputZip <offizielles-mache-zip> -OutputZip <neue-ausgabedatei>
```

Das Skript akzeptiert ausschließlich den gepinnten Originalhash und überschreibt
keine bestehende Ausgabe. Anschließend den Ausgabehash prüfen und Tesseras
normalen Root-Build ausführen. Keine Maven-Veröffentlichung und keine Änderung
des persönlichen Gradle-Caches sind erforderlich.
