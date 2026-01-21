import { type PropsWithChildren } from 'react';
import { GameFilterContext } from './context';
import { useSearchParams } from 'react-router';

export function GameFilterProvider({ children }: PropsWithChildren) {
  const [searchParams, setSearchParams] = useSearchParams();

  const selectedCategories = searchParams.getAll('category');
  const searchQuery = searchParams.get('search') || '';
  const sortOption = searchParams.get('sort') || '';
  const favourites = searchParams.get('favourites') === 'true';

  const updateParams = (updates: Record<string, string | string[] | null>) => {
    setSearchParams(prev => {
      const newParams = new URLSearchParams(prev);

      Object.entries(updates).forEach(([key, value]) => {
        if (
          value === null ||
          value === '' ||
          (Array.isArray(value) && value.length === 0)
        ) {
          newParams.delete(key);
        } else if (Array.isArray(value)) {
          newParams.delete(key);
          value.forEach(v => newParams.append(key, v));
        } else {
          newParams.set(key, value);
        }
      });

      return newParams;
    });
  };

  const toggleCategory = (category: string) => {
    const newCategories = selectedCategories.includes(category)
      ? selectedCategories.filter(c => c !== category)
      : [...selectedCategories, category];

    updateParams({ category: newCategories });
  };

  const setSearchQuery = (query: string) => {
    updateParams({ search: query });
  };

  const setSortOption = (option: string) => {
    updateParams({ sort: option });
  };

  const setFavourites = (favourites: boolean) => {
    updateParams({ favourites: favourites ? 'true' : null });
  };

  const clearFilters = () => {
    setSearchParams(new URLSearchParams());
  };

  return (
    <GameFilterContext.Provider
      value={{
        selectedCategories,
        toggleCategory,
        clearFilters,
        searchQuery,
        setSearchQuery,
        sortOption,
        setSortOption,
        favourites,
        setFavourites,
      }}
    >
      {children}
    </GameFilterContext.Provider>
  );
}
