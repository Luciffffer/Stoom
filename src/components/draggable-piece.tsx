import { useDraggable } from '@dnd-kit/core';
import type { Piece, Square } from 'chess.js';
import { memo, useLayoutEffect, useRef, useState } from 'react';
import { getPieceImage } from '../lib/chess-utils';

interface DraggablePieceProps {
  piece: Piece;
  square: Square;
  canDrag: boolean;
  animateFrom?: { x: number; y: number } | null;
}

const DraggablePiece = memo(function DraggablePiece({
  piece,
  square,
  canDrag,
  animateFrom,
}: DraggablePieceProps) {
  const { attributes, listeners, setNodeRef, isDragging } = useDraggable({
    id: square,
    disabled: !canDrag,
    data: { piece, square },
  });

  const [isAnimating, setIsAnimating] = useState(false);
  const prevAnimateFromRef = useRef<{ x: number; y: number } | null>(null);

  // Use layout effect to set initial position before paint
  useLayoutEffect(() => {
    if (animateFrom && animateFrom !== prevAnimateFromRef.current) {
      prevAnimateFromRef.current = animateFrom;
      setIsAnimating(true);

      // Clear animation after it completes
      const timeout = setTimeout(() => {
        setIsAnimating(false);
        prevAnimateFromRef.current = null;
      }, 150);

      return () => clearTimeout(timeout);
    }
  }, [animateFrom]);

  const transform =
    isAnimating && animateFrom
      ? `translate(${animateFrom.x}px, ${animateFrom.y}px)`
      : undefined;

  return (
    <img
      ref={setNodeRef}
      src={getPieceImage(piece)}
      className={`z-10 h-[85%] w-[85%] touch-none select-none
        ${canDrag ? 'cursor-grab active:cursor-grabbing' : 'cursor-default'}
        ${isDragging ? 'opacity-0' : 'opacity-100'}`}
      style={
        {
          transform: isAnimating ? undefined : transform,
          transition: 'transform 150ms ease-out',
          // Start from offset position, animate to normal
          '--start-x': animateFrom ? `${animateFrom.x}px` : '0px',
          '--start-y': animateFrom ? `${animateFrom.y}px` : '0px',
        } as React.CSSProperties
      }
      alt={`${piece.color}${piece.type}`}
      draggable={false}
      {...listeners}
      {...attributes}
    />
  );
});

export default DraggablePiece;
