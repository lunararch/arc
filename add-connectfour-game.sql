-- Add `rules` column to `games` table and populate Connect Four rules if a matching game exists, Ensure `rules` column exists
ALTER TABLE IF EXISTS games ADD COLUMN IF NOT EXISTS rules TEXT;

-- Insert a Connect Four row if it doesn't exist (safe, id generated)
INSERT INTO games (id, name, description, game_url, icon_url, status, registered_at, last_heartbeat, version)
SELECT gen_random_uuid(), 'Connect Four', 'Classic Connect Four game - Drop discs and connect 4 in a row to win!', 'http://showcase.localhost', '', 'ACTIVE', NOW(), NOW(), '1.0.0'
WHERE NOT EXISTS (SELECT 1 FROM games WHERE name = 'Connect Four');

-- Populate rules for Connect Four (update by exact name)
UPDATE games
SET rules = $$
# Connect Four - Spelregels

## Overzicht

Connect Four is een strategisch bordspel voor twee spelers waarbij het doel is om als eerste vier schijven van je kleur op een rij te krijgen.

## Bord Specificaties

- **Afmetingen**: 6 rijen × 7 kolommen (42 vakjes totaal)
- **Coördinaten**:
    - Rijen: 0 (boven) tot 5 (onder)
    - Kolommen: 0 (links) tot 6 (rechts)
- **Schijven**: RED ("R") en YELLOW ("Y")

## Basis Spelregels

### 1. Beurten
- Spelers plaatsen afwisselend één schijf per beurt
- RED of YELLOW begint (configureerbaar)
- Beurten wisselen automatisch na elke geldige zet

### 2. Schijf Plaatsing
- Een zet bestaat uit het kiezen van een **kolom** (0-6)
- De schijf valt automatisch naar de **laagste lege positie** door zwaartekracht
- Schijven stapelen van beneden (rij 5) naar boven (rij 0)
- Eenmaal geplaatst, kunnen schijven niet meer verplaatst worden

## Zet Validatie

### Legale Zet
Een zet is legaal als **ALLE** voorwaarden waar zijn:
1. Spel status = IN_PROGRESS
2. Kolom ligt tussen 0 en 6 (inclusief)
3. Kolom is niet vol (rij 0 is nog leeg)

### Illegale Zet
Een zet is illegaal als:
- Kolom < 0 of kolom > 6
- Kolom is vol (alle 6 posities bezet)
- Spel is al afgelopen (status ≠ IN_PROGRESS)

## Win Condities

Een speler wint door **4 schijven op een rij** te krijgen in één van deze vier richtingen:

### 1. Horizontaal (←→)

Scan rijen 0-5
Scan kolommen 0-3
Check: board[row][col] == board[row][col+1] == board[row][col+2] == board[row][col+3]

### 2. Verticaal (↑↓)

Scan kolommen 0-6
Scan rijen 0-2
Check: board[row][col] == board[row+1][col] == board[row+2][col] == board[row+3][col]

### 3. Diagonaal Omhoog (↗)

Scan rijen 3-5 (moet 4 posities omhoog kunnen)
Scan kolommen 0-3 (moet 4 posities naar rechts kunnen)
Check: board[row][col] == board[row-1][col+1] == board[row-2][col+2] == board[row-3][col+3]

### 4. Diagonaal Omlaag (↘)

Scan rijen 0-2 (moet 4 posities omlaag kunnen)
Scan kolommen 0-3 (moet 4 posities naar rechts kunnen)
Check: board[row][col] == board[row+1][col+1] == board[row+2][col+2] == board[row+3][col+3]

## Gelijkspel (Draw)

Het spel eindigt in gelijkspel als:
- Alle 42 vakjes zijn gevuld
- Geen enkele speler heeft 4 op een rij

## Game Status

- **IN_PROGRESS**: Spel is bezig
- **RED_WON**: RED heeft 4 op een rij
- **YELLOW_WON**: YELLOW heeft 4 op een rij
- **DRAW**: Bord vol zonder winnaar
- **WAITING_FOR_PLAYER**: (Multiplayer) Wacht op tweede speler
$$
WHERE name = 'Connect Four';

-- Verify the game was added and rules attached
SELECT id, name, game_url, status, registered_at, last_heartbeat FROM games WHERE name = 'Connect Four';
SELECT name, length(rules) AS rules_length FROM games WHERE name = 'Connect Four';
