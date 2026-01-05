import api from '@/lib/api.ts';
import type { User, SearchUser } from '@/model/user.ts';

export async function syncUserWithBackend() {
  const { data } = await api.post(`/users/sync`, {});
  return data;
}

// Function to fetch users by a list of IDs
export async function getUsersByIds(userIds: string[]): Promise<User[]> {
  const { data } = await api.get<User[]>('/users', {
    params: { ids: userIds },
  });
  return data;
}

export async function getUserById(id: string) {
  const { data: user } = await api.get<User>(`/users/${id}`);
  return user;
}

export async function searchUsers(query: string): Promise<SearchUser[]> {
  const { data } = await api.get<SearchUser[]>('/users/search', {
    params: { query },
  });
  return data;
}
