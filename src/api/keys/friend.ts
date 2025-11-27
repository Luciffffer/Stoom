const FRIEND = 'friends' as const;

export const friendKeys = {
  all: [FRIEND] as const,
  list: (userId: string | null) => [...friendKeys.all, 'list', userId] as const,
};
