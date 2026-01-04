const NOTIFICATION = 'notifications' as const;

export const notificationKeys = {
    all: [NOTIFICATION] as const,
    list: () => [...notificationKeys.all, 'list'] as const,
    unreadCount: () => [...notificationKeys.all, 'unreadCount'] as const,
};
