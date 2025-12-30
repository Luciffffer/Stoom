import type { Game } from '@/model/game';
import type { UseQueryOptions } from '@tanstack/react-query';
import { libraryKeys } from '@/api/keys/library.ts';
import {
  type LibrarySearchParams,
  searchLibrary,
} from '@/services/library/LibraryService.ts';

export const libraryQueries = {
  search: (
    params: LibrarySearchParams,
    options?: { enabled?: boolean }
  ): UseQueryOptions<Game[]> => ({
    queryKey: libraryKeys.search(params),
    queryFn: () => searchLibrary(params),
    enabled: options?.enabled ?? true,
  }),
};
