import { useContext } from 'react';
import { useQuery } from '@tanstack/react-query';
import SecurityContext from '@/context/security/security-context';
import { gameQueries } from '@/api/queries/game';
import { achievementQueries } from '@/api/queries/achievement';
import { friendRequestQueries } from '@/api/queries/friendRequest';
import type { Notification } from '@/model/notification';

export function useNotificationImage(notification: Notification) {
  const { loggedInUser } = useContext(SecurityContext);
  const userId = loggedInUser?.id || '';

  // 1. GAME_ADDED:
  const { data: game } = useQuery({
    ...gameQueries.byId(notification.relatedEntityId),
    enabled: notification.type === 'GAME_ADDED',
  });

  // 2. ACHIEVEMENT:
  const { data: userAchievements } = useQuery({
    ...achievementQueries.byUserId(userId),
    enabled: notification.type === 'ACHIEVEMENT' && !!userId,
  });

  // 3. FRIEND_REQUEST:
  const { data: friendRequests } = useQuery({
    ...friendRequestQueries.received(userId),
    enabled: notification.type === 'FRIEND_REQUEST' && !!userId,
  });

  let imageUrl: string | undefined;
  let imageFrameUrl: string | undefined;

  switch (notification.type) {
    case 'GAME_ADDED':
      imageUrl = game?.gameSpecs.coverImageUrl;
      break;

    case 'ACHIEVEMENT':
      const achievement = userAchievements?.find(
        a => a.achievementId === notification.relatedEntityId
      );
      imageUrl = achievement?.iconPath;
      break;

    case 'FRIEND_REQUEST':
      // relatedEntityId is the requestId
      const request = friendRequests?.find(
        r => r.requestId === notification.relatedEntityId
      );
      imageUrl = request?.senderAvatarUrl;
      imageFrameUrl = request?.senderAvatarFrameUrl;
      break;

    case 'LOBBY_INVITE':
      // Not supported yet
      break;
  }

  return { imageUrl, imageFrameUrl };
}
