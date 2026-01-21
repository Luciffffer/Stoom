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

export async function respondToFriendRequest(
  requestId: string,
  status: 'ACCEPTED' | 'REJECTED'
) {
  const { data } = await api.patch(`/friendrequests/${requestId}`, {
    status,
  });
  return data;
}

export async function cancelFriendRequest(requestId: string): Promise<void> {
  await api.delete(`/friendrequests/${requestId}`);
}

export async function sendFriendRequest(receiverId: string): Promise<FriendRequest> {
  const { data } = await api.post<FriendRequest>('/friendrequests', { receiverId });
  return data;
}
