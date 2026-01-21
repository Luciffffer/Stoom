import { achievementKeys } from '@/api/keys/achievement';
import { getUserAchievements } from '@/services/achievement/achievementService';
import type { UserAchievement } from '@/model/userAchievement';
import type { UseQueryOptions } from '@tanstack/react-query';

export const achievementQueries = {
    byUserId: (userId: string): UseQueryOptions<UserAchievement[]> => ({
        queryKey: achievementKeys.byUserId(userId),
        queryFn: async (): Promise<UserAchievement[]> => {
            return getUserAchievements(userId);
        },
    }),
};
