# Abgelöste Dispenser-Patches aus Snapshot 8

Diese zwölf unveränderten Originalpatches dokumentieren die bisherige Bukkit-
Anbindung. Sie werden nicht auf die Minecraft-Quellen angewendet. Snapshot 9
ersetzt die fest codierten Dispenser-Klassen durch das datengetriebene Register
`minecraft:dispense_behavior`; Snapshot 10 übernimmt diese Serverlogik.

Die aktive Portierung liegt unter
[Sinopias Dispenser-Quellpatches](../../../sinopia/paper-server/patches/sources/net/minecraft/core/dispenser/).
[mapping.json](mapping.json) ordnet jedem Original seine aktiven Ersatzpatches
zu und hält den SHA-256 des Originals fest. Auch der alte `DropperBlock`-Patch
ist abgelöst: seine Inventarereignisse liegen jetzt in
`InsertIntoContainerDispenseBehavior`, die gemeinsamen Ereignisse in
`DispenserBlock` und `PaperDispenseSupport`.

Die neue Verhaltensliste, konfigurierbare Projektilparameter und der Entity-Typ
aus `entity_data` bleiben erhalten. Bukkit-Ereignisse werden vor den jeweiligen
Änderungen ausgelöst; Cancellation, Item-Ersetzung und die erneute Prüfung nach
Callbacks sind in die neuen Klassen übertragen. Die Knochenmehl-Erfassung bleibt
in Tesseras Regionspatch auf dem jeweiligen `RegionizedWorldData` und verwendet
den threadlokalen Baumtyp. Der neue Portierungsbericht enthält den Prüfstand.

Lizenz- und Herkunftsangaben der Sinopia-Basis gelten weiterhin. Dieses Archiv
ist keine zweite aktive Patchserie.
