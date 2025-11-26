import { Skeleton } from '@/components/ui/skeleton';
import type { Game } from '@/model/game';
import { Columns3 } from 'lucide-react';
import GameCard from './game-card';

interface GameListProps {
  allGames: Game[] | null;
  shouldShowSkeleton: boolean;
  title?: string;
}

function GameList({
  allGames: games,
  shouldShowSkeleton,
  title,
}: GameListProps) {
  return (
    <section className="max-w-7xl mx-auto">
      <div
        className="flex gap-3 items-center text-muted-foreground uppercase font-medium
            mb-3"
      >
        <Columns3 className="aspect-square w-5" />
        <h1>{title || 'All Games'}</h1>
      </div>
      <ul className="grid grid-cols-4 gap-3">
        {shouldShowSkeleton &&
          Array.from({ length: 8 }).map((_, index) => (
            <li key={index}>
              <Skeleton className="bg-muted rounded-lg aspect-video"></Skeleton>
            </li>
          ))}

        {!shouldShowSkeleton && games?.length === 0 && (
          <p className="text-center col-span-4 text-muted-foreground py-32">
            No games available.
          </p>
        )}

        {!shouldShowSkeleton &&
          games &&
          games.map(game => (
            <li key={game.id}>
              <GameCard game={game} />
            </li>
          ))}
      </ul>
    </section>
  );
}

export default GameList;
