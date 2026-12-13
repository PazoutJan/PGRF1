# PGRF1 - Transformace a zobrazení 3D těles

Java/Swing aplikace pro zobrazení a transformaci drátového modelu 3D scény.
Aktuálně spouštěná úloha obsahuje jehlan, válec, kouli a Bézierovu křivku.
Původní implementace 2D kreslení, rasterizace, vyplňování a ořezávání zůstává
v projektu zachována, ale při spuštění aplikace se nyní inicializuje 3D úloha.

## Rychlý návod k ovládání

Klikněte do kreslicí plochy, aby měla fokus. Nápovědu s aktuálním stavem
zobrazíte nebo skryjete klávesou `H`.

| Klávesa / akce | Režim nebo akce | Ovládání |
| --- | --- | --- |
| `W` / `S` | Pohyb kamery vpřed / vzad | |
| `A` / `D` | Pohyb kamery vlevo / vpravo | |
| `Shift` / `Ctrl` | Pohyb kamery nahoru / dolů | |
| `Q` / `E` | Otočení kamery doleva / doprava | |
| Pravé tlačítko myši | Rozhlížení kamerou | Tažení myší |
| `P` / `O` | Perspektivní / pravoúhlá projekce | |
| `Tab` | Výběr tělesa | Jehlan → válec → koule → křivka → všechna → žádné |
| `T` | Posun vybraného tělesa | Šipky v osách X/Y, `M`/`N` v ose Z |
| `R` | Rotace vybraného tělesa | `X`/`Y`/`Z` zvolí osu, šipky rotují |
| `F` | Změna měřítka vybraného tělesa | Šipky nahoru/dolů |
| `Esc` | Ukončení režimu transformace | |
| `H` | Zobrazení/skrytí nápovědy a stavu | |

Aktivní těleso se vykresluje žlutě. Po spuštění není vybráno žádné těleso;
stiskněte `Tab` pro výběr prvního.

## Režimy podrobně

### Kamera

K pohybu kamery slouží klávesy `W`, `A`, `S`, `D`, `Shift` a `Ctrl`.
Klávesy `Q` a `E` mění azimut kamery. Pro rozhlížení podržte pravé tlačítko
myši a táhněte kurzorem.

### Projekce (`P`, `O`)

- `P` nastaví perspektivní projekci.
- `O` nastaví pravoúhlou (ortografickou) projekci.

Aktuální projekce se zobrazuje v pravé části nápovědy po stisku `H`.

### Výběr tělesa (`Tab`)

Klávesa `Tab` cyklicky vybírá jehlan, válec, kouli, Bézierovu křivku,
všechna tělesa a stav bez výběru. Vybraná tělesa se zvýrazní žlutou barvou.
Výběr se provádí klávesnicí, nikoliv kliknutím na těleso.

### Posun (`T`)

Stiskněte `T` a vybrané těleso posouvejte šipkami v osách X a Y. Klávesa `M`
posouvá v kladném směru osy Z, `N` v záporném směru. Posun se aplikuje na
vybraná tělesa; režim ukončíte klávesou `Esc`.

### Rotace (`R`)

Stiskněte `R`, zvolte osu klávesou `X`, `Y` nebo `Z` a rotujte šipkami vlevo
a vpravo. Rotace probíhá kolem středu každého vybraného tělesa. Režim ukončíte
klávesou `Esc`.

### Změna měřítka (`F`)

Stiskněte `F`. Šipka nahoru těleso zvětší, šipka dolů zmenší. Změna měřítka
probíhá kolem středu každého vybraného tělesa. Režim ukončíte klávesou `Esc`.

## Scéna

Scéna obsahuje tato drátová tělesa:

- **Jehlan** (`Pyramid`)
- **Válec** (`Cylinder`)
- **Koule** (`Sphere`)
- **Bézierova kubika** (`BezierCurve`) definovaná čtyřmi pevnými řídicími body

Počáteční umístění těles je nastaveno modelovacími transformačními maticemi.
Křivka je aproximována 32 úsečkami.

## Osy souřadnic

Ve scéně jsou zobrazeny osy světového souřadnicového systému:

- osa X červeně,
- osa Y zeleně,
- osa Z modře.

Osy se transformují pohledovou a projekční maticí, nikoli modelovací
transformací jednotlivých těles.

## Ořezání

Renderer používá přísné ořezání zobrazovacím objemem: hranu zahodí, pokud je
alespoň jeden její koncový bod mimo zobrazovací objem. Hrany, které zobrazovací
objem protínají, se tedy mohou celé zahodit.

## UI

Klávesa `H` zobrazí nebo skryje vysvětlivky ovládání a stavové informace:
aktuální projekci, výběr tělesa, transformační režim a osu rotace. Nápověda
se vykresluje jako překryv přes kreslicí plochu.

## Použité algoritmy a transformace

- **Modelovací transformace** - matice posunu, rotace a změny měřítka.
- **Kamera** - pohledová transformace řízená polohou, azimutem a zenitem.
- **Perspektivní projekce** - zobrazení s perspektivním zkrácením.
- **Pravoúhlá projekce** - ortografické zobrazení bez perspektivního zkrácení.
- **Přísné ořezání** - odmítnutí hrany, pokud některý její vrchol leží mimo
  zobrazovací objem.
- **Bézierova kubika** - výpočet bodů křivky maticovou definicí a propojení
  sousedních vzorků úsečkami.

## Struktura projektu

```text
src/
├── Main.java
├── controller/       Ovládání 2D a 3D aplikace
├── model/            2D body, úsečky, polygony, výplně a scéna
├── raster/           Rozhraní rastru a BufferedImage implementace
├── rasterize/        Rasterizace úseček a polygonů
├── fill/             Seed fill a scan-line fill
├── clipping/         Cohen-Sutherland a polygon clipping
├── geometry/         Geometrické pomocné výpočty
├── interaction/      Výběr 2D vrcholů a koncových bodů
├── render/           2D vykreslení scény a 3D renderer
├── solid/            3D tělesa, osy a Bézierova křivka
├── transforms/       Kamera, vektory, matice a kubické křivky
└── view/             Swing okno, panel a barevná paleta
```

Hlavní části návrhu:

- `Main` spouští 3D aplikaci prostřednictvím `Controller3D`.
- `Controller3D` zpracovává klávesnici a myš, výběr těles a transformace.
- `Solid` uchovává vrcholový buffer, indexový buffer a modelovací matici.
- `Renderer` transformuje a vykresluje drátové hrany do rastru.
- `Camera` a třídy `Mat4...` implementují pohledové, projekční a modelovací
  transformace.
- `Controller2D` a související 2D třídy zůstávají v projektu jako předchozí
  část práce; aktuální `Main` je nespouští.
