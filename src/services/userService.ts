import axios from 'axios';
import api from '@/lib/api.ts';
import type { User } from '@/model/user.ts';

export async function syncUserWithBackend() {
  const { data } = await axios.post(`/api/users/sync`, {});
  return data;
}

// Function to fetch users by a list of IDs
export async function getUsersByIds(userIds: string[]): Promise<User[]> {
  const { data } = await axios.get<User[]>('/api/users', {
    params: { ids: userIds },
  });
  return data;
}


export async function getUserById(id: string) {
  const { data: user } = await api.get<User>(`/users/${id}`);
  return user;
}
