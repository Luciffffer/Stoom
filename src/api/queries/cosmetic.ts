import { cosmeticKeys } from '@/api/keys/cosmetic.ts';
import type { CosmeticType } from '@/model/cosmetic.ts';
import { getAllCosmetics } from '@/services/cosmetic/cosmeticService.ts';

export const cosmeticQueries = {
  all: () =>
    ({
      queryKey: cosmeticKeys.all,
      queryFn: () => getAllCosmetics(),
    }) as const,

  byType: (type?: CosmeticType) =>
    ({
      queryKey: cosmeticKeys.byType(type),
      queryFn: () => getAllCosmetics(type),
      enabled: !!type,
    }) as const,
};
