import type { Player } from '../models/match-state';

interface PlayerDisplayProps {
  player: Player | null;
}

function PlayerDisplay({ player }: PlayerDisplayProps) {
  if (!player) {
    return <div>Loading player...</div>;
  }

  return (
    <div className="h-min flex gap-3 items-center **:h-fit">
      {player.profilePictureUrl ? (
        <img
          src={player.profilePictureUrl}
          alt="Player"
          className="w-9 h-9 rounded-full object-cover object-center bg-gray-500 text-white"
        />
      ) : (
        <div
          className="bg-gray-500 h-9! w-9 rounded-full flex justify-center items-center text-white
            font-medium text-sm"
        >
          {player.displayName.slice(0, 1).toUpperCase()}
          {player.displayName.slice(1, 2)}
        </div>
      )}
      <div>
        <p className="font-medium -mb-1">{player.displayName}</p>
        {player.isAi ? (
          <span className="text-sm">AI Player</span>
        ) : (
          <span aria-label="Time left in seconds" className="text-sm">
            {player.secondsLeft} seconds
          </span>
        )}
      </div>
    </div>
  );
}

export default PlayerDisplay;
