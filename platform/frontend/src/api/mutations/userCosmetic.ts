import {
  createUserCosmetic,
  updateUserCosmetic,
} from '@/services/cosmetic/userCosmeticService.ts';

export const UserCosmeticMutations = {
  purchase: (cosmeticId: string, userId: string) =>
    ({
      mutationFn: () => createUserCosmetic(cosmeticId, userId),

      enabled: !!userId,
    }) as const,
  activate: (cosmeticId: string, userId: string, active: boolean) =>
    ({
      mutationFn: () => updateUserCosmetic(cosmeticId, userId, active),
      enabled: !!userId,
    }) as const,
};
