const FRIEND = 'friendRequests' as const;

export const friendRequestKeys = {
  all: [FRIEND] as const,
  received: (userId: string | null) =>
    [...friendRequestKeys.all, 'received', userId] as const,
  sent: (userId: string | null) =>
    [...friendRequestKeys.all, 'sent', userId] as const,
};
