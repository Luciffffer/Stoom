import { useMutation, useQueryClient } from '@tanstack/react-query';
import { cosmeticKeys } from '@/api/keys/cosmetic.ts';
import { userKeys } from '@/api/keys/user.ts';
import {
  createUserCosmetic,
  updateUserCosmetic,
} from '@/services/cosmetic/userCosmeticService.ts';

export function usePurchaseCosmetic(userId?: string) {
  const queryClient = useQueryClient();

  return useMutation({
    // Only run if userId exists
    mutationFn: (cosmeticId: string) => {
      if (!userId) throw new Error('User not loaded yet');
      return createUserCosmetic(cosmeticId, userId);
    },

    onSuccess: () => {
      if (!userId) return;
      queryClient.invalidateQueries({ queryKey: cosmeticKeys.all });
      queryClient.invalidateQueries({ queryKey: userKeys.byId(userId) });
    },
  });
}

export function useActivateCosmetic(userId?: string) {
  const queryClient = useQueryClient();
  return useMutation({
    // Only run if userId exists
    mutationFn: ({
      cosmeticId,
      active,
    }: {
      cosmeticId: string;
      active: boolean;
    }) => {
      if (!userId) throw new Error('User not loaded yet');
      return updateUserCosmetic(cosmeticId, userId, active);
    },
    onSuccess: () => {
      if (!userId) return;
      queryClient.invalidateQueries({ queryKey: cosmeticKeys.all });
      queryClient.invalidateQueries({ queryKey: userKeys.byId(userId) });
    },
  });
}
