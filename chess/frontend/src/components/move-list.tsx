import { useMatch } from '@/contexts/match';
import type { ReviewMatchContextValue } from '@/contexts/match-review';
import { getPieceTypeFromServerResponse } from '@/lib/chess-utils';
import { cn } from '@/lib/utils';
import type { MoveRecord } from '@/models/move-record';
import { ScrollArea } from './ui/scroll-area';

function MoveList() {
  const { moveHistory, currentMoveIndex, goToMove } =
    useMatch() as ReviewMatchContextValue;

  const movePairs: Array<{
    white: MoveRecord;
    black: MoveRecord | null;
    moveNumber: number;
  }> = [];

  for (let i = 0; i < moveHistory.length; i += 2) {
    movePairs.push({
      moveNumber: Math.floor(i / 2) + 1,
      white: moveHistory[i],
      black: moveHistory[i + 1] || null,
    });
  }

  const formatMove = (move: MoveRecord) => {
    let notation = '';

    console.log(move);

    // Castling
    if (move.isCastling) {
      notation = move.to.charAt(0) === 'g' ? 'O-O' : 'O-O-O';
    } else {
      // Piece notation (empty for pawn)
      const piece = getPieceTypeFromServerResponse(
        move.pieceMoved
      ).toUpperCase();
      if (piece !== 'P') {
        notation += piece;
      }

      // Capture
      if (move.capturedPieceType) {
        if (piece === 'P') {
          notation += move.from.charAt(0); // Add file for pawn captures
        }
        notation += 'x';
      }

      // Destination
      notation += move.to;

      // Promotion
      if (move.promotionPieceType) {
        notation +=
          '=' +
          getPieceTypeFromServerResponse(move.promotionPieceType).toUpperCase();
      }
    }

    // Check/Checkmate
    if (move.isCheckmate) {
      notation += '#';
    } else if (move.isCheck) {
      notation += '+';
    }

    return notation;
  };

  return (
    <div className="flex flex-col gap-2 h-full overflow-hidden max-h-[calc(100vh-5rem)]">
      <h3 className="text-sm font-semibold px-2 mb-3">Move History</h3>
      <ScrollArea className="flex-1 space-y-1 px-2 h-full">
        {movePairs.map(({ moveNumber, white, black }) => (
          <div key={moveNumber} className="flex items-center gap-2 text-xs">
            <span className="text-muted-foreground w-8">{moveNumber}.</span>
            <button
              onClick={() => goToMove(moveNumber * 2 - 1)}
              className={cn(
                'flex-1 text-left px-2 py-1 rounded hover:bg-accent transition-colors',
                currentMoveIndex === moveNumber * 2 - 1 &&
                  'bg-accent font-semibold'
              )}
            >
              {formatMove(white)}
            </button>
            {black && (
              <button
                onClick={() => goToMove(moveNumber * 2)}
                className={cn(
                  'flex-1 text-left px-2 py-1 rounded hover:bg-accent transition-colors',
                  currentMoveIndex === moveNumber * 2 &&
                    'bg-accent font-semibold'
                )}
              >
                {formatMove(black)}
              </button>
            )}
            {!black && <div className="flex-1" />}
          </div>
        ))}
      </ScrollArea>
    </div>
  );
}

export default MoveList;
