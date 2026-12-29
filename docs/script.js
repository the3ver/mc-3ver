// ==========================================================================
// WorldExplorerMod (MC 3ver) — Modern Frontend & Bilingual Interactions
// ==========================================================================

const TRANSLATIONS = {
  de: {
    "page.title": "WorldExplorerMod — Minecraft 26.3 Fabric Mod",
    "page.description": "Offizielle Website und Dokumentation für die Minecraft Java Mod WorldExplorerMod (Fabric 26.3, Java 25).",
    "nav.features": "Features",
    "nav.recipes": "Rezepte",
    "nav.install": "Installation",
    "nav.migration": "Update",
    "nav.specs": "Anforderungen",
    "nav.faq": "FAQ",
    "nav.download": "Download",
    
    "hero.badge": "Minecraft 26.3 • Fabric • Java 25",
    "hero.title": "Modulares Minecraft-Erlebnis mit <span class=\"gradient-text\">WorldExplorerMod</span>",
    "hero.description": "Eine blitzschnelle, moderne Mod für Minecraft Java Edition 26.3, entwickelt auf Basis des Fabric Mod Loaders mit voller Java 25 Unterstützung.",
    "hero.btn.download": "Neueste Version laden",
    "hero.btn.install": "Anleitung ansehen",
    "hero.stat.mc": "Minecraft Version",
    "hero.stat.loader": "Mod Loader",
    "hero.stat.runtime": "LTS Runtime",
    "hero.stat.license": "Open Source",

    "features.title": "Highlights & Features",
    "features.subtitle": "Spannende Gameplay-Erweiterungen und moderne Architektur.",
    "features.flames.title": "🔥 Transportflammen",
    "features.flames.desc": "Platziere herstellbare Transportflammen (1 Fackel + 4 Bruchstein), erhalte gefärbte Teleport-Karten und teleportiere dich per Channeling jederzeit dimensionsübergreifend zurück. Gib jeder Flamme beim Aufstellen einen Namen und hole verlorene Karten gratis an der Flamme nach.",
    "features.lightning.title": "⚡ Kettenblitzstab",
    "features.lightning.desc": "Hold-to-Charge für bis zu 24 Schaden, springt auf bis zu 4 weitere Ziele über, lädt Creeper mit elektrischem Schild auf und setzt brennbare Blöcke in Brand.",
    "features.baker.title": "🥖 Bewohnerinnen & Bäckerin",
    "features.baker.desc": "Die Hälfte der Dorfbewohner ist weiblich, in drei Aussehen: Zopf, blonde Zöpfe oder Dutt mit Blume. Bewohnerinnen werden am Backofen zur Bäckerin und handeln Brot, Kekse, Kuchen, Birnen und Birnenkuchen. Viele Dörfer haben eine eigene Bäckerei mit Schornstein.",
    "recipes.baking_oven.name": "🧱 Backofen",
    "recipes.baking_oven.desc": "Arbeitsplatz der Bäckerin. Eine Bewohnerin ohne Beruf in der Nähe wird Bäckerin.",
    "recipes.baking_oven.result": "Backofen",
    "recipes.baking_oven.ingredients": "5x Ziegelsteine, 1x Ofen, 3x Bruchstein",
    "recipes.pear_cake.name": "🍰 Birnenkuchen",
    "recipes.pear_cake.desc": "Füllt 8 Hunger. Meister-Bäckerinnen verkaufen ihn auch.",
    "recipes.pear_cake.result": "Birnenkuchen",
    "recipes.pear_cake.ingredients": "3x Birne, 2x Zucker, 1x Ei, 3x Weizen",
    "features.sonic.title": "🔊 Schallschwert",
    "features.sonic.desc": "Schwert mit 8,5 Schaden. Rechtsklick halten lädt eine Schallwelle, die Mobs ringsum bis zu 3 Sekunden lähmt. Linksklick halten lädt einen Schallstrahl, der wenig Schaden macht, aber alles weit wegschleudert. Am Zaubertisch verzauberbar.",
    "recipes.sonic.name": "🔊 Schallschwert",
    "recipes.sonic.desc": "Rechtsklick halten: Schallwelle lähmt Mobs. Linksklick halten: Schallstrahl schleudert sie weg. 8,5 Schaden im Nahkampf.",
    "recipes.sonic.result": "Schallschwert",
    "recipes.sonic.ingredients": "1x Diamantschwert, 2x Amethyst-Scherbe, 6x Obsidian",
    "features.wand.title": "🪄 Windstab",
    "features.wand.desc": "Verschieße zielgerichtete Windladungen mit Abklingzeit und Haltbarkeit, um Mobs mit Windstößen zurückzustoßen oder Mechanismen auszulösen.",
    "features.peartree.title": "🍐 Schweizer Birnenholz & Früchte",
    "features.peartree.desc": "Vollwertiges Bauset im warmen Schweizer Birnbaum-Design, optisch eigene Setzlinge, saftige Birnen und die mächtige Goldene Birne (Entdeckerbirne).",
    "features.grove.title": "🌳 Biom Birnenhain",
    "features.grove.desc": "Seltener Hain aus Birnbäumen mit Fallobst und goldenen Pollen: außen einzelne Bäume, innen dichter Wald. Tief drinnen eine Lichtung mit altem Birnbaum, Birnblüten, Bienen, Truhe, See und Quelle.",
    "features.dragon.title": "🐉 Birnbaumdrache",
    "features.dragon.desc": "Etwa jeder vierte alte Birnbaum hat einen Bewohner: einen kleinen, friedlichen Drachen mit Blattflügeln. Nach 64 Birnen ist er ausgewachsen, gehört dir und trägt dich mit einem Sattel durch die Luft. Greift dich ein Monster an, geht er von selbst darauf los. Farbstoff färbt Nackenkamm und Blattränder.",
    "features.jump.title": "💨 Doppelsprung & Dreifachsprung",
    "features.jump.desc": "Erneutes Drücken der Sprungtaste in der Luft gewährt einen zweiten Sprung nach vorn. Mit Sprungkraft (z. B. durch die Entdeckerbirne) sogar einen Dreifachsprung!",
    "features.multiplayer.title": "🌐 Client & Server",
    "features.multiplayer.desc": "Volle Unterstützung für Singleplayer-Welten, LAN-Multiplayer und dedizierte Fabric-Server.",
    "features.tech.title": "⚡ Java 25 & Mojang Mappings",
    "features.tech.desc": "Natives Java 25 mit offiziellen Mappings und solider, 100% testgetriebener (TDD) Codebasis.",
    "features.tent.title": "🏕️ Mobiles Entdeckerzelt",
    "features.tent.desc": "Schnell auf- und abbaubares Leinwandzelt mit steilem Satteldach und Abspannleinen. Drinnen Schlafsack, Werkbank, Ofen mit Ofenrohr, Truhe, Laterne und Eingangsplane. In 16 Wollfarben herstell- & umfärbbar.",
    "features.flag.title": "🏳️ Weiße Fahne (Pazifist-Modus)",
    "features.flag.desc": "Hisse die Fahne per Rechtsklick: Monster ignorieren dich und können dir nicht schaden. Greifst du selbst an, ist der Frieden für 30 Sekunden gebrochen.",
    "features.bonfire.title": "🔥 Signalfeuer",
    "features.bonfire.desc": "Hoher Holzstoß auf 3x3 Feldern. Die Rauchfahne steigt 64 Blöcke auf, treibt im Wind und ist über die volle Render-Distanz sichtbar. Farbstoffe färben den Rauch. Mit Schaufel oder Wasser löschen, mit Feuerzeug anzünden.",
    "features.friend.title": "💎 Freundschaftsstein",
    "features.friend.desc": "Präge einen Amethyststein auf dich und gib ihn einem Freund. Er teleportiert sich mit 2,5 Sekunden Haltezeit zu dir, egal in welcher Dimension.",

    "recipes.title": "Rezepte & Crafting",
    "recipes.subtitle": "Offizielle Herstellungsrezepte für Werkbank und Inventar im Überblick.",
    "recipes.ingredients_label": "Zutaten:",
    "recipes.badge.both": "Geformt & Formlos",
    "recipes.badge.shaped": "Geformt",
    "recipes.flame.name": "🔥 Transportflamme",
    "recipes.flame.desc": "Errichtet einen Teleport-Anker und generiert automatisch eine verknüpfte Teleport-Karte ins Inventar.",
    "recipes.flame.result": "Transportflamme",
    "recipes.flame.ingredients": "4x Bruchstein, 1x Fackel (im Zentrum oder formlos)",
    "recipes.wind.name": "🌪️ Windzauberstab",
    "recipes.wind.desc": "Verschießt gezielte Druckluft-Stöße gegen Mobs mit starkem Rückstoß und Wind-Partikeln.",
    "recipes.wind.result": "Windzauberstab",
    "recipes.wind.ingredients": "7x Diamant, 1x Feder (Mitte), 1x Stock (Mitte unten)",
    "recipes.lightning.name": "⚡ Blitzzauberstab (Kettenblitz)",
    "recipes.lightning.desc": "Entfesselt Kettenblitze auf bis zu 5 Ziele, aufladbar (Hold-to-Charge) bis 24 Schaden, transformiert Mobs & zündet Blöcke an.",
    "recipes.lightning.result": "Kettenblitzstab",
    "recipes.lightning.ingredients": "1x Blitzableiter, 2x Amethyst-Scherbe, 1x Kupferbarren, 1x Stock",
    "recipes.golden_pear.name": "🍐 Goldene Birne (Entdeckerbirne)",
    "recipes.golden_pear.desc": "Verleiht Sprungkraft II (ermöglicht Dreifachsprung!), Tempo II für 60 Sekunden und Sanften Fall für 45 Sekunden.",
    "recipes.golden_pear.result": "Goldene Birne",
    "recipes.golden_pear.ingredients": "8x Goldbarren, 1x Birne (im Zentrum oder formlos)",
    "recipes.tent.name": "🏕️ Entdeckerzelt (Mobiles Zelt)",
    "recipes.tent.desc": "Mobiles Zelt mit Schlafsack, Werkbank, Ofen und Truhe. Der Truheninhalt reist beim Einpacken im Zelt mit. In allen 16 Farben färbbar und per Sneak-Klick wieder einpackbar.",
    "recipes.tent.result": "Entdeckerzelt",
    "recipes.tent.ingredients": "5x Wolle (Farbe bestimmt Zeltfarbe), 3x Stock, 1x Bett (beliebig)",
    "recipes.flag.name": "🏳️ Weiße Fahne (Pazifist-Modus)",
    "recipes.flag.desc": "Schaltet per Rechtsklick den Dauer-Effekt Friedfertig an und aus. Monster greifen dich nicht an, bis du selbst eins verletzt.",
    "recipes.flag.result": "Weiße Fahne",
    "recipes.flag.ingredients": "3x Stock (linke Spalte), 4x weiße Wolle (2x2 rechts daneben)",
    "recipes.bonfire.name": "🔥 Signalfeuer",
    "recipes.bonfire.desc": "Rechtsklick auf ebenen Boden mit 3x3 freien Feldern stellt das Feuer brennend auf. Farbstoff färbt den Rauch, Schaufel oder Wassereimer löscht, Feuerzeug zündet wieder an.",
    "recipes.bonfire.result": "Signalfeuer",
    "recipes.bonfire.ingredients": "1x Lagerfeuer (Mitte), 4x Holzstamm (Ecken), 4x Kohle oder Holzkohle (Seiten)",
    "recipes.friend.name": "💎 Freundschaftsstein",
    "recipes.friend.desc": "Sneak + Rechtsklick prägt den Stein auf dich. Wer den geprägten Stein hält, hält Rechtsklick 2,5 Sekunden und landet neben dir. Abklingzeit 30 Sekunden.",
    "recipes.friend.result": "Freundschaftsstein",
    "recipes.friend.ingredients": "1x Enderperle (Mitte), 4x Amethystscherbe (oben, unten, links, rechts)",
    "recipes.item.cobblestone": "Bruchstein",
    "recipes.item.torch": "Fackel",
    "recipes.item.diamond": "Diamant",
    "recipes.item.feather": "Feder",
    "recipes.item.stick": "Stock",
    "recipes.item.amethyst": "Amethyst",
    "recipes.item.lightning_rod": "Blitzableiter",
    "recipes.item.copper": "Kupfer",
    "recipes.item.gold_ingot": "Goldbarren",
    "recipes.item.pear": "Birne",
    "recipes.item.wool": "Wolle",
    "recipes.item.bed": "Bett",
    "recipes.item.tent": "Entdeckerzelt",
    "recipes.pear_note": "🪵 <strong>Birnenholz-Bauset:</strong> Birnenholzstämme lassen sich wie gewohnt zu 4x Birnenholzbrettern verarbeiten. Daraus können Treppen, Stufen, Zäune, Tore, Türen mit Glaseinsatz, Falltüren, Druckplatten und Knöpfe gecraftet werden.",

    "install.title": "Download & Installation",
    "install.subtitle": "Finde WorldExplorerMod auf deiner bevorzugten Plattform oder installiere sie mit 1 Klick in deinem Launcher.",
    
    "platform.modrinth.desc": "Direkt in der Modrinth App mit 1 Klick installieren oder die .jar-Datei herunterladen.",
    "platform.modrinth.btn": "Auf Modrinth ansehen &rarr;",
    "platform.curseforge.desc": "Über die CurseForge App für 1-Klick-Profile oder direkter manueller Download.",
    "platform.curseforge.btn": "Auf CurseForge ansehen &rarr;",
    "platform.github.desc": "Direkter Zugriff auf den Quellcode, alle GitHub Releases und den Issue Tracker.",
    "platform.github.btn": "GitHub Releases &rarr;",
    "platform.recommended": "Empfohlen",

    "install.launcher.title": "Methode A: 1-Klick-Installation via Launcher (Empfohlen)",
    "install.launcher.desc": "Die einfachste Methode ohne manuelles Verschieben von Dateien. Moderne Launcher laden alle Abhängigkeiten (wie Fabric API) automatisch mit herunter:",
    "install.launcher.step1": "<strong>Modrinth App / CurseForge App:</strong> Erstelle ein neues Profil für <strong>Minecraft 26.3</strong> mit dem <strong>Fabric Loader</strong>.",
    "install.launcher.step2": "Klicke im Profil auf <em>„Content hinzufügen / Mods suchen“</em> und tippe <code>WorldExplorerMod</code> ein.",
    "install.launcher.step3": "Klicke auf <strong>Installieren</strong> — fertig! Die benötigten Mods <em>Fabric API</em> und <em>TerraBlender</em> werden automatisch im Hintergrund installiert.",

    "install.manual.title": "Methode B: Manueller Download (Standard Minecraft Launcher)",
    "install.step1.title": "Fabric Loader & API installieren",
    "install.step1.desc": "Lade den offiziellen Fabric Installer für Minecraft 26.3 herunter und installiere die passende <strong>Fabric API</strong> und <strong>TerraBlender</strong>.",
    "install.step1.btn": "Fabric Installer herunterladen &rarr;",
    "install.step2.title": "WorldExplorerMod herunterladen",
    "install.step2.desc": "Lade die Datei <code class=\"code-badge\">mc-3ver-0.13.21.jar</code> von Modrinth, CurseForge oder GitHub herunter.",
    "install.step2.btn": "Zu den Releases &rarr;",
    "install.step3.title": "In den Mods-Ordner verschieben",
    "install.step3.desc": "Platziere die <code class=\"code-badge\">.jar</code>-Datei im Minecraft <code class=\"code-badge\">mods</code>-Ordner deines Systems:",
    "install.copy": "Kopieren",
    "install.copied": "Kopiert! ✓",

    "specs.title": "Technische Spezifikationen",
    "specs.subtitle": "Alles auf einen Blick für Modpack-Ersteller und Entwickler.",
    "specs.th.component": "Komponente",
    "specs.th.version": "Version / Anforderung",
    "specs.th.note": "Hinweis",
    "specs.row.mc": "Minecraft Version",
    "specs.row.loader": "Mod Loader",
    "specs.row.api": "Fabric API",
    "specs.row.java": "Java Runtime",
    "specs.row.modid": "Mod ID",
    "specs.row.license": "Lizenz",
    "specs.note.mc": "Java Edition",
    "specs.note.loader": "Empfohlen: 0.20.1+",
    "specs.note.api": "Erforderliche Basis-Bibliothek",
    "specs.row.terrablender": "TerraBlender",
    "specs.note.terrablender": "Erforderlich für das Biom Birnenhain",
    "migration.title": "Update auf 0.9.0",
    "migration.subtitle": "Du spielst schon mit WorldExplorerMod? So wechselst du auf 0.9.0 mit dem neuen Biom Birnenhain.",
    "migration.step1.title": "Welt sichern",
    "migration.step1.desc": "Kopiere vor dem Update deinen Welt-Ordner unter <code class=\"code-badge\">saves</code>. Eine Welt, die einmal mit 0.9.0 gespielt wurde, kannst du nur über diese Sicherung wieder mit 0.8.x spielen.",
    "migration.step2.title": "Im bestehenden Profil aktualisieren",
    "migration.step2.desc": "Ein neues Profil brauchst du nicht. Aktualisiere WorldExplorerMod in deinem bisherigen Launcher-Profil, deine Welten bleiben dort. Bei manueller Installation: Lösche die alte <code class=\"code-badge\">mc-3ver-0.8.x.jar</code> aus dem <code class=\"code-badge\">mods</code>-Ordner und lege <code class=\"code-badge\">mc-3ver-0.9.0.jar</code> hinein. Zwei Versionen der Mod gleichzeitig starten nicht.",
    "migration.step3.title": "TerraBlender prüfen",
    "migration.step3.desc": "Ab 0.9.0 braucht die Mod zusätzlich <strong>TerraBlender</strong> (26.3.0.0.9 oder neuer). Die Mod meldet es als Pflicht-Abhängigkeit, Launcher installieren es normalerweise mit. Prüfe trotzdem, ob TerraBlender im Profil steht, und füge es sonst hinzu, bei manueller Installation als Datei im <code class=\"code-badge\">mods</code>-Ordner. Fehlt es, bricht Fabric den Start mit einer Meldung über die fehlende Abhängigkeit <code class=\"code-badge\">terrablender</code> ab.",
    "migration.step3.btn": "TerraBlender auf Modrinth &rarr;",
    "migration.step4.title": "Server und Mitspieler",
    "migration.step4.desc": "Auf einem Server brauchen der Server <strong>und</strong> alle Spieler WorldExplorerMod 0.9.0 und TerraBlender. Wer noch 0.8.x hat, kann nicht beitreten.",
    "migration.worlds": "🌳 <strong>Was passiert mit bestehenden Welten?</strong> Bereits erkundete Gebiete bleiben, wie sie sind. Birnenhaine entstehen nur in neu erzeugten Chunks, dort wo sonst ein Wald oder Blumenwald läge. An der Grenze zu alten Chunks kann ein Hain abrupt enden. Den nächsten findest du mit <code class=\"code-badge\">/locate biome mc3ver:pear_grove</code>, das Herzstück mit dem alten Birnbaum mit <code class=\"code-badge\">/locate structure mc3ver:pear_grove_heart</code> (Cheats nötig).",
    "specs.note.java": "z. B. Temurin / Microsoft OpenJDK",
    "specs.note.modid": "Eindeutiger Namespace",
    "specs.note.license": "Frei für Modpacks & Weiterentwicklung",

    "faq.title": "Häufig gestellte Fragen (FAQ)",
    "faq.subtitle": "Antworten auf die wichtigsten Fragen rund um WorldExplorerMod.",
    "faq.q1": "Funktioniert die Mod mit Forge oder NeoForge?",
    "faq.a1": "WorldExplorerMod ist nativ für den <strong>Fabric Mod Loader</strong> gebaut. Mit Kompatibilitätslayern wie Sinytra Connector kann sie in bestimmten Setups laufen, empfohlen wird jedoch die Verwendung von Fabric.",
    "faq.q2": "Darf ich WorldExplorerMod in meinem Modpack verwenden?",
    "faq.a2": "Ja! WorldExplorerMod steht unter der <strong>MIT Lizenz</strong> und kann frei in öffentlichen oder privaten Modpacks auf Modrinth, CurseForge und GitHub eingebunden werden.",
    "faq.q3": "Wie kompiliere ich die Mod aus dem Quellcode selbst?",
    "faq.a3": "Klone das Repository und führe im Terminal einfach <code>./gradlew build</code> (bzw. <code>.\\gradlew.bat build</code> auf Windows) aus. Das fertige JAR findest du anschließend im Verzeichnis <code>build/libs/</code>.",
    "faq.q4": "Wie finde, zähme und reite ich den Birnbaumdrachen?",
    "faq.a4": "<strong>Finden:</strong> Er lebt in der Krone alter Birnbäume, etwa in jeder vierten, und nur in neu erzeugten Chunks. <code>/locate structure mc3ver:pear_grove_heart</code> zeigt den nächsten alten Birnbaum (Cheats nötig). <strong>Zähmen:</strong> Locke ihn mit einer Birne in der Hand herunter und füttere ihn per Rechtsklick. Nach 64 Birnen, einem vollen Stapel, ist er ausgewachsen und gehört dem Spieler, der ihm die letzte Birne gab. <strong>Reiten:</strong> Lege ihm per Rechtsklick einen Sattel auf und steig mit einem weiteren Rechtsklick auf. Vorwärts fliegt in Blickrichtung, Springen steigt, Schleichen steigt ab. Die Schere nimmt den Sattel wieder ab. <strong>Beschützen:</strong> Trifft dich ein Monster, greift dein ausgewachsener Drache es an. Nach dem Absteigen gilt das im Umkreis von 12 Blöcken um den Landeplatz. <strong>Vorsicht:</strong> Schlägst du einen Drachen, der dir nicht gehört, beißt er zurück, bis er eine Birne bekommt.",

    "footer.tagline": "Open-Source Minecraft Java Mod",
    "footer.repo": "GitHub Repository",
    "footer.releases": "Releases",
    "footer.issues": "Issue Tracker",
    "footer.license": "MIT Lizenz",
    "footer.disclaimer": "&copy; 2026 WorldExplorerMod (MC 3ver). Kein offizielles Minecraft-Produkt. Nicht von Mojang oder Microsoft genehmigt oder damit verbunden."
  },
  en: {
    "page.title": "WorldExplorerMod — Minecraft 26.3 Fabric Mod",
    "page.description": "Official website and documentation for the Minecraft Java mod WorldExplorerMod (Fabric 26.3, Java 25).",
    "nav.features": "Features",
    "nav.recipes": "Recipes",
    "nav.install": "Installation",
    "nav.migration": "Update",
    "nav.specs": "Specs",
    "nav.faq": "FAQ",
    "nav.download": "Download",
    
    "hero.badge": "Minecraft 26.3 • Fabric • Java 25",
    "hero.title": "Modular Minecraft Adventure with <span class=\"gradient-text\">WorldExplorerMod</span>",
    "hero.description": "A blazing-fast, modern mod for Minecraft Java Edition 26.3, built on top of the Fabric Mod Loader with full Java 25 support.",
    "hero.btn.download": "Download Latest Version",
    "hero.btn.install": "View Guide",
    "hero.stat.mc": "Minecraft Version",
    "hero.stat.loader": "Mod Loader",
    "hero.stat.runtime": "LTS Runtime",
    "hero.stat.license": "Open Source",

    "features.title": "Highlights & Features",
    "features.subtitle": "Exciting gameplay expansions and modern architecture.",
    "features.flames.title": "🔥 Transport Flames",
    "features.flames.desc": "Place craftable Transport Flames (1 torch + 4 cobblestone), receive dyed teleport maps, and channel anytime to safely return across dimensions. Name each flame when placing it and recover lost maps for free at the flame.",
    "features.lightning.title": "⚡ Chain Lightning Wand",
    "features.lightning.desc": "Hold-to-charge for up to 24 damage, chains to up to 4 nearby living mobs, charges creepers with electric shields, and ignites flammable blocks.",
    "features.baker.title": "🥖 Village Women & Baker",
    "features.baker.desc": "Half of all villagers are women, in three looks: a braid, blonde pigtails or a bun with a flower. At the baking oven a woman becomes a baker and trades bread, cookies, cake, pears and pear cake. Many villages have their own bakery with a chimney.",
    "recipes.baking_oven.name": "🧱 Baking Oven",
    "recipes.baking_oven.desc": "The baker's job site. An unemployed village woman nearby becomes a baker.",
    "recipes.baking_oven.result": "Baking Oven",
    "recipes.baking_oven.ingredients": "5x Bricks, 1x Furnace, 3x Cobblestone",
    "recipes.pear_cake.name": "🍰 Pear Cake",
    "recipes.pear_cake.desc": "Restores 8 hunger. Master bakers sell it too.",
    "recipes.pear_cake.result": "Pear Cake",
    "recipes.pear_cake.ingredients": "3x Pear, 2x Sugar, 1x Egg, 3x Wheat",
    "features.sonic.title": "🔊 Sonic Sword",
    "features.sonic.desc": "A sword with 8.5 damage. Hold right click to charge a sonic wave that stuns nearby mobs for up to 3 seconds. Hold left click to charge a sonic beam that deals little damage but throws everything far away. Can be enchanted at the enchanting table.",
    "recipes.sonic.name": "🔊 Sonic Sword",
    "recipes.sonic.desc": "Hold right click: a sonic wave stuns mobs. Hold left click: a sonic beam throws them away. 8.5 melee damage.",
    "recipes.sonic.result": "Sonic Sword",
    "recipes.sonic.ingredients": "1x Diamond Sword, 2x Amethyst Shard, 6x Obsidian",
    "features.wand.title": "🪄 Wind Wand",
    "features.wand.desc": "Shoot targeted wind charges with cooldown and durability to knock back mobs or trigger mechanisms from afar.",
    "features.peartree.title": "🍐 Swiss Pear Wood & Fruit",
    "features.peartree.desc": "Complete building set in warm Swiss pear wood design, distinct saplings, juicy pears, and the powerful Golden Pear (Explorer's Pear).",
    "features.grove.title": "🌳 Pear Grove Biome",
    "features.grove.desc": "Rare grove of pear trees with fallen pears and golden pollen: single trees outside, dense forest inside. Deep within, a clearing with an old pear tree, pear blossoms, bees, a chest, a pond and a spring.",
    "features.dragon.title": "🐉 Pear Tree Dragon",
    "features.dragon.desc": "About one in four old pear trees has a resident: a small, peaceful dragon with leaf wings. After 64 pears it is fully grown, belongs to you and, with a saddle, carries you through the air. If a monster attacks you, it strikes back on its own. Dye colors its neck crest and leaf edges.",
    "features.jump.title": "💨 Double Jump & Triple Jump",
    "features.jump.desc": "Pressing jump in mid-air grants a second forward leap. With Jump Boost (e.g. from the Golden Pear), you can even perform a Triple Jump!",
    "features.multiplayer.title": "🌐 Client & Server",
    "features.multiplayer.desc": "Full support for singleplayer worlds, LAN multiplayer, and dedicated Fabric servers.",
    "features.tech.title": "⚡ Java 25 & Mojang Mappings",
    "features.tech.desc": "Native Java 25 with official mappings and a solid, 100% test-driven (TDD) codebase.",
    "features.tent.title": "🏕️ Mobile Explorer Tent",
    "features.tent.desc": "Quickly deployable & packable canvas tent with a steep gable roof and guy lines. Inside: sleeping bag, crafting table, furnace with stovepipe, chest, lantern and entrance flap. Available in 16 colors.",
    "features.flag.title": "🏳️ White Flag (Pacifist Mode)",
    "features.flag.desc": "Raise the flag with a right-click: monsters ignore you and cannot hurt you. Attack one yourself and the peace is broken for 30 seconds.",
    "features.bonfire.title": "🔥 Bonfire",
    "features.bonfire.desc": "Tall woodpile on 3x3 blocks. Its smoke plume rises 64 blocks, drifts with the wind and is visible across the full render distance. Dyes color the smoke. Put it out with a shovel or water, light it with flint and steel.",
    "features.friend.title": "💎 Friendship Stone",
    "features.friend.desc": "Bind an amethyst stone to yourself and give it to a friend. They teleport to you by holding right-click for 2.5 seconds, across any dimension.",

    "recipes.title": "Recipes & Crafting",
    "recipes.subtitle": "Official crafting recipes for crafting tables and inventory.",
    "recipes.ingredients_label": "Ingredients:",
    "recipes.badge.both": "Shaped & Shapeless",
    "recipes.badge.shaped": "Shaped",
    "recipes.flame.name": "🔥 Transport Flame",
    "recipes.flame.desc": "Places a teleport anchor and automatically awards a linked teleport card for safe recall.",
    "recipes.flame.result": "Transport Flame",
    "recipes.flame.ingredients": "4x Cobblestone, 1x Torch (centered or shapeless)",
    "recipes.wind.name": "🌪️ Wind Wand",
    "recipes.wind.desc": "Launches focused compressed air charges with strong knockback and wind gust particle bursts.",
    "recipes.wind.result": "Wind Wand",
    "recipes.wind.ingredients": "7x Diamond, 1x Feather (center), 1x Stick (bottom center)",
    "recipes.lightning.name": "⚡ Lightning Wand (Chain)",
    "recipes.lightning.desc": "Unleashes chain lightning across up to 5 entities, hold-to-charge up to 24 HP damage, transforms mobs & ignites blocks.",
    "recipes.lightning.result": "Lightning Wand",
    "recipes.lightning.ingredients": "1x Lightning Rod, 2x Amethyst Shard, 1x Copper Ingot, 1x Stick",
    "recipes.golden_pear.name": "🍐 Golden Pear (Explorer's Pear)",
    "recipes.golden_pear.desc": "Grants Jump Boost II (enables Triple Jump!), Speed II for 60 seconds, and Slow Falling for 45 seconds.",
    "recipes.golden_pear.result": "Golden Pear",
    "recipes.golden_pear.ingredients": "8x Gold Ingot, 1x Pear (centered or shapeless)",
    "recipes.tent.name": "🏕️ Explorer Tent (Mobile Shelter)",
    "recipes.tent.desc": "Mobile shelter with sleeping bag, crafting table, furnace and chest. Chest contents travel inside the packed tent. Dyeable in all 16 colors and packable via sneak-click.",
    "recipes.tent.result": "Explorer Tent",
    "recipes.tent.ingredients": "5x Wool (determines tent color), 3x Stick, 1x Bed (any)",
    "recipes.flag.name": "🏳️ White Flag (Pacifist Mode)",
    "recipes.flag.desc": "Right-click toggles the permanent Pacifist effect. Monsters leave you alone until you hurt one yourself.",
    "recipes.flag.result": "White Flag",
    "recipes.flag.ingredients": "3x Stick (left column), 4x White Wool (2x2 to the right)",
    "recipes.bonfire.name": "🔥 Bonfire",
    "recipes.bonfire.desc": "Right-click flat ground with a free 3x3 area to place it already lit. Dyes color the smoke, a shovel or water bucket puts it out, flint and steel relights it.",
    "recipes.bonfire.result": "Bonfire",
    "recipes.bonfire.ingredients": "1x Campfire (center), 4x Log (corners), 4x Coal or Charcoal (sides)",
    "recipes.friend.name": "💎 Friendship Stone",
    "recipes.friend.desc": "Sneak + right-click binds the stone to you. Whoever holds the bound stone holds right-click for 2.5 seconds and lands next to you. 30 second cooldown.",
    "recipes.friend.result": "Friendship Stone",
    "recipes.friend.ingredients": "1x Ender Pearl (center), 4x Amethyst Shard (top, bottom, left, right)",
    "recipes.item.cobblestone": "Cobblestone",
    "recipes.item.torch": "Torch",
    "recipes.item.diamond": "Diamond",
    "recipes.item.feather": "Feather",
    "recipes.item.stick": "Stick",
    "recipes.item.amethyst": "Amethyst",
    "recipes.item.lightning_rod": "Lightning Rod",
    "recipes.item.copper": "Copper",
    "recipes.item.gold_ingot": "Gold Ingot",
    "recipes.item.pear": "Pear",
    "recipes.item.wool": "Wool",
    "recipes.item.bed": "Bed",
    "recipes.item.tent": "Explorer Tent",
    "recipes.pear_note": "🪵 <strong>Pear Wood:</strong> Logs can be crafted into 4x planks and further into stairs, slabs, fences, gates, doors with glass, trapdoors, pressure plates, and buttons.",

    "install.title": "Download & Installation",
    "install.subtitle": "Get WorldExplorerMod on your favorite modding platform or install with 1-click in your launcher.",

    "platform.modrinth.desc": "Install with 1-click using the Modrinth App or download the compiled .jar file.",
    "platform.modrinth.btn": "View on Modrinth &rarr;",
    "platform.curseforge.desc": "Install directly via the CurseForge App or download for manual profile setups.",
    "platform.curseforge.btn": "View on CurseForge &rarr;",
    "platform.github.desc": "Full access to open-source repository, compiled release binaries and issue tracker.",
    "platform.github.btn": "GitHub Releases &rarr;",
    "platform.recommended": "Recommended",

    "install.launcher.title": "Method A: 1-Click Installation via Launcher (Recommended)",
    "install.launcher.desc": "The easiest way without moving files manually. Modern launchers automatically download all dependencies like Fabric API:",
    "install.launcher.step1": "<strong>Modrinth App / CurseForge App:</strong> Create a new profile for <strong>Minecraft 26.3</strong> using <strong>Fabric Loader</strong>.",
    "install.launcher.step2": "Click on <em>„Add Content / Search Mods“</em> and search for <code>WorldExplorerMod</code>.",
    "install.launcher.step3": "Click <strong>Install</strong> — done! Required <em>Fabric API</em> and <em>TerraBlender</em> will be installed automatically in the background.",

    "install.manual.title": "Method B: Manual Download (Default Minecraft Launcher)",
    "install.step1.title": "Install Fabric Loader & API",
    "install.step1.desc": "Download the official Fabric Installer for Minecraft 26.3 and install the matching <strong>Fabric API</strong> and <strong>TerraBlender</strong>.",
    "install.step1.btn": "Download Fabric Installer &rarr;",
    "install.step2.title": "Download WorldExplorerMod",
    "install.step2.desc": "Download the <code class=\"code-badge\">mc-3ver-0.13.21.jar</code> file from Modrinth, CurseForge, or GitHub Releases.",
    "install.step2.btn": "Go to Releases &rarr;",
    "install.step3.title": "Move to Mods Folder",
    "install.step3.desc": "Place the <code class=\"code-badge\">.jar</code> file in your system's Minecraft <code class=\"code-badge\">mods</code> folder:",
    "install.copy": "Copy",
    "install.copied": "Copied! ✓",

    "specs.title": "Technical Specifications",
    "specs.subtitle": "Everything at a glance for modpack creators and developers.",
    "specs.th.component": "Component",
    "specs.th.version": "Version / Requirement",
    "specs.th.note": "Note",
    "specs.row.mc": "Minecraft Version",
    "specs.row.loader": "Mod Loader",
    "specs.row.api": "Fabric API",
    "specs.row.java": "Java Runtime",
    "specs.row.modid": "Mod ID",
    "specs.row.license": "License",
    "specs.note.mc": "Java Edition",
    "specs.note.loader": "Recommended: 0.20.1+",
    "specs.note.api": "Required base library",
    "specs.row.terrablender": "TerraBlender",
    "specs.note.terrablender": "Required for the Pear Grove biome",
    "migration.title": "Updating to 0.9.0",
    "migration.subtitle": "Already playing with WorldExplorerMod? Here is how to switch to 0.9.0 with the new Pear Grove biome.",
    "migration.step1.title": "Back up your world",
    "migration.step1.desc": "Copy your world folder under <code class=\"code-badge\">saves</code> before updating. A world once played with 0.9.0 can only go back to 0.8.x through this backup.",
    "migration.step2.title": "Update in your existing profile",
    "migration.step2.desc": "You do not need a new profile. Update WorldExplorerMod in your current launcher profile, your worlds stay there. For manual installs: delete the old <code class=\"code-badge\">mc-3ver-0.8.x.jar</code> from the <code class=\"code-badge\">mods</code> folder and add <code class=\"code-badge\">mc-3ver-0.9.0.jar</code>. Two versions of the mod at once will not start.",
    "migration.step3.title": "Check TerraBlender",
    "migration.step3.desc": "From 0.9.0 the mod also needs <strong>TerraBlender</strong> (26.3.0.0.9 or newer). The mod declares it as a required dependency, so launchers usually install it too. Still check that TerraBlender is in your profile and add it if not, for manual installs as a file in the <code class=\"code-badge\">mods</code> folder. Without it, Fabric stops at startup with a message about the missing dependency <code class=\"code-badge\">terrablender</code>.",
    "migration.step3.btn": "TerraBlender on Modrinth &rarr;",
    "migration.step4.title": "Server and other players",
    "migration.step4.desc": "On a server, the server <strong>and</strong> every player need WorldExplorerMod 0.9.0 and TerraBlender. Players still on 0.8.x cannot join.",
    "migration.worlds": "🌳 <strong>What happens to existing worlds?</strong> Areas you have already explored stay as they are. Pear Groves only appear in newly generated chunks, where a forest or flower forest would otherwise be. At the border to old chunks a grove may end abruptly. Find the nearest one with <code class=\"code-badge\">/locate biome mc3ver:pear_grove</code> and the heart with the old pear tree with <code class=\"code-badge\">/locate structure mc3ver:pear_grove_heart</code> (cheats required).",
    "specs.note.java": "e.g. Temurin / Microsoft OpenJDK",
    "specs.note.modid": "Unique namespace",
    "specs.note.license": "Free for modpacks & development",

    "faq.title": "Frequently Asked Questions (FAQ)",
    "faq.subtitle": "Answers to the most common questions about WorldExplorerMod.",
    "faq.q1": "Does this mod work with Forge or NeoForge?",
    "faq.a1": "WorldExplorerMod is natively built for the <strong>Fabric Mod Loader</strong>. It may run with compatibility layers like Sinytra Connector, but Fabric is recommended for the best stability.",
    "faq.q2": "Can I include WorldExplorerMod in my modpack?",
    "faq.a2": "Yes! WorldExplorerMod is licensed under the <strong>MIT License</strong> and can be freely included in public or private modpacks on Modrinth, CurseForge, and GitHub.",
    "faq.q3": "How do I compile the mod from source code?",
    "faq.a3": "Clone the repository and run <code>./gradlew build</code> (or <code>.\\gradlew.bat build</code> on Windows) in your terminal. You'll find the finished JAR in <code>build/libs/</code>.",
    "faq.q4": "How do I find, tame and ride the Pear Tree Dragon?",
    "faq.a4": "<strong>Find:</strong> It lives in the crown of old pear trees, about one in four, and only in newly generated chunks. <code>/locate structure mc3ver:pear_grove_heart</code> shows the nearest old pear tree (cheats required). <strong>Tame:</strong> Lure it down with a pear in your hand and feed it with right-click. After 64 pears, a full stack, it is fully grown and belongs to the player who fed it the last pear. <strong>Ride:</strong> Right-click with a saddle to put it on, then right-click again to mount. Forward flies where you look, jump climbs, sneak dismounts. Shears take the saddle off again. <strong>Protect:</strong> If a monster hits you, your grown dragon attacks it. After you dismount, this works within 12 blocks of the landing spot. <strong>Careful:</strong> Hit a dragon that is not yours and it bites back until it gets a pear.",

    "footer.tagline": "Open-Source Minecraft Java Mod",
    "footer.repo": "GitHub Repository",
    "footer.releases": "Releases",
    "footer.issues": "Issue Tracker",
    "footer.license": "MIT License",
    "footer.disclaimer": "&copy; 2026 WorldExplorerMod (MC 3ver). Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft."
  }
};

