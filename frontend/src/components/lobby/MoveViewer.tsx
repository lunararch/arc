import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { getTicTacToeMoveHistory } from '../../services/tictactoeProxy';
import type { MoveDto } from '../../services/tictactoeProxy';
import './LobbyDetailMoves.css';

interface MoveViewerProps {
  gameId: string;
  fallbackId?: string;
}

export default function MoveViewer({ gameId, fallbackId }: MoveViewerProps) {
  const { data, isLoading, error } = useQuery<MoveDto[]>({
    queryKey: ['ttt-moves', gameId],
    queryFn: () => getTicTacToeMoveHistory(gameId),
    staleTime: 60_000,
  });
  let moves: MoveDto[] = data ?? [];

  const { data: fallbackData } = useQuery<MoveDto[]>({
    queryKey: ['ttt-moves', fallbackId ?? ''],
    queryFn: () => fallbackId ? getTicTacToeMoveHistory(fallbackId) : Promise.resolve([]),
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

  const buildBoard = (count: number) => {
    const board: string[][] = [['', '', ''], ['', '', ''], ['', '', '']];
    for (let i = 0; i < count && i < moves.length; i++) {
      const mv = moves[i];
      if (mv && typeof mv.row === 'number' && typeof mv.col === 'number') {
        board[mv.row][mv.col] = mv.player === 'X' ? 'X' : mv.player === 'O' ? 'O' : mv.player;
      }
    }
    return board;
  };

  const board = buildBoard(appliedMoves);

  const findWinningLine = (b: string[][]): Array<[number, number]> | null => {
    const lines: Array<Array<[number, number]>> = [
      [[0,0],[0,1],[0,2]],
      [[1,0],[1,1],[1,2]],
      [[2,0],[2,1],[2,2]],
      [[0,0],[1,0],[2,0]],
      [[0,1],[1,1],[2,1]],
      [[0,2],[1,2],[2,2]],
      [[0,0],[1,1],[2,2]],
      [[0,2],[1,1],[2,0]],
    ];

    for (const line of lines) {
      const [a, bpos, c] = line;
      const v1 = b[a[0]][a[1]];
      const v2 = b[bpos[0]][bpos[1]];
      const v3 = b[c[0]][c[1]];
      if (v1 && v1 === v2 && v2 === v3) {
        return line;
      }
    }
    return null;
  };

  const winningLine = (appliedMoves === moves.length && moves.length > 0) ? findWinningLine(board) : null;

  return (
    <div className="move-viewer">
      <h4>Move History</h4>
      {isLoading && <div>Loading moves...</div>}
      {error && <div className="error">Failed to load moves</div>}
      {!isLoading && moves.length === 0 && <div className="no-moves">No moves recorded</div>}

      {moves.length > 0 && (
        <div className="move-viewer-content">
          <div className="board-and-list">
            <div className="board">
              {board.map((row, rIdx) => (
                <div key={rIdx} className="board-row">
                  {row.map((cell, cIdx) => (
                    <div
                      key={cIdx}
                      className={`board-cell ${cell ? 'filled' : 'empty'} ${winningLine && winningLine.some(([r,c]) => r === rIdx && c === cIdx) ? 'winning' : ''}`}
                      style={{ color: cell === 'X' ? 'var(--accent-x, #f97316)' : cell === 'O' ? 'var(--accent-o, #60a5fa)' : undefined }}
                    >
                      {cell || ''}
                    </div>
                  ))}
                </div>
              ))}
            </div>

            <div className="move-list">
              <h5>Moves</h5>
              <ol>
                {moves.map((mv, idx) => (
                  <li key={idx} className={idx < appliedMoves ? 'applied' : ''}>
                    <strong>{mv.moveNumber}.</strong> Player {mv.player} → ({mv.row},{mv.col})
                  </li>
                ))}
              </ol>
            </div>
          </div>

          <div className="controls">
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
