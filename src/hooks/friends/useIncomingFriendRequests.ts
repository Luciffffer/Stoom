import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useQuery } from '@tanstack/react-query';
import { friendRequestQueries } from '@/api/queries/friendRequest.ts';

export function useIncomingFriendRequests() {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id ?? null;

  const query = useQuery(friendRequestQueries.incoming(userId));

  const { data: requests, ...restQuery } = query;

  return {
    ...restQuery,
    requests,
  };
}
