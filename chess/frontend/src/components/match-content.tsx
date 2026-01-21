import { useMatch } from '@/contexts/match/use-match';
import Chessboard from '../components/chessboard';
import PlayerDisplay from '../components/player-display';
import LoadingChessboard from '@/components/loading-chessboard';
import { Chess } from 'chess.js';
import GameOverDialog from './game-over-dialog';

function MatchContent() {
  const { matchState, color, publishResignation } = useMatch();

  // Determine whose turn it is
  const game = matchState ? new Chess(matchState.fen) : null;
  const isWhiteTurn = game?.turn() === 'w';

  const topPlayer =
    color === 'WHITE' ? matchState?.blackPlayer : matchState?.whitePlayer;

  const bottomPlayer =
    color === 'WHITE' ? matchState?.whitePlayer : matchState?.blackPlayer;

  const isTopPlayerActive = color === 'WHITE' ? !isWhiteTurn : isWhiteTurn;
  const isBottomPlayerActive = !isTopPlayerActive;

  return (
    <div className="flex flex-col w-full gap-9 h-full">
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

      <PlayerDisplay player={topPlayer || null} isActive={isTopPlayerActive} />
      {matchState ? <Chessboard /> : <LoadingChessboard />}
      <PlayerDisplay
        player={bottomPlayer || null}
        isActive={isBottomPlayerActive}
        publishResign={publishResignation}
        isBottom
      />
      {matchState?.status === 'FINISHED' && <GameOverDialog />}
    </div>
  );
}

export default MatchContent;
