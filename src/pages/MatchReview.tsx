// src/pages/MatchReview.tsx
import { useParams } from 'react-router';
import {
  ReviewMatchProvider,
  type ReviewMatchContextValue,
} from '@/contexts/match-review';
import PlayerDisplay from '@/components/player-display';
// import ReviewControls from '@/components/review-controls';
import MoveList from '@/components/move-list';
import { Chess } from 'chess.js';
import GameOverDialog from '@/components/game-over-dialog';
import { useEffect } from 'react';
import { useMatch } from '@/contexts/match';
import LoadingChessboard from '@/components/loading-chessboard';
import Chessboard from '@/components/chessboard';
import ReviewControls from '@/components/review-controls';

function MatchReviewContent() {
  const { matchState, isLoading, color, goToNextMove, goToPreviousMove } =
    useMatch() as ReviewMatchContextValue;

  // Keyboard navigation
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'ArrowRight') {
        goToNextMove();
      } else if (e.key === 'ArrowLeft') {
        goToPreviousMove();
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [goToNextMove, goToPreviousMove]);

  const game = matchState ? new Chess(matchState.fen) : null;
  const isWhiteTurn = game?.turn() === 'w';

  const topPlayer =
    color === 'WHITE' ? matchState?.blackPlayer : matchState?.whitePlayer;
  const bottomPlayer =
    color === 'WHITE' ? matchState?.whitePlayer : matchState?.blackPlayer;

  const isTopPlayerActive = color === 'WHITE' ? !isWhiteTurn : isWhiteTurn;
  const isBottomPlayerActive = !isTopPlayerActive;

  return (
    <div className="grid grid-cols-4 w-full gap-9 h-full">
      {/* Background video */}
      <video
        autoPlay
        loop
        muted
        playsInline
        className="absolute inset-0 w-full h-full object-cover -z-10 opacity-30"
      >
        <source src="/play/blitz-chess/videos/bg.mov" type="video/mp4" />
      </video>

      <div className="col-span-3 flex flex-col gap-9">
        <PlayerDisplay
          player={topPlayer || null}
          isActive={isTopPlayerActive}
        />
        {matchState ? <Chessboard /> : <LoadingChessboard />}
        <PlayerDisplay
          player={bottomPlayer || null}
          isActive={isBottomPlayerActive}
          isBottom
        />
        <ReviewControls />
      </div>

      <aside className="col-span-1 backdrop-blur rounded-lg p-4">
        <MoveList />
      </aside>

      {!isLoading && matchState?.status === 'FINISHED' && <GameOverDialog />}
    </div>
  );
}

function MatchReviewPage() {
  const { ticket } = useParams();

  if (!ticket) {
    return <div>Invalid ticket ID</div>;
  }

  return (
    <ReviewMatchProvider ticket={ticket}>
      <MatchReviewContent />
    </ReviewMatchProvider>
  );
}

export default MatchReviewPage;
