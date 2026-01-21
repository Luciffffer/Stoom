import { useMutation, useQueryClient } from '@tanstack/react-query';
import { deleteFriendship } from '@/services/friend/friendService.ts';
import { friendKeys } from '@/api/keys/friend.ts';
import { friendRequestKeys } from '@/api/keys/friendRequest.ts';
import { toast } from 'sonner';

export function useUnfriend() {
  const queryClient = useQueryClient();

  return useMutation<void, unknown, { friendshipId: string }>({
    mutationFn: ({ friendshipId }) => deleteFriendship(friendshipId),

    onSuccess: () => {
      toast.success('Friend removed');
      queryClient.invalidateQueries({ queryKey: friendKeys.all });
      queryClient.invalidateQueries({ queryKey: friendRequestKeys.all });
    },

    onError: () => {
      toast.error('Could not remove friend');
    },
  });
}
