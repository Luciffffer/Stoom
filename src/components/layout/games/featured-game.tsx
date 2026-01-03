import { Skeleton } from '@/components/ui/skeleton';
import { useGameFilter } from '@/context/game-filter/hook';
import { toSentenceCase } from '@/lib/strings';
import type { Game } from '@/model/game';
import { HeartIcon, LayoutDashboard } from 'lucide-react';
import { Link } from 'react-router';
import { Badge } from '@/components/ui/badge.tsx';

interface FeaturedGameProps {
  game: Game | null;
  shouldShowSkeleton: boolean;
}

function FeaturedGame({ game, shouldShowSkeleton }: FeaturedGameProps) {
  const { selectedCategories, searchQuery } = useGameFilter();

  if (
    (!game && !shouldShowSkeleton) ||
    selectedCategories.length > 0 ||
    searchQuery
  ) {
    return null;
  }

  return (
    <section className="max-w-7xl mx-auto">
      <div
        className="flex gap-3 items-center text-muted-foreground uppercase font-medium
            mb-3"
      >
        <LayoutDashboard className="aspect-square w-5" />
        <h1>Featured Game</h1>
      </div>
      {shouldShowSkeleton && (
        <div className="grid grid-cols-5 gap-3">
          <>
            <Skeleton className="aspect-16/5 bg-muted rounded-lg col-span-4"></Skeleton>
            <div className="grid grid-rows-2 gap-3">
              <Skeleton className="bg-muted rounded-lg"></Skeleton>
              <Skeleton className="bg-muted rounded-lg"></Skeleton>
            </div>
          </>
        </div>
      )}

      {game && !shouldShowSkeleton && (
        <Link
          to={`/store/${game.id}`}
          className="grid grid-cols-1 md:grid-cols-5 gap-3"
        >
          <div className="relative aspect-16/5 rounded-lg col-span-4 overflow-hidden">
            <img
              src={game.gameSpecs.bannerImageUrl}
              alt={game.gameSpecs.title}
              className="bg-muted"
            />
            {game.isFavourite && (
              <>
                <Badge
                  className="absolute top-3 left-3 h-9 w-9"
                  variant="destructive"
                >
                  <HeartIcon className="w-6! h-6!" />
                </Badge>
              </>
            )}
            <ul className="absolute left-3 bottom-3 max-w-full flex gap-3 flex-wrap">
              {game.gameSpecs.categories.slice(0, 3).map(category => (
                <li
                  key={category}
                  className="border shadow-xs px-4 rounded-full h-8 flex items-center text-sm font-medium 
                        hover:text-accent-foreground bg-input/30 border-input"
                >
                  {toSentenceCase(category)}
                </li>
              ))}
            </ul>
          </div>
          <div className="grid-rows-2 gap-3 hidden md:grid">
            <img
              className="bg-muted rounded-lg h-full object-cover"
              src={game.gameSpecs.screenshotUrls[0]}
            />
            <img
              className="bg-muted rounded-lg h-full object-cover"
              src={game.gameSpecs.screenshotUrls[1]}
            />
          </div>
        </Link>
      )}
    </section>
  );
}

export default FeaturedGame;
