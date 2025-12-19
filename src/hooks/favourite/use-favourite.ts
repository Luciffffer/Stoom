import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { gameKeys } from '@/api/keys/game';
import {
  markAsFavourite,
  unmarkAsFavourite,
} from '@/services/favourite/favouriteService.ts';
import { favouriteQueries } from '@/api/queries/favourite.ts';

export function useMarkAsFavourite() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ userId, gameId }: { userId: string; gameId: string }) =>
      markAsFavourite(userId, gameId),

    onSuccess: (_, { gameId }) => {
      queryClient.invalidateQueries({
        queryKey: gameKeys.byId(gameId),
      });

      queryClient.invalidateQueries({
        queryKey: gameKeys.all,
      });
    },
  });
}

export function useUnmarkAsFavourite() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ userId, gameId }: { userId: string; gameId: string }) =>
      unmarkAsFavourite(userId, gameId),

    onSuccess: (_, { gameId }) => {
      queryClient.invalidateQueries({ queryKey: gameKeys.byId(gameId) });
      queryClient.invalidateQueries({ queryKey: gameKeys.all });
    },
  });
}

export function useFavouriteGames(userId?: string) {
  const { data: games, ...restQuery } = useQuery(favouriteQueries.all(userId));

  return {
    ...restQuery,
    games,
  };
}