let currentLanguage = 'de';

document.addEventListener('DOMContentLoaded', () => {
  initLanguageSwitcher();
  initTabs();
  initCopyButtons();
  initReleaseVersion();
  initNavbarScroll();
});

// Language Switcher Logic
function initLanguageSwitcher() {
  const savedLang = localStorage.getItem('worldexplorer_lang');
  const browserLang = navigator.language && navigator.language.startsWith('de') ? 'de' : 'en';
  const initialLang = savedLang || browserLang;

  setLanguage(initialLang);

  const langButtons = document.querySelectorAll('.lang-btn');
  langButtons.forEach(btn => {
    btn.addEventListener('click', () => {
      const selectedLang = btn.dataset.lang;
      if (selectedLang && selectedLang !== currentLanguage) {
        setLanguage(selectedLang);
      }
    });
  });
}

function setLanguage(lang) {
  if (!TRANSLATIONS[lang]) return;
  currentLanguage = lang;
  localStorage.setItem('worldexplorer_lang', lang);

  document.documentElement.lang = lang;

  // Update button active state
  const langButtons = document.querySelectorAll('.lang-btn');
  langButtons.forEach(btn => {
    const isActive = btn.dataset.lang === lang;
    btn.classList.toggle('active', isActive);
    btn.setAttribute('aria-pressed', isActive ? 'true' : 'false');
  });

  // Apply translations
  const dict = TRANSLATIONS[lang];

  // Text content
  document.querySelectorAll('[data-i18n]').forEach(el => {
    const key = el.dataset.i18n;
    if (dict[key] !== undefined) {
      el.textContent = dict[key];
    }
  });

  // HTML content (for elements containing nested markup like <strong>, <span>, <code>)
  document.querySelectorAll('[data-i18n-html]').forEach(el => {
    const key = el.dataset.i18nHtml;
    if (dict[key] !== undefined) {
      el.innerHTML = dict[key];
    }
  });

  // Title and meta description
  if (dict["page.title"]) document.title = dict["page.title"];
  const metaDesc = document.querySelector('meta[name="description"]');
  if (metaDesc && dict["page.description"]) {
    metaDesc.setAttribute('content', dict["page.description"]);
  }
}

