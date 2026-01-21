import { DragOverlay } from '@dnd-kit/core';
import type { Piece } from 'chess.js';
import { getPieceImage } from '../lib/chess-utils';

interface PieceDragOverlayProps {
  piece: Piece | null;
  squareSize: number;
}

function PieceDragOverlay({ piece, squareSize }: PieceDragOverlayProps) {
  if (!piece) return null;

  return (
    <DragOverlay
      dropAnimation={{
        duration: 200,
        easing: 'cubic-bezier(0.18, 0.67, 0.6, 1.22)',
      }}
      style={{
        cursor: 'grabbing',
      }}
    >
      <img
        src={getPieceImage(piece)}
        className="cursor-grabbing pointer-events-none"
        style={{
          width: squareSize * 0.8,
          height: squareSize * 0.8,
          filter: 'drop-shadow(0 4px 8px rgba(0, 0, 0, 0.3))',
        }}
        alt={`${piece.color}${piece.type}`}
      />
    </DragOverlay>
  );
}

export default PieceDragOverlay;
