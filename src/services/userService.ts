import axios from 'axios';
import api from '@/lib/api.ts';
import type { User } from '@/model/user.ts';

export async function syncUserWithBackend() {
  const { data } = await axios.post(`/api/users/sync`, {});
  return data;
}

export async function getUserById(id: string) {
  const { data: user } = await api.get<User>(`/users/${id}`);
  return user;
}
