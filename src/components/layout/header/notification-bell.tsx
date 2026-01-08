import { Bell, BellOff } from 'lucide-react';
import { useState } from 'react';
import { useNavigate } from 'react-router';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';

import { NotificationItem } from '@/components/layout/header/notification-item';
import {
  useNotifications,
  useUnreadCount,
  useMarkAsRead,
} from '@/hooks/notifications/use-notifications';
import { useRespondFriendRequest } from '@/hooks/friends/use-friend-requests';
import { joinLobby } from '@/services/lobby/lobbyService';
import { useMutation } from '@tanstack/react-query';
import type { Notification } from '@/model/notification';

const INITIAL_DISPLAY_COUNT = 10;

export function NotificationBell() {
  const navigate = useNavigate();
  const { notifications, isLoading } = useNotifications();
  const { unreadCount } = useUnreadCount();
  const markAsReadMutation = useMarkAsRead();
  const respondFriendRequestMutation = useRespondFriendRequest();
  const joinLobbyMutation = useMutation({ mutationFn: joinLobby });
  const [showAll, setShowAll] = useState(false);

  const handleMarkAsRead = (notificationId: string) => {
    markAsReadMutation.mutate(notificationId);
  };

  const handleAcceptFriendRequest = (
    requestId: string,
    notificationId: string,
  ) => {
    respondFriendRequestMutation.mutate(
      { requestId, status: 'ACCEPTED' },
      { onSuccess: () => handleMarkAsRead(notificationId) },
    );
  };

  const handleRejectFriendRequest = (
    requestId: string,
    notificationId: string,
  ) => {
    respondFriendRequestMutation.mutate(
      { requestId, status: 'REJECTED' },
      { onSuccess: () => handleMarkAsRead(notificationId) },
    );
  };

  const handleJoinLobby = (inviteCode: string, notificationId: string) => {
    joinLobbyMutation.mutate(inviteCode, {
      onSuccess: lobby => {
        handleMarkAsRead(notificationId);
        navigate(`/games/${lobby.gameId}/lobby`);
      },
    });
  };

  const handleNavigate = (notification: Notification) => {
    switch (notification.type) {
      case 'GAME_ADDED':
        navigate(`/games/${notification.relatedEntityId}`);
        break;
      case 'ACHIEVEMENT':
        navigate('/profile/achievements');
        break;
      default:
        break;
    }
  };

  const displayedNotifications = showAll
    ? notifications
    : notifications?.slice(0, INITIAL_DISPLAY_COUNT);

  const hasMoreNotifications =
    notifications && notifications.length > INITIAL_DISPLAY_COUNT;

  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button variant="ghost" size="icon-lg" className="relative">
          <Bell className="w-5! h-5!" />
          {unreadCount > 0 && (
            <Badge
              className="absolute -top-1 -right-1 w-4.5 h-4.5 rounded-full px-1 font-mono text-[12px] select-none tabular-nums"
              variant="destructive"
            >
              {unreadCount > 9 ? '9+' : unreadCount}
            </Badge>
          )}
        </Button>
      </DropdownMenuTrigger>

      <DropdownMenuContent className="w-[450px] max-w-[450px]!" align="end">
        <DropdownMenuLabel className="flex items-center justify-between">
          <span>Notifications</span>
          {unreadCount > 0 && (
            <span className="text-xs text-muted-foreground font-normal">
              {unreadCount} unread
            </span>
          )}
        </DropdownMenuLabel>
        <DropdownMenuSeparator />

        <div
          className="max-h-96 overflow-y-auto pr-2 [&::-webkit-scrollbar]:w-2 [&::-webkit-scrollbar-track]:bg-transparent [&::-webkit-scrollbar-thumb]:bg-muted [&::-webkit-scrollbar-thumb]:rounded-full">
          {isLoading ? (
            <div className="p-4 text-center text-sm text-muted-foreground">
              Loading...
            </div>
          ) : !notifications || notifications.length === 0 ? (
            <div className="p-8 text-center">
              <BellOff className="w-8 h-8 text-muted-foreground mx-auto mb-2" />
              <p className="text-sm text-muted-foreground">
                No notifications yet
              </p>
            </div>
          ) : (
            <>
            {displayedNotifications?.map(notification => (
              <NotificationItem
                key={notification.id}
                notification={notification}
                onMarkAsRead={handleMarkAsRead}
                onNavigate={handleNavigate}
                onAcceptFriendRequest={reqId =>
                  handleAcceptFriendRequest(reqId, notification.id)
                }
                onRejectFriendRequest={reqId =>
                  handleRejectFriendRequest(reqId, notification.id)
                }
                isFriendRequestPending={
                  respondFriendRequestMutation.isPending
                }
                onJoinLobby={code => handleJoinLobby(code, notification.id)}
                const handleAcceptFriendRequest=(
              requestId: string,
              notificationId: string
              ) => {
              respondFriendRequestMutation.mutate(
            {requestId, status: 'ACCEPTED'},
            {onSuccess: () => handleMarkAsRead(notificationId)}
              );
            };
              const handleRejectFriendRequest = (
              requestId: string,
              notificationId: string
              ) => {
              respondFriendRequestMutation.mutate(
            {requestId, status: 'REJECTED'},
            {onSuccess: () => handleMarkAsRead(notificationId)}
              );
            };
              const handleJoinLobby = (inviteCode: string, notificationId: string) => {
              joinLobbyMutation.mutate(inviteCode, {
              onSuccess: lobby => {
              handleMarkAsRead(notificationId);
              navigate(`/games/${lobby.gameId}/lobby`);
            },
            });
            };
              const handleNavigate = (notification: Notification) => {
              switch (notification.type) {
              case 'GAME_ADDED':
              navigate(`/games/${notification.relatedEntityId}`);
              break;
              case 'ACHIEVEMENT':
              navigate('/profile/${notification.userId}');
              break;
              default:
              break;
            }
            };
              const displayedNotifications = showAll
              ? notifications
              : notifications?.slice(0, INITIAL_DISPLAY_COUNT);
              const hasMoreNotifications =
              notifications && notifications.length > INITIAL_DISPLAY_COUNT;
              return (
              <DropdownMenu>
              <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon-lg" className="relative">
              <Bell className="w-5! h-5!" />
            {unreadCount > 0 && (
              <Badge
              className="absolute -top-1 -right-1 w-4.5 h-4.5 rounded-full px-1 font-mono text-[12px] select-none tabular-nums"
              variant="destructive"
              >
            {unreadCount > 9 ? '9+' : unreadCount}
            </Badge>
          )}
        </Button>
      </DropdownMenuTrigger>
      <DropdownMenuContent
        className="w-[300px]! max-w-[420px]! sm:w-[420px]!"
        align="end"
      >
        <DropdownMenuLabel className="flex items-center justify-between">
          <span>Notifications</span>
          {unreadCount > 0 && (
            <span className="text-xs text-muted-foreground font-normal">
              {unreadCount} unread
            </span>
          )}
        </DropdownMenuLabel>
        <DropdownMenuSeparator />
        <div
          className="max-h-96 overflow-y-auto pr-2 [&::-webkit-scrollbar]:w-2 [&::-webkit-scrollbar-track]:bg-transparent [&::-webkit-scrollbar-thumb]:bg-muted [&::-webkit-scrollbar-thumb]:rounded-full">
          {isLoading ? (
            <div className="p-4 text-center text-sm text-muted-foreground">
              Loading...
            </div>
          ) : !notifications || notifications.length === 0 ? (
            <div className="p-8 text-center">
              <BellOff className="w-8 h-8 text-muted-foreground mx-auto mb-2" />
              <p className="text-sm text-muted-foreground">
                No notifications yet
              </p>
            </div>
          ) : (
            <>
              {displayedNotifications?.map(notification => (
                <NotificationItem
                  key={notification.id}
                  notification={notification}
                  onMarkAsRead={handleMarkAsRead}
                  onNavigate={handleNavigate}
                  onAcceptFriendRequest={reqId =>
                    handleAcceptFriendRequest(reqId, notification.id)
                  }
                  onRejectFriendRequest={reqId =>
                    handleRejectFriendRequest(reqId, notification.id)
                  }
                  isFriendRequestPending={
                    respondFriendRequestMutation.isPending
                  }
                  onJoinLobby={code => handleJoinLobby(code, notification.id)}
                  isLobbyJoinPending={joinLobbyMutation.isPending}
                />
              ))}

              {hasMoreNotifications && !showAll && (
                <div className="p-2">
                  <Button
                    variant="ghost"
                    className="w-full text-sm"
                    onClick={() => setShowAll(true)}
                  >
                    Show all ({notifications.length})
                  </Button>
                </div>
              )}
            </>
          )}
        </div>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}
