import { getAllFriendRequests } from '@/services/friendRequestService.ts';
import { friendRequestKeys } from '@/api/keys/friendRequest.ts';

export const friendRequestQueries = {
  incoming: (userId: string | null) =>
    ({
      queryKey: friendRequestKeys.incoming(userId),
      // The 'enabled: !!userId' flag guarantees this function is ONLY called when userId is truthy (a string).
      queryFn: () => {
        return getAllFriendRequests(userId as string);
      },
      enabled: !!userId,
    }) as const,
};
