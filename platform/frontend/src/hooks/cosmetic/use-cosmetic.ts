import { useQuery } from '@tanstack/react-query';
import { cosmeticQueries } from '@/api/queries/cosmetic.ts';
import type { CosmeticType } from '@/model/cosmetic.ts';

export function useCosmetics() {
  const { data: cosmetics, ...restQuery } = useQuery(cosmeticQueries.all());

  return {
    ...restQuery,
    cosmetics,
  };
}
export function useCosmeticsByType(type?: CosmeticType) {
  const { data: cosmetics, ...restQuery } = useQuery(
    cosmeticQueries.byType(type)
  );

  return {
    ...restQuery,
    cosmetics,
  };
}
