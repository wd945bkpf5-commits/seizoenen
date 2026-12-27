# Seizoenen en Kachels (NeoForge, Minecraft 1.21.1)

## Bouwen
1. Installeer JDK 21 en IntelliJ IDEA.
2. Pak de zip uit en open de map in IntelliJ (als Gradle-project). De eerste keer duurt lang.
3. Testen: Gradle-taak `runClient`. Jar maken: taak `build`, het bestand staat in `build/libs`.
4. Zet de jar in de `mods`-map van een NeoForge 1.21.1-installatie.

## Spelen (enkel in survival)
- Elk seizoen duurt 8 dagen: lente, zomer, herfst, winter. `/time add 192000` springt een seizoen vooruit.
- Kachel: ijzerstaven bovenaan en aan de zijkanten, keien onderaan. Rechtsklik met hout of kolen.
- Schouw (4 stuks): 6 bakstenen in twee kolommen.
- Zet de schouwblokken recht op de kachel, door het dak, met open lucht erboven.
- Zonder schouw loopt de rook op: misselijk, blind en daarna schade. Deur open of buiten gaan helpt.
- Een kamer telt als binnen als ze dicht is (deuren toe) en niet groter dan 1500 blokken.
- Leren kleding houdt je warmer.

## Stormen en lawines
- Herfst: willekeurige onweersstormen met rukwinden die bladeren afrukken. Testen: `/weather thunder`.
- Winter: lawines vanaf besneeuwde hellingen minstens 10 blokken boven je. Ga opzij of schuil onder een dak.

## Sneeuw en bladeren
- Herfst: onder bomen groeien bladerhopen (tot 4 lagen).
- Winter: bij neerslag stapelt de sneeuw op (tot 6 lagen) en bedekt ze de bladeren.
- Zomer: alles smelt of vergaat laag per laag. In de lente blijft het liggen.

## Droog hout en roet
- Houtstapel: 4 boomstammen in een vierkant. Droogt in een seizoen als er geen regen op valt. Hak hem dan om voor 8 droog hout.
- Vers hout (stammen en planken) brandt half zo lang en geeft 3 keer meer roet.
- Schouwborstel: 3 ijzerklompjes bovenaan, 2 stokken eronder. Rechtsklik op de kachel of schouw.
- Bij 100% roet is de schouw verstopt. Blijf je stoken, dan kan er een schouwbrand uitbreken.

## Op zee
- Storm op zee: mist, schuim, bliksem en een schommelende boot waar je uit kunt vallen. Testen: `/weather thunder`.
- Winter: drijfijs. Het smelt in de zomer.
- Na een storm kan er een ton op een strand in de buurt liggen.
- Vuurtorenlamp: 5 glas, 1 fakkel in het midden, 3 ijzerstaven onderaan. De straal draait 's nachts en bij onweer.

## Aanpassen
Seizoensduur en temperaturen staan in `Season.java`.
