import api from '@/lib/api';
import type { UserAchievement } from '@/model/user-achievement';

export async function getUserAchievements(userId: string): Promise<UserAchievement[]> {
    const { data } = await api.get<UserAchievement[]>(`/users/${userId}/achievements`);
    return data;
}
