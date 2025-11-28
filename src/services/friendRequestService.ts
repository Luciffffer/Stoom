import api from '@/lib/api.ts';
import type { FriendRequest } from '@/model/friendRequest.ts';

export async function getAllReceivedFriendRequests(userId: string) {
  const { data: friendsRequests } = await api.get<FriendRequest[]>(
    `/users/${userId}/friendrequests`
  );
  return friendsRequests;
}

export async function getAllSentFriendRequests(userId: string) {
  const { data: friendsRequests } = await api.get<FriendRequest[]>(
    `/users/${userId}/friendrequests/sent`
  );
  return friendsRequests;
}
