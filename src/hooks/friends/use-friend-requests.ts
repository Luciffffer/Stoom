import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { friendRequestQueries } from '@/api/queries/friendRequest.ts';
import { cancelFriendRequest, respondToFriendRequest, sendFriendRequest } from '@/services/friend/friendRequestService.ts';
import { friendRequestKeys } from '@/api/keys/friendRequest.ts';
import { friendKeys } from '@/api/keys/friend.ts';
import { toast } from 'sonner';
import type { FriendRequest } from '@/model/friendRequest.ts';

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

    onSuccess: (_, variables) => {
      toast.success(variables.status === 'ACCEPTED' ? 'Friend request accepted!' : 'Friend request rejected.');
      queryClient.invalidateQueries({ queryKey: friendRequestKeys.all });
      queryClient.invalidateQueries({ queryKey: friendKeys.all });
    },
  });
}

export function useCancelFriendRequest() {
  const queryClient = useQueryClient();

  return useMutation<void, unknown, { requestId: string }>({
    mutationFn: ({ requestId }) => cancelFriendRequest(requestId),

    onSuccess: () => {
      toast.success("Friend request cancelled.");

      queryClient.invalidateQueries({ queryKey: friendRequestKeys.all });
      queryClient.invalidateQueries({ queryKey: friendKeys.all });
    },

    onError: () => {
      toast.error("Failed to cancel friend request.");
    },
  });
}



export function useSendFriendRequest() {
  const queryClient = useQueryClient();

  return useMutation<FriendRequest, unknown, { receiverId: string }>({
    mutationFn: ({ receiverId }) => sendFriendRequest(receiverId),

    onSuccess: () => {
      toast.success('Friend request sent!');

      queryClient.invalidateQueries({ queryKey: friendRequestKeys.all });
    },

    onError: () => {
      toast.error('Failed to send friend request.');
    },
  });
}

