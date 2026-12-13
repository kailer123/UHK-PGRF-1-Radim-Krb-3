# PGRF1 – Úloha 3: Transformace a zobrazení drátového modelu 3D tělesa

Program pro transformaci a zobrazení drátového modelu prostorové scény s kamerou, perspektivní i pravoúhlou projekcí, ořezáním a kubikami.

**Autor:** Radim Krb  
**Repozitář:** https://github.com/kailer123/UHK-PGRF-1-Radim-Krb-3

## Spuštění

* Java 22 nebo novější
* IntelliJ IDEA (nebo jiné Java IDE) – otevřít projekt a spustit třídu `Main` (konfigurace „Main“ je součástí projektu)

## Scéna

| Objekt | Skupina | Třída | Poznámka |
| --- | --- | --- | --- |
| Pyramida | 1. skupina | `graphics.mesh.Pyramid` | čtvercová podstava + vrchol |
| Válec | 2. skupina | `graphics.mesh.Cylinder` | 16 segmentů |
| Torus | 2. skupina (tabulka) / 3. skupina (PDF) | `graphics.mesh.Torus` | 24 × 12 segmentů |
| Koule | 3. skupina (PDF) | `graphics.mesh.Sphere` | rovnoběžky a poledníky |
| Bézierova, Fergusonova a Coonsova kubika | 3. skupina (tabulka – křivky) | `graphics.mesh.Curve` | koncové body v protilehlých vrcholech krychle |
| Vivianiho křivka | 3. skupina (tabulka – křivky) | `graphics.mesh.ParametricCurve` | leží přesně na povrchu koule |

Tabulka požadavků a PDF se seznamem těles řadí torus do jiné skupiny, proto scéna obsahuje i kouli – zadání je splněné v obou výkladech.

Každý objekt je potomek `Solid`: vrcholy (`Point3D`) jsou ve `VertexBuffer`, hrany jako dvojice indexů v `IndexBuffer`. Každý objekt má vlastní modelovací matici (`Solid.getModel()`), transformace se skládají do ní a původní vrcholy se nikdy nemění.

## Ovládání

| Akce | Ovládání |
| --- | --- |
| Výběr tělesa | kliknutí myší na těleso, `Tab` přepíná mezi tělesy |
| Zrušení výběru | `Esc` nebo kliknutí do prázdného místa |
| Posun vybraného tělesa | šipky (vlevo/vpravo, nahoru/dolů), `PgUp` / `PgDn` (dopředu/dozadu) |
| Rotace vybraného tělesa | `U` / `O` (osa X), `I` / `K` (osa Y), `J` / `L` (osa Z) |
| Změna měřítka | `+` / `-` |
| Animace vybraného tělesa | `Mezerník` – zapne/vypne otáčení tělesa kolem jeho středu v čase |
| Pohyb kamery | `W` `S` (dopředu/dozadu), `A` `D` (vlevo/vpravo), `Shift` / `Ctrl` (nahoru/dolů) |
| Otáčení kamery | tažení myší, `Q` / `E` |
| Přepnutí projekce | `P` nebo zaškrtávátko „Ortogonální“ |
| Zoom | kolečko myši |
| Přesnost křivek | posuvník „Přesnost křivek“ v toolbaru – počet úseček kubik a parametrické křivky (2–200) |
| Přepnutí ořezání | `C` – přísné (rychlé ořezání podle W, hrany částečně mimo zobrazovací objem se zahodí) / ořezání úseček |
| Osy X, Y, Z | `X` nebo zaškrtávátko „Osy“ |
| Viditelnost objektů | menu „Tvary“ v toolbaru |
| Nápověda | `H` – zobrazí/skryje panel s ovládáním (stavový panel vlevo nahoře je vidět vždy) |
| Reset scény | `R` nebo tlačítko Reset |

## Tabulka požadavků

