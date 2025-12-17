-- Ensure `rules` column exists
ALTER TABLE IF EXISTS games ADD COLUMN IF NOT EXISTS rules TEXT;

-- Insert a Tic-Tac-Toe row if it doesn't exist (use schema columns: status, registered_at, last_heartbeat)
INSERT INTO games (id, name, description, game_url, icon_url, status, registered_at, last_heartbeat, version)
SELECT gen_random_uuid(), 'Tic Tac Toe', 'Classic Tic-Tac-Toe (Noughts and Crosses) - 3x3 grid, connect 3 in a row to win.', 'http://tictactoe.localhost', '', 'ACTIVE', NOW(), NOW(), '1.0.0'
WHERE NOT EXISTS (SELECT 1 FROM games WHERE name = 'Tic Tac Toe');

-- Update rules for Tic-Tac-Toe (exact name match)
UPDATE games
SET rules = $$
# Tic-Tac-Toe - Spelregels

## Overzicht
Tic-Tac-Toe (ook Noughts and Crosses) is een eenvoudig bordspel voor twee spelers op een 3×3 raster. Eén speler gebruikt `X`, de ander `O`. Het doel is als eerste drie van je symbolen horizontaal, verticaal of diagonaal op een rij te krijgen.

## Bord
- **Afmetingen**: 3 rijen × 3 kolommen
- **Coördinaten**: rijen 0-2, kolommen 0-2

## Basisregels
- Spelers plaatsen om beurten één symbool (`X` of `O`) op een leeg vakje.
- `X` begint (standaard).
- Eenmaal geplaatst, wordt een symbool niet verplaatst.

## Winconditie
- Een speler wint wanneer hij/zij drie symbolen op een rij heeft in één van de volgende richtingen:
  - Horizontaal: rijen 0-2 en kolommen 0-2
  - Verticaal: kolommen 0-2 en rijen 0-2
  - Diagonaal: (0,0)-(1,1)-(2,2) of (0,2)-(1,1)-(2,0)

## Gelijkspel (Draw)
- Als alle 9 vakjes gevuld zijn en geen speler 3 op een rij heeft, is het spel een gelijkspel.

## Validatie
- Een zet is legaal als het vakje leeg is en het spelstatus = IN_PROGRESS.
- Illegale zetten moeten worden geweigerd door de server.

## Game Status
- **IN_PROGRESS**: spel loopt
- **X_WON**: X heeft gewonnen
- **O_WON**: O heeft gewonnen
- **DRAW**: gelijkspel

$$
WHERE name = 'Tic Tac Toe';

-- Verify the game was added and rules attached
SELECT id, name, game_url, status, registered_at FROM games WHERE name = 'Tic Tac Toe';
SELECT name, length(rules) AS rules_length FROM games WHERE name = 'Tic Tac Toe';
