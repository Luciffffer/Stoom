export const achievementKeys = {
    all: ['achievements'] as const,
    byUserId: (userId: string) => [...achievementKeys.all, 'user', userId] as const,
};
