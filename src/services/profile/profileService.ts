import api from '@/lib/api.ts';
import type { User } from '@/model/user.ts';

// Upload a new profile picture for a user
export async function uploadUserAvatar(file: File): Promise<User> {
  const formData = new FormData();
  formData.append('avatar', file);

  const { data } = await api.post<User>(`/users/me/avatar`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });

  return data;
}

export async function uploadUserBanner(file: File): Promise<User> {
  const formData = new FormData();
  formData.append('banner', file);

  const { data } = await api.post<User>(`/users/me/banner`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });

  return data;
}
