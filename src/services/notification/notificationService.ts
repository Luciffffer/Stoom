import api from '@/lib/api';
import type { Notification } from '@/model/notification';

export async function getNotifications(): Promise<Notification[]> {
    const { data } = await api.get<Notification[]>('/notifications');
    return data;
}

export async function getUnreadCount(): Promise<number> {
    const { data } = await api.get<{ count: number }>('/notifications/unread/count');
    return data.count;
}

export async function markAsRead(notificationId: string): Promise<Notification> {
    const { data } = await api.patch<Notification>(`/notifications/${notificationId}`, {
        read: true,
    });
    return data;
}
