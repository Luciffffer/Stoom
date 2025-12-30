import { Skeleton } from '@/components/ui/skeleton';
import type { Game } from '@/model/game';
import GameListCard from '@/components/layout/games/game-list-card.tsx';

interface GameListViewProps {
  games: Game[] | null;
  shouldShowSkeleton: boolean;
}

export default function GameListView({
  games,
  shouldShowSkeleton,
}: GameListViewProps) {
  return (
    <ul className="flex flex-col gap-3">
      {shouldShowSkeleton &&
        Array.from({ length: 6 }).map((_, i) => (
          <li key={i}>
            <Skeleton className="bg-muted rounded-lg w-full h-23" />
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
            <GameListCard game={game} />
          </li>
        ))}
      {!shouldShowSkeleton &&
        games?.map(game => (
          <li key={game.id}>
            <GameListCard game={game} />
          </li>
        ))}
      {!shouldShowSkeleton &&
        games?.map(game => (
          <li key={game.id}>
            <GameListCard game={game} />
          </li>
        ))}
      {!shouldShowSkeleton &&
        games?.map(game => (
          <li key={game.id}>
            <GameListCard game={game} />
          </li>
        ))}
    </ul>
  );
}
