import api from '@/lib/api.ts';
import type { Cosmetic, CosmeticType } from '@/model/cosmetic.ts';

export async function getAllCosmetics(type?: CosmeticType) {
  return api
    .get<Cosmetic[]>('/cosmetics', {
      params: type ? { type } : undefined,
    })
    .then(response => response.data);
}
