import api from '@/lib/api.ts';
import type { Friend } from '@/model/friend.ts';

export async function getAllFriends(userId: string) {
  const { data: friends } = await api.get<Friend[]>(`/users/${userId}/friends`);
  return friends;
}
