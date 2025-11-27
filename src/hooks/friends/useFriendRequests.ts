import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useQuery } from '@tanstack/react-query';
import { friendRequestQueries } from '@/api/queries/friendRequest.ts';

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
