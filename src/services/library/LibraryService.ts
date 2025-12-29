import type { Game } from '@/model/game.ts';
import api from '@/lib/api.ts';

export type LibrarySearchParams = {
  query?: string;
  categories?: string[];
  sort?: string;
  favouriteCategory?: boolean;
};

export async function searchLibrary(
  params: LibrarySearchParams
): Promise<Game[]> {
  const { data } = await api.get<Game[]>('/library/games/search', {
    params,
  });

  return data;
}
