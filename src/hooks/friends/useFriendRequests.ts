import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { friendRequestQueries } from '@/api/queries/friendRequest.ts';
import { respondToFriendRequest } from '@/services/friend/friendRequestService.ts';
import { friendRequestKeys } from '@/api/keys/friendRequest.ts';
import { friendKeys } from '@/api/keys/friend.ts';

export function useReceivedFriendRequests() {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id ?? null;

  const query = useQuery(friendRequestQueries.received(userId));

  const { data: requests, ...restQuery } = query;

  return {
    ...restQuery,
    requests,
  };
}

export function useSentFriendRequests() {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id ?? null;

  const query = useQuery(friendRequestQueries.sent(userId));

  const { data: requests, ...restQuery } = query;

  return {
    ...restQuery,
    requests,
  };
}

export function useRespondFriendRequest() {
  const queryClient = useQueryClient();

  return useMutation<
    void,
    unknown,
    { requestId: string; status: 'ACCEPTED' | 'REJECTED' }
  >({
    mutationFn: ({ requestId, status }) =>
      respondToFriendRequest(requestId, status),

    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: friendRequestKeys.all });
      queryClient.invalidateQueries({ queryKey: friendKeys.all });
    },
  });
}