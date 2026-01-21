import api from '@/lib/api.ts';
import type { Game } from '@/model/game.ts';

export async function markAsFavourite(
  userId: string,
  gameId: string
): Promise<void> {
  await api.post(`/users/${userId}/favourites`, {
    gameId,
  });
}

export function unmarkAsFavourite(
  userId: string,
  gameId: string
): Promise<void> {
  return api.delete(`/users/${userId}/favourites/${gameId}`);
}

export function getAllFavouriteGamesOfUser(userId?: string): Promise<Game[]> {
  return api
    .get<Game[]>(`/users/${userId}/favourites`)
    .then(response => response.data);
}
