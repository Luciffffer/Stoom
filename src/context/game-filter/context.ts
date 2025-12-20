import { createContext } from 'react';

export interface GameFilterContext {
  selectedCategories: string[];
  toggleCategory: (category: string) => void;
  clearFilters: () => void;
  searchQuery: string;
  setSearchQuery: (query: string) => void;
  sortOption: string;
  setSortOption: (option: string) => void;
  favourites: boolean;
  setFavourites: (favourites: boolean) => void;
}

export const GameFilterContext = createContext<GameFilterContext | undefined>(
  undefined
);
