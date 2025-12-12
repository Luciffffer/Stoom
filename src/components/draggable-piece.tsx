import { useDraggable } from '@dnd-kit/core';
import type { Piece, Square } from 'chess.js';
import { memo } from 'react';
import { getPieceImage } from '../lib/chess-utils';

interface DraggablePieceProps {
  piece: Piece;
  square: Square;
  canDrag: boolean;
}

const DraggablePiece = memo(function DraggablePiece({
  piece,
  square,
  canDrag,
}: DraggablePieceProps) {
  const { attributes, listeners, setNodeRef, isDragging } = useDraggable({
    id: square,
    disabled: !canDrag,
    data: { piece, square },
  });

  return (
    <img
      ref={setNodeRef}
      src={getPieceImage(piece)}
      className={`z-10 h-[85%] w-[85%] touch-none select-none transition-opacity duration-100
        ${canDrag ? 'cursor-grab active:cursor-grabbing' : 'cursor-default'}
        ${isDragging ? 'opacity-0' : 'opacity-100'}`}
      alt={`${piece.color}${piece.type}`}
      draggable={false}
      {...listeners}
      {...attributes}
    />
  );
});

export default DraggablePiece;
