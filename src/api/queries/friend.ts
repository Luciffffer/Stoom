import { friendKeys } from '@/api/keys/friend.ts';
import { getAllFriends } from '@/services/friend/friendService.ts';

export const friendQueries = {
  all: (userId: string | null) =>
    ({
      queryKey: friendKeys.list(userId),
      // The 'enabled: !!userId' flag guarantees this function is ONLY called when userId is truthy (a string).
      queryFn: () => {
        return getAllFriends(userId as string);
      },
      enabled: !!userId,
    }) as const,
};
