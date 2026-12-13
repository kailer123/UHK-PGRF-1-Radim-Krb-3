# PGRF1 (Template - 3)

Starter project for the **PGRF1** course at the Faculty of Informatics and Management, University of Hradec Králové.

## Requirements

* Java 22 or newer
* IntelliJ IDEA or another Java IDE

## Running the project

Clone or download the repository, open the project in your IDE, and run the `Main` class.

## Project structure

* `Main` – application entry point
* `Window` – creates and configures the main application window
* `Controller` – handles user input and coordinates application flow
* `Canvas` – provides the raster drawing surface and displays the rendered image

## Zadání

- [Cvičení 10](ukol/cviceni_10.md)

### Ovládání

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
| Nápověda | `H` – zobrazí/skryje panel s ovládáním (stavový panel vlevo nahoře je vidět vždy) |
| Reset scény | `R` nebo tlačítko Reset |

## Course

**PGRF1 (Computer Graphics)**  
Faculty of Informatics and Management  
University of Hradec Králové
