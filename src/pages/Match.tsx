import { useParams } from 'react-router';
import Chessboard from '../components/chessboard';
import { usePlay } from '../hooks/use-play';
import PlayerDisplay from '../components/player-display';

function MatchPage() {
  const { ticket } = useParams();
  const { matchState, color, publishMove } = usePlay({ ticket: ticket! });

  const topPlayer =
    color === 'WHITE' ? matchState?.blackPlayer : matchState?.whitePlayer;

  const bottomPlayer =
    color === 'WHITE' ? matchState?.whitePlayer : matchState?.blackPlayer;

  return (
    <div className="flex flex-col w-full gap-9 h-full">
      {!matchState && (
        <div className="flex justify-center items-center">
          Loading match state...
        </div>
      )}
      {matchState && (
        <>
          <PlayerDisplay player={topPlayer || null} />
          <Chessboard
            onMove={publishMove}
            matchState={matchState}
            color={color}
          />
          <PlayerDisplay player={bottomPlayer || null} />
        </>
      )}
    </div>
  );
}

export default MatchPage;
