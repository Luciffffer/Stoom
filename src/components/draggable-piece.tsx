import { useDraggable } from '@dnd-kit/core';
import type { Piece, Square } from 'chess.js';
import { memo } from 'react';
import { getPieceImage } from '../lib/chess-utils';
import { useChessboard } from '@/contexts/chessboard';

interface DraggablePieceProps {
  piece: Piece;
  square: Square;
}

const DraggablePiece = memo(function DraggablePiece({
  piece,
  square,
}: DraggablePieceProps) {
  const { canDrag, lastMove } = useChessboard();
  const canDragPiece = canDrag(square);

  const { attributes, listeners, setNodeRef, isDragging } = useDraggable({
    id: square,
    disabled: !canDragPiece,
    data: { piece, square },
  });

  // Check if the piece is part of the last move "to"
  const isLastMoveTo = lastMove?.to === square;

  return (
    <img
      ref={setNodeRef}
      src={getPieceImage(piece)}
      className={`z-10 h-[85%] w-[85%] touch-none select-none
        ${
          canDragPiece ? 'cursor-grab active:cursor-grabbing' : 'cursor-default'
        }
        ${isDragging ? 'opacity-0' : 'opacity-100'}
        ${isLastMoveTo && lastMove.isPending ? 'animate-pulse' : ''}`}
      alt={`${piece.color}${piece.type}`}
      draggable={false}
      {...listeners}
      {...attributes}
    />
  );
});

export default DraggablePiece;
