import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useQuery } from '@tanstack/react-query';
import { getAllFriends } from '@/services/friendService.ts';

export function useFriends() {
  const { loggedInUser } = useContext(SecurityContext);

  const {
    isLoading,
    isError,
    data: friends,
  } = useQuery({
    queryKey: ['friends', loggedInUser?.id],
    queryFn: async () => {
      if (!loggedInUser) throw new Error('No logged-in user');
      return await getAllFriends(loggedInUser.id);
    },
    enabled: !!loggedInUser,
  });

  return {
    isLoading,
    isError,
    friends,
  };
}
