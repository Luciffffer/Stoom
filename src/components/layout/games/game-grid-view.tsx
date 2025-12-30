import { Skeleton } from '@/components/ui/skeleton.tsx';
import type { Game } from '@/model/game.ts';
import GameCard from '@/components/layout/games/game-card.tsx';

interface GameGridViewProps {
  games: Game[] | null;
  shouldShowSkeleton: boolean;
}

export default function GameGridView({
  games,
  shouldShowSkeleton,
}: GameGridViewProps) {
  return (
    <ul className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-3">
      {shouldShowSkeleton &&
        Array.from({ length: 8 }).map((_, i) => (
          <li key={i}>
            <Skeleton className="bg-muted rounded-lg aspect-video" />
          </li>
        ))}

      {!shouldShowSkeleton && games?.length === 0 && (
        <p className="text-center col-span-4 text-muted-foreground py-32">
          No games found.
        </p>
      )}

      {!shouldShowSkeleton &&
        games?.map(game => (
          <li key={game.id}>
            <GameCard game={game} />
          </li>
        ))}
    </ul>
  );
}
