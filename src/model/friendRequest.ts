export interface FriendRequest {
  requestId: string;
  senderId: string;
  senderUsername: string;
  senderAvatarUrl: string;
  senderAvatarFrameUrl: string;

  receiverId: string;
  receiverUsername: string;
  receiverAvatarUrl: string;
  receiverAvatarFrameUrl: string;

  sentAt: string;
  status: string;
}
