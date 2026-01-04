import { useMatch } from '@/contexts/match/use-match';
import type { Player } from '../models/match-state';
import { Skeleton } from './ui/skeleton';
import { useCountdownTimer } from '@/hooks/use-countdown-timer';
import ResignButton from './resign-button';

interface PlayerDisplayProps {
  player: Player | null;
  isActive?: boolean;
  isBottom?: boolean;
  publishResign?: () => void;
}

function formatTime(seconds: number): string {
  const mins = Math.floor(seconds / 60);
  const secs = seconds % 60;
  return `${mins}:${secs.toString().padStart(2, '0')}`;
}

function PlayerDisplay({
  player,
  isActive = false,
  isBottom = false,
  publishResign,
}: PlayerDisplayProps) {
  const { matchState, color } = useMatch();

  const timeRemaining = useCountdownTimer({
    deadline: matchState?.deadlineForNextMove
      ? new Date(matchState.deadlineForNextMove)
      : null,
  });

  if (!player) {
    return (
      <div className="flex justify-between items-center">
        <div className="flex gap-3 items-start **:h-fit">
          <Skeleton className="w-9! h-9! rounded-full" />
          <div className="p-1">
            <Skeleton className="h-5! w-24! mb-1" />
          </div>
        </div>

        {/* Timer */}
        <div>
          <Skeleton className="h-10! w-36!" />
        </div>
      </div>
    );
  }

  const playerColor: 'WHITE' | 'BLACK' = isBottom
    ? color ?? 'WHITE'
    : color === 'WHITE'
    ? 'BLACK'
    : 'WHITE';

  const displayTime =
    isActive && timeRemaining !== null && timeRemaining !== undefined
      ? timeRemaining
      : player.secondsLeft;

  return (
    <div className="flex justify-between items-center">
      <div className="h-min flex gap-3 items-center **:h-fit">
        {player.profilePictureUrl ? (
          <img
            src={player.profilePictureUrl}
            alt="Player"
            className="w-9! h-9! rounded-full object-cover object-center bg-gray-500 text-white"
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
              {player.elo} Elo
            </span>
          )}
        </div>
      </div>

      {/* Timer */}
      {matchState?.status === 'IN_PROGRESS' && (
        <div className="flex items-center gap-3">
          {publishResign && !player.isAi && (
            <ResignButton onResign={publishResign} />
          )}
          <div
            className={`text-xl font-bold px-4 h-9 w-20 flex justify-center items-center rounded ${
              isActive
                ? 'bg-foreground text-background'
                : 'bg-muted text-muted-foreground'
            } ${
              isActive && displayTime !== null && displayTime <= 30
                ? 'bg-red-500/50 text-white'
                : ''
            }`}
          >
            {player.isAi && !isActive ? 'AI' : formatTime(displayTime)}
          </div>
        </div>
      )}

      {/* Finished match result */}
      {matchState?.status === 'FINISHED' &&
        matchState.matchResult &&
        (() => {
          let resultText = 'Draw';
          if (!matchState.matchResult.draw) {
            resultText =
              matchState.matchResult.winner === playerColor ? 'Win' : 'Loss';
          }
          return (
            <div
              className={`font-bold px-4 h-9 w-20 flex justify-center items-center rounded text-foreground ${
                resultText === 'Win'
                  ? 'bg-primary/50'
                  : resultText === 'Loss'
                  ? 'bg-red-500/50'
                  : 'bg-muted'
              }`}
            >
              {resultText}
            </div>
          );
        })()}
    </div>
  );
}

export default PlayerDisplay;
