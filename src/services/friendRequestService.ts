import api from '@/lib/api.ts';
import type { FriendRequest } from '@/model/friendRequest.ts';

export async function getAllFriendRequests(userId: string) {
  const { data: friendsRequests } = await api.get<FriendRequest[]>(
    `/users/${userId}/friendrequests`
  );
  return friendsRequests;
}
