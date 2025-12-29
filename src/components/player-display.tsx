import { useMatch } from '@/contexts/match/use-match';
import type { Player } from '../models/match-state';
import { Skeleton } from './ui/skeleton';
import { useCountdownTimer } from '@/hooks/use-countdown-timer';
import { Button } from './ui/button';
import { DoorOpen } from 'lucide-react';

interface PlayerDisplayProps {
  player: Player | null;
  isActive?: boolean;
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
  publishResign,
}: PlayerDisplayProps) {
  const { matchState } = useMatch();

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
              100 ELO
            </span>
          )}
        </div>
      </div>

      {/* Timer */}
      <div className="flex items-center gap-3">
        {publishResign && !player.isAi && (
          <Button onClick={publishResign} variant="outline" size="lg">
            <DoorOpen />
            <span className="hidden md:block">Resign</span>
          </Button>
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
    </div>
  );
}

export default PlayerDisplay;
