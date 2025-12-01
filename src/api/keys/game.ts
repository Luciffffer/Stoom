export const gameKeys = {
  all: ['games'] as const,
  byId: (id: string) => [...gameKeys.all, id] as const,

  search: (params: { query?: string; categories?: string[]; sort?: string }) =>
    [...gameKeys.all, 'search', params] as const,
  ownership: (gameId: string) =>
    [...gameKeys.all, gameId, 'ownership'] as const,
};