// OS Tab Switching
function initTabs() {
  const tabButtons = document.querySelectorAll('.tab-btn');
  const tabPanes = document.querySelectorAll('.tab-pane');

  tabButtons.forEach(button => {
    button.addEventListener('click', () => {
      const targetTab = button.dataset.tab;

      tabButtons.forEach(btn => btn.classList.remove('active'));
      tabPanes.forEach(pane => pane.classList.remove('active'));

      button.classList.add('active');
      const activePane = document.getElementById(`tab-${targetTab}`);
      if (activePane) {
        activePane.classList.add('active');
      }
    });
  });
}

// Copy to Clipboard
function initCopyButtons() {
  const copyButtons = document.querySelectorAll('.copy-btn');

  copyButtons.forEach(button => {
    button.addEventListener('click', async () => {
      const textToCopy = button.dataset.clipboard;
      if (!textToCopy) return;

      try {
        await navigator.clipboard.writeText(textToCopy);
        const copiedText = TRANSLATIONS[currentLanguage]["install.copied"] || 'Kopiert! ✓';
        const originalText = button.textContent;
        button.textContent = copiedText;
        button.style.color = '#10b981';
        button.style.borderColor = '#10b981';

        setTimeout(() => {
          button.textContent = TRANSLATIONS[currentLanguage]["install.copy"] || 'Kopieren';
          button.style.color = '';
          button.style.borderColor = '';
        }, 2000);
      } catch (err) {
        console.error('Kopieren fehlgeschlagen:', err);
      }
    });
  });
}

// Fetch Latest Release Version from GitHub API
async function initReleaseVersion() {
  const versionTag = document.getElementById('releaseVersionTag');
  if (!versionTag) return;

  try {
    const response = await fetch('https://api.github.com/repos/the3ver/mc-3ver/releases/latest');
    if (response.ok) {
      const data = await response.json();
      if (data.tag_name) {
        versionTag.textContent = data.tag_name;
      }
    }
  } catch (e) {
    // Graceful fallback to v0.13.21
    console.debug('Konnte Release-Version nicht von GitHub laden:', e);
  }
}

// Navbar Scroll Blur Effect
function initNavbarScroll() {
  const navbar = document.getElementById('navbar');
  if (!navbar) return;

  window.addEventListener('scroll', () => {
    if (window.scrollY > 20) {
      navbar.style.borderBottomColor = 'rgba(255, 255, 255, 0.12)';
      navbar.style.boxShadow = '0 10px 30px rgba(0, 0, 0, 0.6)';
    } else {
      navbar.style.borderBottomColor = 'rgba(255, 255, 255, 0.08)';
      navbar.style.boxShadow = 'none';
    }
  });
}
