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
