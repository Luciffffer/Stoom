export type NotificationType = 'FRIEND_REQUEST' | 'LOBBY_INVITE' | 'GAME_ADDED' | 'ACHIEVEMENT';

export interface Notification {
    id: string;
    userId: string;
    type: NotificationType;
    title: string;
    message: string;
    relatedEntityId: string;
    createdAt: string;
    read: boolean;
    imageUrl?: string;
    imageFrameUrl?: string;
}
