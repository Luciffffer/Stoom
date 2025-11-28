import { Skeleton } from '@/components/ui/skeleton';
import type { Game } from '@/model/game';
import { Columns3 } from 'lucide-react';
import GameCard from './game-card';
import { useGameFilter } from '@/context/game-filter';
import { Button } from '@/components/ui/button';
import GameSort from './game-sort';

interface GameListProps {
  allGames: Game[] | null;
  shouldShowSkeleton: boolean;
}

function GameList({ allGames: games, shouldShowSkeleton }: GameListProps) {
  const { searchQuery, selectedCategories, clearFilters } = useGameFilter();

  return (
    <section className="max-w-7xl mx-auto">
      <div className="flex justify-between items-center">
        <div
          className="flex gap-3 items-center text-muted-foreground uppercase font-medium
              mb-3"
        >
          <Columns3 className="aspect-square w-5" />
          <h1>
            {searchQuery ? `Search Results for "${searchQuery}"` : 'All Games'}
          </h1>
        </div>
        <div className="flex items-center gap-3">
          {(selectedCategories.length > 0 || searchQuery) && (
            <Button variant="link" onClick={clearFilters}>
              Clear Filters
            </Button>
          )}
          <GameSort />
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
              <GameCard game={game} />
            </li>
          ))}
      </ul>
    </section>
  );
}

export default GameList;
