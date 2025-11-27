export interface FriendRequest {
  requestId: string;
  senderId: string;
  senderUsername: string;
  senderAvatarUrl: string;

  receiverId: string;
  receiverUsername: string;
  receiverAvatarUrl: string;

  sentAt: string;
  status: string;
}
