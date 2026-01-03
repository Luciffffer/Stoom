import { categoryQueries } from '@/api/queries/categories';
import { Button } from '@/components/ui/button';
import {
  Carousel,
  CarouselContent,
  CarouselItem,
  CarouselNext,
  CarouselPrevious,
} from '@/components/ui/carousel';
import { Skeleton } from '@/components/ui/skeleton';
import { useGameFilter } from '@/context/game-filter/hook';
import { toSentenceCase } from '@/lib/strings';
import { useQuery } from '@tanstack/react-query';
import { Blocks, Check, HeartIcon } from 'lucide-react';
import { toast } from 'sonner';
import type { User } from '@/model/user.ts';

interface CategoriesListProps {
  loggedInUser?: User;
}

function CategoriesList({ loggedInUser }: CategoriesListProps) {
  const {
    data: categories,
    isLoading,
    isError,
  } = useQuery(categoryQueries.all());

  const { selectedCategories, toggleCategory, favourites, setFavourites } =
    useGameFilter();

  if (isError) {
    return toast.error('Failed to load categories. Please try again later.');
  }

  // Sort categories (selected first, then alphabetically)
  const sortedCategories = categories
    ? [...categories].sort((a, b) => {
        const aSelected = selectedCategories.includes(a);
        const bSelected = selectedCategories.includes(b);

        if (aSelected && !bSelected) return -1;
        if (!aSelected && bSelected) return 1;

        return a.localeCompare(b);
      })
    : [];

  return (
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
          {(isLoading || isError) &&
            Array.from({ length: 10 }).map((_, index) => (
              <CarouselItem key={index} className="basis-36">
                <Skeleton className="bg-muted h-9 rounded-full"></Skeleton>
              </CarouselItem>
            ))}

          {loggedInUser && (
            <CarouselItem key={'favourites'} className="basis-42">
              <Button
                variant="outline"
                className={`rounded-full w-full h-9 ${
                  favourites ? 'border-primary/50!' : ''
                }`}
                onClick={() => setFavourites(!favourites)}
                aria-checked={favourites}
              >
                {favourites && <Check />}
                <HeartIcon className="text-destructive" />
                {toSentenceCase('favourites')}
              </Button>
            </CarouselItem>
          )}

          {sortedCategories &&
            sortedCategories.map(category => {
              const isSelected = selectedCategories.includes(category);

              return (
                <CarouselItem key={category} className="basis-36">
                  <Button
                    variant="outline"
                    className={`rounded-full w-full h-9 ${
                      isSelected ? 'border-primary/50!' : ''
                    }`}
                    onClick={() => toggleCategory(category)}
                    aria-checked={isSelected}
                  >
                    {isSelected && <Check />}
                    {toSentenceCase(category)}
                  </Button>
                </CarouselItem>
              );
            })}
        </CarouselContent>
        <CarouselNext className="min-[1413px]:flex hidden" />
        <CarouselPrevious className="min-[1413px]:flex hidden" />
      </Carousel>
    </section>
  );
}

export default CategoriesList;
