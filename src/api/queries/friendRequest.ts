import {
  getAllReceivedFriendRequests,
  getAllSentFriendRequests,
} from '@/services/friend/friendRequestService.ts';
import { friendRequestKeys } from '@/api/keys/friendRequest.ts';


export const friendRequestQueries = {
  received: (userId: string | null) =>
    ({
      queryKey: friendRequestKeys.received(userId),
      // The 'enabled: !!userId' flag guarantees this function is ONLY called when userId is truthy (a string).
      queryFn: () => {
        return getAllReceivedFriendRequests(userId as string);
      },
      enabled: !!userId,
    }) as const,
  sent: (userId: string | null) =>
    ({
      queryKey: friendRequestKeys.sent(userId),
      // The 'enabled: !!userId' flag guarantees this function is ONLY called when userId is truthy (a string).
      queryFn: () => {
        return getAllSentFriendRequests(userId as string);
      },
      enabled: !!userId,
    }) as const,
};
