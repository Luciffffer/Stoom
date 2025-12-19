import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { gameKeys } from '@/api/keys/game';
import {
  markAsFavourite,
  unmarkAsFavourite,
} from '@/services/favourite/favouriteService.ts';
import { favouriteQueries } from '@/api/queries/favourite.ts';
import axios from 'axios';
import type { Game } from '@/model/game.ts';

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

export function useFavouriteGames(userId?: string, enabled: boolean = true) {
  const {
    data: games,
    error,
    isError,
    isLoading,
    ...rest
  } = useQuery<Game[], Error>({
    ...favouriteQueries.all(userId),
    retry: (_, error) => {
      // don't retry if 400 or 403 (private)
      if (axios.isAxiosError(error)) {
        const status = error.response?.status;
        return status !== 400 && status !== 403;
      }
      return true;
    },
    enabled: enabled,
  });

  const isPrivate =
    isError &&
    axios.isAxiosError(error) &&
    (error.response?.status === 400 || error.response?.status === 403);

  return {
    games: isPrivate ? [] : games, // empty array for private
    isLoading,
    isError: isError && !isPrivate, // only treat real errors as error
    isPrivate,
    ...rest,
  };
}
