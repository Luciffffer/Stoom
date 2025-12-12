import { memo } from 'react';
import type { Piece, Square } from 'chess.js';
import DraggablePiece from './draggable-piece';

interface ChessPieceProps {
  piece: Piece;
  square: Square;
  canDrag: boolean;
}

const ChessPiece = memo(
  function ChessPiece({ piece, square, canDrag }: ChessPieceProps) {
    return <DraggablePiece piece={piece} square={square} canDrag={canDrag} />;
  },
  (prevProps, nextProps) => {
    return (
      prevProps.piece.type === nextProps.piece.type &&
      prevProps.piece.color === nextProps.piece.color &&
      prevProps.square === nextProps.square &&
      prevProps.canDrag === nextProps.canDrag
    );
  }
);

export default ChessPiece;
