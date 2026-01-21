import {
  Carousel,
  CarouselContent,
  CarouselItem,
} from '@/components/ui/carousel';
import type { Game } from '@/model/game';
import AutoScroll from 'embla-carousel-auto-scroll';
import GameCard from '../games/game-card';
import { Skeleton } from '@/components/ui/skeleton';

interface HomeCarouselProps {
  games: Game[] | null;
  isLoading: boolean;
  isError: boolean;
}

function HomeCarousel({ games, isLoading, isError }: HomeCarouselProps) {
  while (games && games.length > 0 && games.length < 10) games.push(...games);

  return (
    <div className="px-6 my-24">
      <section aria-label="Top games" className="max-w-5xl w-full mx-auto">
        <Carousel
          plugins={[
            AutoScroll({
              stopOnMouseEnter: false,
              stopOnFocusIn: false,
              stopOnInteraction: false,
            }),
          ]}
          opts={{
            loop: true,
          }}
          className="relative mask-[linear-gradient(to_right,transparent,black_5%,black_95%,transparent)]"
        >
          <CarouselContent className="-ml-9">
            {!isLoading &&
              !isError &&
              games &&
              games.map((game, index) => (
                <CarouselItem key={game.id + index} className="basis-80 pl-9">
                  <GameCard game={game} variant="small" />
                </CarouselItem>
              ))}

            {(isLoading || isError) &&
              Array.from({ length: 10 }).map((_, index) => (
                <CarouselItem key={index} className="basis-80 pl-9">
                  <Skeleton className="bg-muted rounded-lg aspect-video" />
                </CarouselItem>
              ))}
          </CarouselContent>
        </Carousel>
      </section>
    </div>
  );
}

export default HomeCarousel;
