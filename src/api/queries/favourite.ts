import { favouriteKeys } from '@/api/keys/favourite.ts';
import { getAllFavouriteGamesOfUser } from '@/services/favourite/favouriteService.ts';

export const favouriteQueries = {
  all: (userId?: string) =>
    ({
      queryKey: favouriteKeys.all,
      queryFn: () => {
        return getAllFavouriteGamesOfUser(userId);
      },
      enabled: !!userId,
    }) as const,
};
