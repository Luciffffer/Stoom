export const gameKeys = {
  all: ['games'] as const,
  byId: (id: string) => [...gameKeys.all, id] as const,

  search: (params: { query?: string; categories?: string[]; sort?: string }) =>
    [...gameKeys.all, 'search', params] as const,
  ownership: (gameId: string) =>
    [...gameKeys.all, gameId, 'ownership'] as const,
  leaderboard: (
    gameId: string,
    params: { limit: number; offset: number }
  ) => [...gameKeys.all, gameId, 'leaderboard', params] as const,
};
