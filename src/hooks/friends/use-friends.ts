import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useQuery } from '@tanstack/react-query';
import { friendQueries } from '@/api/queries/friend.ts';

export function useFriends() {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id ?? null;

  const query = useQuery(friendQueries.all(userId));

  const { data: friends, ...restQuery } = query;

  return {
    ...restQuery,
    friends,
  };
}
