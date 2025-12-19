import { Skeleton } from '@/components/ui/skeleton';
import type { Game } from '@/model/game';
import { Columns3 } from 'lucide-react';
import GameCard from './game-card';

interface FavouriteGameListProps {
  games: Game[] | null;
  shouldShowSkeleton: boolean;
}

function FavouriteGameList({
  games: games,
  shouldShowSkeleton,
}: FavouriteGameListProps) {
  if (!games || games.length === 0) {
    return null;
  }
  return (
    <section className="max-w-7xl mx-auto">
      <div className="flex justify-between items-center mb-3">
        <div className="flex gap-3 items-center text-muted-foreground uppercase font-medium">
          <Columns3 className="aspect-square w-5" />
          <h1>Favourite Games</h1>
        </div>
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
            No games found.
          </p>
        )}

        {!shouldShowSkeleton &&
          games &&
          games.map(game => (
            <li key={game.id}>
              <GameCard game={game} key={game.id} />
            </li>
          ))}
      </ul>
    </section>
  );
}

export default FavouriteGameList;
