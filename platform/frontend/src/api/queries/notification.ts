import { notificationKeys } from '@/api/keys/notification';
import { getNotifications, getUnreadCount } from '@/services/notification/notificationService';
import type { Notification } from '@/model/notification';

export const notificationQueries = {
    list: () => ({
        queryKey: notificationKeys.list(),
        queryFn: (): Promise<Notification[]> => getNotifications(),
    }),
    unreadCount: () => ({
        queryKey: notificationKeys.unreadCount(),
        queryFn: (): Promise<number> => getUnreadCount(),
    }),
};
