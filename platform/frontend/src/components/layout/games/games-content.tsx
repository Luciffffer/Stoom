import { gameQueries } from '@/api/queries/game';
import { useQuery } from '@tanstack/react-query';
import { toast } from 'sonner';
import FeaturedGame from './featured-game';
import GameList from './game-list';
import { useGameFilter } from '@/context/game-filter';
import CategoriesList from './categories-list';
import GameSearch from './game-search';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';

function GamesContent() {
  const { selectedCategories, searchQuery, sortOption, favourites } =
    useGameFilter();

  const { isInitialised, loggedInUser } = useContext(SecurityContext);

  const {
    data: games,
    isLoading,
    isError,
  } = useQuery(
    gameQueries.search(
      {
        query: searchQuery,
        categories: selectedCategories,
        sort: sortOption,
        favouriteCategory: favourites,
      },
      {
        enabled: isInitialised,
      }
    )
  );

  if (isError) {
    toast.error('Failed to load games. Please try again later.');
  }

  const onlineGames = games?.filter(game => game.online === true) ?? [];
  const offlineGames = games?.filter(game => game.online === false) ?? [];

  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <div className="flex justify-between mx-auto max-w-7xl -mb-3">
        <h1 className="text-4xl font-bold tracking-wide">Store</h1>
        <GameSearch />
      </div>

      <FeaturedGame
        game={onlineGames[0] ?? null}
        shouldShowSkeleton={isLoading || isError || !isInitialised}
      />

      <CategoriesList loggedInUser={loggedInUser} />

      <GameList
        allGames={[...onlineGames, ...offlineGames]}
        shouldShowSkeleton={isLoading || isError || !isInitialised}
      />
    </div>
  );
}

export default GamesContent;
