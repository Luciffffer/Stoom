import type { LibrarySearchParams } from '@/services/library/LibraryService.ts';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useQuery } from '@tanstack/react-query';
import { libraryQueries } from '@/api/queries/library.ts';

export function useLibrarySearch(
  params: LibrarySearchParams,
  options?: { enabled?: boolean }
) {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id ?? null;

  const query = useQuery(
    libraryQueries.search(params, {
      enabled: options?.enabled ?? Boolean(userId),
    })
  );

  const { data: games, ...restQuery } = query;

  return {
    ...restQuery,
    games,
  };
}
