import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { notificationQueries } from '@/api/queries/notification';
import { notificationKeys } from '@/api/keys/notification';
import { markAsRead } from '@/services/notification/notificationService';
import type { Notification } from '@/model/notification';

export function useNotifications() {
  const {
    data: notifications,
    isLoading,
    isError,
  } = useQuery(notificationQueries.list());

  return {
    notifications,
    isLoading,
    isError,
  };
}

export function useUnreadCount() {
  const {
    data: unreadCount,
    isLoading,
    isError,
  } = useQuery(notificationQueries.unreadCount());

  return {
    unreadCount: unreadCount ?? 0,
    isLoading,
    isError,
  };
}

export function useMarkAsRead() {
  const queryClient = useQueryClient();

  return useMutation<Notification, unknown, string>({
    mutationFn: (notificationId: string) => markAsRead(notificationId),

    onSuccess: updatedNotification => {
      // Update the notification in the list cache
      queryClient.setQueryData<Notification[]>(
        notificationKeys.list(),
        oldData => {
          if (!oldData) return oldData;
          return oldData.map(n =>
            n.id === updatedNotification.id ? updatedNotification : n
          );
        }
      );

      queryClient.invalidateQueries({
        queryKey: notificationKeys.unreadCount(),
      });
    },
  });
}
