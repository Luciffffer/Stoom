import { useQuery } from '@tanstack/react-query';
import { userQueries } from '@/api/queries/user.ts';

export function useUser(id?: string) {
  return useQuery({
    ...userQueries.byId(id!),
    enabled: !!id,
  });
}
