import { Skeleton } from '@/components/ui/skeleton';
import type { Game } from '@/model/game';
import { Columns3, Gamepad2 } from 'lucide-react';
import GameCard from './game-card';
import EmptyStateMessage from '@/components/layout/empty-state-message.tsx';

interface FavouriteGameListProps {
  games: Game[] | null;
  isPrivate?: boolean;
  showTitle?: boolean;
  shouldShowSkeleton: boolean;
}

function FavouriteGameList({
  games,
  isPrivate = false,
  showTitle = true,
  shouldShowSkeleton,
}: FavouriteGameListProps) {
  return (
    <section className="max-w-7xl mx-auto">
      {showTitle && (
        <div className="flex gap-3 items-center text-muted-foreground uppercase font-medium mb-3">
          <Columns3 className="w-5 aspect-square" />
          <h1>Favourite Games</h1>
        </div>
      )}

      <ul className="flex gap-3 overflow-x-auto ">
        {/* Loading Skeleton */}
        {shouldShowSkeleton &&
          Array.from({ length: 4 }).map((_, index) => (
            <li key={index}>
              <Skeleton className="bg-muted rounded-lg aspect-video" />
            </li>
          ))}

        {/* Private state */}
        {!shouldShowSkeleton && isPrivate && (
          <p className="col-span-4 text-center text-muted-foreground py-32">
            This user’s favourite games are private.
          </p>
        )}

        {/* Empty state */}
        {!shouldShowSkeleton && !isPrivate && games?.length === 0 && (
          <EmptyStateMessage
            icon={Gamepad2}
            title="No Favourites Yet"
            description="Start adding games to your favourites to see them here."
          />
        )}

        {/* Games list */}
        {!shouldShowSkeleton &&
          !isPrivate &&
          games?.map(game => (
            <li
              key={game.id}
              className="flex-shrink-0 w-[33.333%] md:w-[33.333%] lg:w-[33.333%]"
            >
              <GameCard game={game} />
            </li>
          ))}
      </ul>
    </section>
  );
}

export default FavouriteGameList;
