import { useState } from 'react';
import {
  UserPlus,
  Gamepad2,
  ShoppingBag,
  Trophy,
  ArrowRight,
  Check,
  X,
} from 'lucide-react';
import type { Notification, NotificationType } from '@/model/notification';
import { Button } from '@/components/ui/button';
import UserAvatar from '@/components/layout/user-avatar';
import { useNotificationImage } from '@/hooks/notifications/use-notification-image';

interface NotificationItemProps {
  notification: Notification;
  onMarkAsRead: (id: string) => void;
  onNavigate?: (notification: Notification) => void;
  showActions?: boolean;
  onAcceptFriendRequest?: (requestId: string) => void;
  onRejectFriendRequest?: (requestId: string) => void;
  isFriendRequestPending?: boolean;
  onJoinLobby?: (inviteCode: string) => void;
  isLobbyJoinPending?: boolean;
}

const iconMap: Record<NotificationType, typeof UserPlus> = {
  FRIEND_REQUEST: UserPlus,
  LOBBY_INVITE: Gamepad2,
  GAME_ADDED: ShoppingBag,
  ACHIEVEMENT: Trophy,
};

function getRelativeTime(dateString: string): string {
  const date = new Date(dateString);
  const now = new Date();
  const diffMs = now.getTime() - date.getTime();
  const diffMins = Math.floor(diffMs / 60000);
  const diffHours = Math.floor(diffMs / 3600000);
  const diffDays = Math.floor(diffMs / 86400000);

  if (diffMins < 1) return 'Just now';
  if (diffMins < 60) return `${diffMins}m ago`;
  if (diffHours < 24) return `${diffHours}h ago`;
  return `${diffDays}d ago`;
}

export function NotificationItem({
  notification,
  onMarkAsRead,
  onNavigate,
  showActions = true,
  onAcceptFriendRequest,
  onRejectFriendRequest,
  isFriendRequestPending = false,
  onJoinLobby,
  isLobbyJoinPending = false,
}: NotificationItemProps) {
  const { imageUrl, imageFrameUrl } = useNotificationImage(notification);
  const [imageError, setImageError] = useState(false);

  const Icon = iconMap[notification.type];
  const canNavigate =
    notification.type === 'GAME_ADDED' || notification.type === 'ACHIEVEMENT';
  const isFriendRequest = notification.type === 'FRIEND_REQUEST';
  const isLobbyInvite = notification.type === 'LOBBY_INVITE';

  // Determine if this is an avatar-based notification (has frame support)
  const isAvatarNotification =
    notification.type === 'FRIEND_REQUEST' ||
    notification.type === 'LOBBY_INVITE';

  const handleClick = () => {
    if (!notification.read) {
      onMarkAsRead(notification.id);
    }
  };

  const handleNavigate = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (onNavigate) {
      onNavigate(notification);
    }
    if (!notification.read) {
      onMarkAsRead(notification.id);
    }
  };

  return (
    <div
      className="flex items-center gap-3 p-3 hover:bg-accent rounded-md cursor-pointer group transition-colors"
      onClick={handleClick}
    >
      {/* Unread indicator */}
      <div className="flex items-center justify-center w-5 shrink-0">
        {!notification.read && (
          <span className="w-2 h-2 rounded-full bg-primary" />
        )}
      </div>

      {/* Image or Icon */}
      {imageUrl && !imageError ? (
        isAvatarNotification ? (
          <UserAvatar
            avatarUrl={imageUrl}
            avatarFrameUrl={imageFrameUrl}
            size="xs"
          />
        ) : (
          <img
            src={imageUrl}
            alt=""
            className="w-10 h-10 rounded-md object-cover shrink-0"
            onError={() => setImageError(true)}
          />
        )
      ) : (
        // Fallback icon if no image or error
        <div className="p-2 rounded-full bg-muted shrink-0">
          <Icon className="w-4 h-4 text-muted-foreground" />
        </div>
      )}

      {/* Content */}
      <div className="flex-1 min-w-0">
        <p className="text-sm font-medium text-foreground truncate">
          {notification.title}
        </p>
        <p className="text-sm text-muted-foreground">{notification.message}</p>
        <p className="text-xs text-muted-foreground mt-1">
          {getRelativeTime(notification.createdAt)}
        </p>
      </div>

      {/* Navigate button for GAME_ADDED and ACHIEVEMENT */}
      {showActions && canNavigate && onNavigate && (
        <Button
          variant="outline"
          size="icon"
          className="w-7 h-7 opacity-0 group-hover:opacity-100 transition-opacity shrink-0"
          onClick={handleNavigate}
        >
          <ArrowRight className="w-3 h-3" />
        </Button>
      )}

      {/* Accept/Reject buttons for FRIEND_REQUEST */}
      {showActions && isFriendRequest && onAcceptFriendRequest && onRejectFriendRequest && (
        <div className="flex gap-1 shrink-0">
          <Button
            variant="default"
            size="icon"
            className="w-7 h-7"
            disabled={isFriendRequestPending}
            onClick={(e) => {
              e.stopPropagation();
              onAcceptFriendRequest(notification.relatedEntityId);
            }}
          >
            <Check className="w-3 h-3" />
          </Button>
          <Button
            variant="outline"
            size="icon"
            className="w-7 h-7"
            disabled={isFriendRequestPending}
            onClick={(e) => {
              e.stopPropagation();
              onRejectFriendRequest(notification.relatedEntityId);
            }}
          >
            <X className="w-3 h-3" />
          </Button>
        </div>
      )}

      {/* Join button for LOBBY_INVITE */}
      {showActions && isLobbyInvite && onJoinLobby && (
        <Button
          variant="default"
          size="sm"
          className="shrink-0"
          disabled={isLobbyJoinPending}
          onClick={(e) => {
            e.stopPropagation();
            onJoinLobby(notification.relatedEntityId);
          }}
        >
          Join
        </Button>
      )}
    </div>
  );
}
