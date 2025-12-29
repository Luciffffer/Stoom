import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import type { Color } from 'chess.js';
import { getPieceImage } from '@/lib/chess-utils';

interface PromotionDialogProps {
  isOpen: boolean;
  color: Color;
  onSelect: (piece: 'q' | 'r' | 'b' | 'n') => void;
  onCancel: () => void;
}

const PROMOTION_PIECES = ['q', 'r', 'b', 'n'] as const;

function PromotionDialog({
  isOpen,
  color,
  onSelect,
  onCancel,
}: PromotionDialogProps) {
  return (
    <Dialog open={isOpen} onOpenChange={open => !open && onCancel()}>
      <DialogContent className="sm:max-w-xs border-foreground/30">
        <DialogHeader>
          <DialogTitle>Promote Pawn</DialogTitle>
        </DialogHeader>
        <div className="grid grid-cols-4 gap-2 my-4">
          {PROMOTION_PIECES.map(pieceType => (
            <button
              key={pieceType}
              onClick={() => onSelect(pieceType)}
              className="aspect-square p-2 rounded-lg hover:bg-accent transition-colors cursor-pointer"
            >
              <img
                src={getPieceImage({ type: pieceType, color })}
                alt={pieceType}
                className="w-full h-full"
              />
            </button>
          ))}
        </div>
      </DialogContent>
    </Dialog>
  );
}

export default PromotionDialog;
