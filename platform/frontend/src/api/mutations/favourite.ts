import {
  markAsFavourite,
  unmarkAsFavourite,
} from '@/services/favourite/favouriteService.ts';

export const favouriteMutations = {
  create: () =>
    ({
      mutationFn: (gameId: string, userId: string) =>
        markAsFavourite(gameId, userId),
    }) as const,
  delete: () => ({
    mutationFn: (userId: string, gameId: string) =>
      unmarkAsFavourite(userId, gameId),
  }),
};
