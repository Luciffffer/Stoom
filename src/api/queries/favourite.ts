import { favouriteKeys } from '@/api/keys/favourite.ts';
import { getAllFavouriteGamesOfUser } from '@/services/favourite/favouriteService.ts';

export const favouriteQueries = {
  all: (userId?: string, enabled?: boolean) =>
    ({
      queryKey: favouriteKeys.all,
      queryFn: () => {
        return getAllFavouriteGamesOfUser(userId);
      },
      enabled: enabled,
    }) as const,
};