| Požadavek | Splněno | Ovládání | Komentář |
| --- | --- | --- | --- |
| Zobrazení min. tří 3D těles, alespoň jedno z každé skupiny | 100 % | menu Tvary | pyramida, válec, torus, koule, kubiky, Vivianiho křivka (viz Scéna) |
| Transformace těles – translace | 100 % | šipky, `PgUp` / `PgDn` | posun v osách scény, vlevo/vpravo a dopředu/dozadu podle natočení kamery |
| Transformace těles – rotace (správně kolem jednotlivých os) | 100 % | `U` `O` / `I` `K` / `J` `L` | rotace kolem os X, Y, Z procházejících středem tělesa: `T(−c) · R · T(c)` |
| Transformace těles – změna měřítka | 100 % | `+` / `-` | uniformní měřítko kolem středu tělesa |
| Transformace těles jednotlivě – výběr aktivního tělesa | 100 % | klik myší, `Tab`, `Esc` | vybrané těleso je žluté, transformace se aplikují jen na něj |
| Kamera – rozhlížení myší | 100 % | tažení myší | změna azimutu a zenitu kamery |
| Kamera – pohyb vpřed, vzad, vlevo, vpravo | 100 % | `W` `S` `A` `D`, `Q` `E`, `Shift` / `Ctrl` | třída `Camera` (pohledová matice `Mat4ViewRH`) |
| Projekce – pravoúhlá | 100 % | `P`, zaškrtávátko Ortogonální | `Mat4OrthoRH`, kolečko mění velikost zobrazovacího objemu |
| Projekce – perspektivní | 100 % | `P` | `Mat4PerspRH`, kolečko mění zorný úhel |
| Rychlé ořezání W | 100 % | `C` | hrana se vykreslí jen pokud oba body splňují `w > 0`, `−w ≤ x, y ≤ w`, `0 ≤ z ≤ w` (před dehomogenizací); `C` přepne na ořezání úseček |
| Osy x, y, z – RGB | 100 % | `X`, zaškrtávátko Osy | X červená, Y zelená, Z modrá, popisky na koncích os |
| Osy bez modelovací transformace | 100 % | – | osy se transformují jen pohledovou a projekční maticí |
| Parametrická křivka | 100 % | – | Vivianiho křivka `x = a(1 + cos t)`, `y = a sin t`, `z = 2a sin(t/2)` na povrchu koule |
| Kubika – Ferguson | 100 % | – | matice `Cubic.FERGUSON`, body: začátek, konec, dvě tečny |
| Kubika – Coons | 100 % | – | matice `Cubic.COONS`, krajní řídicí body dopočítány tak, aby křivka začínala a končila ve vrcholech krychle |
| Kubika – Bézier | 100 % | – | matice `Cubic.BEZIER` |
| Možnost transformace kubik (modelovací matice) | 100 % | stejné jako u těles | kubiky jdou vybrat a transformovat, řídicí polygon se transformuje s nimi |
| GIT | 100 % | – | https://github.com/kailer123/UHK-PGRF-1-Radim-Krb-3 |
| Bonus – animace vybraného tělesa v čase | 100 % | `Mezerník` | `javax.swing.Timer`, rychlost 90°/s podle skutečně uplynulého času, přes modelovací matici |
| Bonus – řízení přesnosti vykreslení křivky | 100 % | posuvník Přesnost křivek | 2–200 úseček, křivky se přegenerují a zachovají si svou modelovací matici |
| Bonus – plocha zadaná 16 pevnými body | 0 % | – | neimplementováno |

## Struktura projektu
* `Main` – vstupní bod aplikace
* `controller.Controller` – scéna, výběr a transformace těles, animace, vykreslování stavového panelu
* `controller.CameraController` – kamera, projekce, zoom
* `graphics.mesh` – tělesa (`Pyramid`, `Cylinder`, `Torus`, `Sphere`), křivky (`Curve`, `ParametricCurve`) a řídicí polygony (`ControlPolygon`)
* `graphics.rasterizer.WireframeMeshRenderer` – transformace model · pohled · projekce, ořezání, výběr kliknutím
* `graphics.rasterizer.LineClipper` – přísné ořezání a ořezání úseček v homogenních souřadnicích
* `transforms` – matice, kamera a kubiky ze šablony předmětu
* `view` – okno, plátno a toolbar

**PGRF1 (Počítačová grafika 1)**  
Fakulta informatiky a managementu  
Univerzita Hradec Králové
