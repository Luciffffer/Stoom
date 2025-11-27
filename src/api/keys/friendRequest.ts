const FRIEND = 'friendRequests' as const;

export const friendRequestKeys = {
  all: [FRIEND] as const,
  incoming: (userId: string | null) =>
    [...friendRequestKeys.all, 'incoming', userId] as const,
};
