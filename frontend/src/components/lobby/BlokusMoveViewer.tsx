import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { getBlokusMoveHistory } from '../../services/blokusProxy';
import type { BlokusMoveDto } from '../../services/blokusProxy';
import './BlokusMoveViewer.css';

interface BlokusMoveViewerProps {
  gameId: string;
  fallbackId?: string;
}

const BOARD_SIZE = 20;

const COLOR_MAP: Record<string, string> = {
  BLUE: '#3b82f6',
  YELLOW: '#eab308',
  RED: '#ef4444',
  GREEN: '#22c55e',
};

export default function BlokusMoveViewer({ gameId, fallbackId }: BlokusMoveViewerProps) {
  const { data, isLoading, error } = useQuery<BlokusMoveDto[]>({
    queryKey: ['blokus-moves', gameId],
    queryFn: () => getBlokusMoveHistory(gameId),
    staleTime: 60_000,
  });
  let moves: BlokusMoveDto[] = data ?? [];

  const { data: fallbackData } = useQuery<BlokusMoveDto[]>({
    queryKey: ['blokus-moves', fallbackId ?? ''],
    queryFn: () => fallbackId ? getBlokusMoveHistory(fallbackId) : Promise.resolve([]),
    enabled: !!fallbackId && (moves.length === 0),
    staleTime: 60_000,
  });

  if ((!moves || moves.length === 0) && fallbackData && fallbackData.length > 0) {
    moves = fallbackData;
  }

  const [appliedMoves, setAppliedMoves] = useState(0);

  const next = () => setAppliedMoves((m) => Math.min(m + 1, moves.length));
  const prev = () => setAppliedMoves((m) => Math.max(m - 1, 0));
  const first = () => setAppliedMoves(0);
  const last = () => setAppliedMoves(moves.length);

  const board = (() => {
    const grid: (string | null)[][] = Array(BOARD_SIZE)
      .fill(null)
      .map(() => Array(BOARD_SIZE).fill(null));

    for (let i = 0; i < appliedMoves && i < moves.length; i++) {
      const move = moves[i];
      if (!move.isPass && move.x >= 0 && move.y >= 0) {
       if (move.x < BOARD_SIZE && move.y < BOARD_SIZE) {
          grid[move.y][move.x] = move.playerColor;
        }
      }
    }

    return grid;
  })();

  const displayMoves = moves.filter(m => !m.isPass);
  const passMoves = moves.filter(m => m.isPass);

  return (
    <div className="blokus-move-viewer">
      <h4>Blokus Move History</h4>
      {isLoading && <div className="loading">Loading moves...</div>}
      {error && <div className="error">Failed to load moves</div>}
      {!isLoading && moves.length === 0 && <div className="no-moves">No moves recorded</div>}

      {moves.length > 0 && (
        <div className="blokus-viewer-content">
          <div className="blokus-board-container">
            <div className="blokus-board">
              {board.map((row, rIdx) => (
                <div key={rIdx} className="blokus-board-row">
                  {row.map((cell, cIdx) => (
                    <div
                      key={cIdx}
                      className={`blokus-cell ${cell ? 'filled' : 'empty'}`}
                      style={{
                        backgroundColor: cell ? COLOR_MAP[cell] : undefined,
                      }}
                      title={cell ? `${cell} piece at (${cIdx}, ${rIdx})` : `Empty (${cIdx}, ${rIdx})`}
                    />
                  ))}
                </div>
              ))}
            </div>
          </div>

          <div className="blokus-move-list">
            <h5>Moves ({displayMoves.length} placements, {passMoves.length} passes)</h5>
            <div className="move-scroll-container">
              <ol>
                {moves.map((mv, idx) => (
                  <li
                    key={idx}
                    className={`${idx < appliedMoves ? 'applied' : ''} ${mv.isPass ? 'pass-move' : ''}`}
                    style={{
                      borderLeftColor: COLOR_MAP[mv.playerColor],
                    }}
                  >
                    <strong>{mv.moveNumber}.</strong>{' '}
                    <span
                      className="player-color-badge"
                      style={{ backgroundColor: COLOR_MAP[mv.playerColor] }}
                    >
                      {mv.playerColor}
                    </span>
                    {mv.isPass ? (
                      <span className="pass-label">PASS</span>
                    ) : (
                      <span>
                        {mv.pieceName} → ({mv.x},{mv.y})
                        {mv.rotationCount > 0 && <span className="rotation"> ↻{mv.rotationCount * 90}°</span>}
                        {mv.flipped && <span className="flipped"> ⟷</span>}
                      </span>
                    )}
                  </li>
                ))}
              </ol>
            </div>
          </div>

          <div className="blokus-controls">
            <div className="control-buttons">
              <button className="btn-control" onClick={first} disabled={appliedMoves === 0}>
                <span className="btn-icon">⏮</span> First
              </button>
              <button className="btn-control" onClick={prev} disabled={appliedMoves === 0}>
                <span className="btn-icon">◀</span> Prev
              </button>
              <span className="move-counter">Move {appliedMoves} / {moves.length}</span>
              <button className="btn-control" onClick={next} disabled={appliedMoves === moves.length}>
                Next <span className="btn-icon">▶</span>
              </button>
              <button className="btn-control" onClick={last} disabled={appliedMoves === moves.length}>
                Last <span className="btn-icon">⏭</span>
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
