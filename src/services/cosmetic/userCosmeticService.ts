import api from '@/lib/api.ts';
import type { UserCosmetic } from '@/model/UserCosmetic.ts';

export async function createUserCosmetic(
  cosmeticId: string,
  userId: string
): Promise<UserCosmetic> {
  const response = await api.post<UserCosmetic>(
    `/users/${userId}/user-cosmetics`,
    {
      cosmeticId,
    }
  );

  return response.data;
}

export async function updateUserCosmetic(
  cosmeticId: string,
  userId: string,
  active: boolean
): Promise<UserCosmetic> {
  const response = await api.patch<UserCosmetic>(
    `/users/${userId}/user-cosmetics/${cosmeticId}`,
    { active }
  );

  return response.data;
}
