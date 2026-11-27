# Mache-Toolchain für Pre-Release 2

Der aktive Build verwendet `io.papermc:mache:26.4-pre-1+build.1` als Toolchain
für Mojangs Server `26.4-pre-2`. Die Vanilla-Bibliotheken einschließlich der
Prüfsummen sind bei beiden Versionen identisch. Quelle und Prüfsummen stehen
im [Portierungsbericht](../../../docs/PORTIERUNG-26.4-pre-2.md).
Paperweight wendet die Compiler-Patches aus
[`pre-release-2/mache-paperweight.zip`](pre-release-2/mache-paperweight.zip) an.
Die Archivänderung betrifft die Zeilenangaben für `ServerGamePacketListenerImpl`
und `Camel`. Der Patchinhalt und die Modulabhängigkeiten entsprechen dem
offiziellen Artefakt. Die
[Herkunftsdaten](pre-release-2/provenance.json) verzeichnen die Prüfsummen.
`pre-release-2/repack-mache.ps1` erzeugt das Archiv aus dem offiziellen ZIP
und den dokumentierten Zeilenangaben in `pre-release-2/offsets.json`.
Die frühere Mache-Anpassung steht in
[snapshot-10/README.md](snapshot-10/README.md).

## Historische lokale Mache-Basis für Snapshot 8

Diese Buildabhängigkeit ist ein lokal erzeugter Fork von PaperMC/Mache bei
`d7a39d8078f26e001bdf7c20083842ddf8ef6ff5`. Die Koordinate lautet
`dev.tessera.mache:mache:26.4-snapshot-8+build.tessera.1`.

Am 11.11.2026 ist kein fertiges PaperMC-Mache-Artefakt für Snapshot 8 verfügbar.
Der [Upstream-Lauf 42841013015](https://github.com/PaperMC/mache/actions/runs/42841013015)
scheitert beim Anwenden der Compiler-Patches; Build und Deploy werden übersprungen.
Das enthaltene Artefakt ist daher ausdrücklich keine PaperMC-Veröffentlichung.

`repository/` enthält das gepinnte ZIP, POM und die Gradle-Modulmetadaten mit
beiden Server-Abhängigkeitsvarianten. Ein ZIP als einzelne Dateidependency würde
die Minecraft-Bibliotheken verlieren. Herkunft und SHA-256-Werte stehen in
`provenance.json`; `license.txt` enthält die ursprüngliche LGPL-3.0-Lizenz.
Das ZIP enthält Metadaten und Compiler-Patches, keinen dekompilierten Minecraft-Code.

`upstream-fixes.patch` enthält die vollständige Änderung gegenüber dem genannten
Upstream-Commit. Vier alte Compiler-Patches sind nach dem Mojang-Umbau ohne
Zielcode: Registry.getTagOrEmpty, PlaceCommand, ArgumentTypeInfos und die alte
SuggestionProviders-Registrierung. Die benötigte getTagOrEmpty-Typkorrektur
liegt nun bei HolderGetter. Zwei verbleibende Patches haben aktualisierte
Generics-/Loader-Kontexte; sechs neue Patches korrigieren sieben nachgewiesene
Decompiler-Typfehler. Minecraft-Funktionen und Validierungen werden erhalten.

## Lokal neu erzeugen

In einem separaten Buildordner Mache klonen, den oben genannten Commit auschecken
und `upstream-fixes.patch` mit `git apply` anwenden. JDK 25.0.3 und Gradle 9.8.0
verwenden. Die Projektbezeichnung lautet `:versions:v26_4-snapshot-8`.

1. `:versions:v26_4-snapshot-8:applyPatches` ausführen.
2. Den Quellbaum auf `$VF: Couldn't be decompiled` prüfen; es darf keinen Treffer geben.
3. `:versions:v26_4-snapshot-8:build` ausführen.
4. Mit `-I <absoluter Pfad zu publish-local.init.gradle>` ausschließlich
   `:versions:v26_4-snapshot-8:publishMachePublicationToTesseraPortRepository`
   ausführen. Das Ziel ist `../mache-repository` relativ zum separaten Mache-Checkout.
5. ZIP, Modulvarianten, POM und Hashes prüfen, bevor das lokale Repository
   übernommen wird. Den Tessera-Root-Build und die Abnahme erneut ausführen.

Der normale Tessera-Build verwendet die bereits hier enthaltene Abhängigkeit.
Eine Vorbereitung des persönlichen Maven-Caches oder eine externe Veröffentlichung
ist dafür nicht nötig. Die übrigen Buildbibliotheken werden regulär aufgelöst.
