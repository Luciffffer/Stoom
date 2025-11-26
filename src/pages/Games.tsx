import { gameQueries } from '@/api/queries/game';
import FeaturedGame from '@/components/layout/games/featured-game';
import GameList from '@/components/layout/games/game-list';
import { Button } from '@/components/ui/button';
import {
  Carousel,
  CarouselContent,
  CarouselItem,
  CarouselNext,
  CarouselPrevious,
} from '@/components/ui/carousel';
import { Skeleton } from '@/components/ui/skeleton';
import { useQuery } from '@tanstack/react-query';
import { Blocks, Search } from 'lucide-react';
import { toast } from 'sonner';

function Games() {
  const { data: games, isLoading, isError } = useQuery(gameQueries.all());

  if (isError) {
    toast.error('Failed to load games. Please try again later.');
  }

  const gamesSortedByLastUpdated = games
    ? [...games].sort(
        (a, b) =>
          new Date(b.updatedAt).getTime() - new Date(a.updatedAt).getTime()
      )
    : [];

  const onlineGames =
    gamesSortedByLastUpdated?.filter(game => game.online === true) ?? [];
  const offlineGames =
    gamesSortedByLastUpdated?.filter(game => game.online === false) ?? [];

  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <div className="flex justify-between mx-auto max-w-7xl -mb-3">
        <h1 className="text-3xl font-bold">Games</h1>
        <Button variant="ghost" size="icon-lg">
          <Search className="w-6! h-6!" />
        </Button>
      </div>

      <FeaturedGame
        game={onlineGames[0] ?? null}
        shouldShowSkeleton={isLoading || isError}
      />

      <section className="max-w-7xl mx-auto">
        <div
          className="flex gap-3 items-center text-muted-foreground uppercase font-medium
            mb-3"
        >
          <Blocks className="aspect-square w-5" />
          <h1>Browse By Category</h1>
        </div>
        <Carousel
          opts={{
            align: 'start',
          }}
        >
          <CarouselContent>
            {Array.from({ length: 10 }).map((_, index) => (
              <CarouselItem
                key={index}
                className="md:basis-1/4 sm:basis-1/3 lg:basis-1/10"
              >
                <Skeleton className="bg-muted h-9 rounded-full"></Skeleton>
              </CarouselItem>
            ))}
          </CarouselContent>
          <CarouselNext className="xl:flex hidden" />
          <CarouselPrevious className="xl:flex hidden" />
        </Carousel>
      </section>

      <GameList
        allGames={[...onlineGames, ...offlineGames]}
        shouldShowSkeleton={isLoading || isError}
      />
    </div>
  );
}

export default Games;
