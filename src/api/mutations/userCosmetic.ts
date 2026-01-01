import { createUserCosmetic } from '@/services/cosmetic/userCosmeticService.ts';

export const cosmeticMutations = {
  purchase: (cosmeticId: string, userId: string) =>
    ({
      mutationFn: () => createUserCosmetic(cosmeticId, userId),
      enabled: !!userId,
    }) as const,
};
