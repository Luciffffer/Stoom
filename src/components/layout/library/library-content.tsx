import { useGameFilter } from '@/context/game-filter';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useLibrarySearch } from '@/hooks/library/use-library-search.ts';
import { toast } from 'sonner';
import GameSearch from '@/components/layout/games/game-search.tsx';
import FavouriteGameList from '@/components/layout/games/favourite-game-list.tsx';
import CategoriesList from '@/components/layout/games/categories-list.tsx';
import GameList from '@/components/layout/games/game-list.tsx';
import { useFavouriteGames } from '@/hooks/favourite/use-favourite.ts';

export default function LibraryContent() {
  const { selectedCategories, searchQuery, sortOption, favourites } =
    useGameFilter();

  const { isInitialised, loggedInUser } = useContext(SecurityContext);

  const { games, isLoading, isError } = useLibrarySearch(
    {
      query: searchQuery,
      categories: selectedCategories,
      sort: sortOption,
      favouriteCategory: favourites,
    },
    {
      enabled: isInitialised,
    }
  );

  const {
    games: favouriteGames,
    isLoading: isLoadingFavourites,
    isError: isErrorFavourites,
  } = useFavouriteGames(loggedInUser?.id, !!loggedInUser?.id);

  if (isError || isErrorFavourites) {
    toast.error('Failed to load games. Please try again later.');
  }

  const onlineGames = games?.filter(game => game.online === true) ?? [];
  const offlineGames = games?.filter(game => game.online === false) ?? [];

  if (isError || isErrorFavourites) {
    toast.error('Failed to load library. Please try again later.');
  }

  return (
    <div className="px-6 mt-9 pb-24 flex flex-col gap-12 *:w-full">
      <div className="flex justify-between mx-auto max-w-7xl -mb-3">
        <h1 className="text-4xl font-bold tracking-wide">Library</h1>
        <GameSearch />
      </div>

      <FavouriteGameList
        games={favouriteGames ?? null}
        shouldShowSkeleton={
          isLoadingFavourites || isErrorFavourites || !isInitialised
        }
      />

      <CategoriesList loggedInUser={loggedInUser} />

      <GameList
        allGames={[...onlineGames, ...offlineGames]}
        showViewToggle={true}
        shouldShowSkeleton={isLoading || isError || !isInitialised}
        showStoreLink={true}
      />
    </div>
  );
}
