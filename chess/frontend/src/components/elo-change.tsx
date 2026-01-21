import type { Player } from '@/models/match-state';
import { Skeleton } from './ui/skeleton';
import { useEffect, useState } from 'react';

interface EloChangeProps {
  player?: Player;
}

export function EloChange({ player }: EloChangeProps) {
  const [displayElo, setDisplayElo] = useState(player?.startingElo || 0);

  useEffect(() => {
    if (!player || !player.eloDelta || !player.startingElo) {
      return;
    }

    const startElo = player.startingElo;
    const endElo = player.startingElo + player.eloDelta;
    const duration = 1500;
    const frameDuration = 1000 / 60;
    const totalFrames = Math.round(duration / frameDuration);
    let frame = 0;

    const counter = setInterval(() => {
      frame++;
      const progress = frame / totalFrames;
      // Easing function for smoother animation (ease-out)
      const easeOutProgress = 1 - Math.pow(1 - progress, 3);
      const currentElo = Math.round(
        startElo + (endElo - startElo) * easeOutProgress
      );

      setDisplayElo(currentElo);

      if (frame === totalFrames) {
        clearInterval(counter);
        setDisplayElo(endElo);
      }
    }, frameDuration);

    return () => clearInterval(counter);
  }, [player]);

  if (!player || !player.eloDelta || !player.startingElo) {
    return (
      <div className="flex justify-center">
        <Skeleton className="h-8! w-24! bg-muted-foreground/30" />
      </div>
    );
  }

  return (
    <div
      aria-description="Elo change"
      className="font-bold text-xl flex justify-center"
    >
      <span className="relative">
        {displayElo}
        <span
          className={`absolute left-[110%] text-sm font-medium 
            ${
              player.eloDelta > 0 ? 'text-green-500' : 'text-muted-foreground'
            }`}
        >
          {player.eloDelta > 0 ? `+${player.eloDelta}` : player.eloDelta}
        </span>
      </span>
    </div>
  );
}
