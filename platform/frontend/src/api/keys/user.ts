const USERS = 'users' as const;

export const userKeys = {
  all: [USERS] as const,
  byId: (userId: string | null) => [...userKeys.all, userId] as const,
  search: (query: string) => [...userKeys.all, 'search', query] as const,
};
