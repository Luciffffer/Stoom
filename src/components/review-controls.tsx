import { useMatch } from '@/contexts/match';
import { Button } from './ui/button';
import { ChevronLeft, ChevronRight, SkipBack, SkipForward } from 'lucide-react';
import type { ReviewMatchContextValue } from '@/contexts/match-review';

function ReviewControls() {
  const {
    goToPreviousMove,
    goToNextMove,
    goToStart,
    goToEnd,
    canGoPrevious,
    canGoNext,
    currentMoveIndex,
    totalMoves,
  } = useMatch() as ReviewMatchContextValue;

  return (
    <div className="flex flex-col gap-4 rounded-lg -mt-4 lg:-mt-20">
      <div className="flex items-center justify-center gap-2">
        <Button
          variant="outline"
          size="icon"
          onClick={goToStart}
          disabled={!canGoPrevious}
          title="Go to start"
        >
          <SkipBack className="h-4 w-4" />
        </Button>

        <Button
          variant="outline"
          size="icon"
          onClick={goToPreviousMove}
          disabled={!canGoPrevious}
          title="Previous move"
        >
          <ChevronLeft className="h-4 w-4" />
        </Button>

        <div className="min-w-[120px] text-center">
          <span className="text-sm font-medium">
            Move {currentMoveIndex} / {totalMoves}
          </span>
        </div>

        <Button
          variant="outline"
          size="icon"
          onClick={goToNextMove}
          disabled={!canGoNext}
          title="Next move"
        >
          <ChevronRight className="h-4 w-4" />
        </Button>

        <Button
          variant="outline"
          size="icon"
          onClick={goToEnd}
          disabled={!canGoNext}
          title="Go to end"
        >
          <SkipForward className="h-4 w-4" />
        </Button>
      </div>

      <div className="text-xs text-muted-foreground text-center">
        Use arrow keys: ← → to navigate
      </div>
    </div>
  );
}

export default ReviewControls;
