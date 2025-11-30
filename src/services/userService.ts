import axios from 'axios';

export interface User {
  id: string;
  email: string;
  username: string;
}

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
