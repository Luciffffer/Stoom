const LOBBY = 'lobby' as const;

export const lobbyKeys = {
  all: [LOBBY] as const,
  current: (gameId: string) => [...lobbyKeys.all, 'current', gameId] as const,
  last: (gameId: string) => [...lobbyKeys.all, 'last', gameId] as const,
  ended: (gameId: string, limit: number, offset: number) => [...lobbyKeys.all, 'ended', gameId, limit, offset] as const,
  id: (lobbyId: string) => [...lobbyKeys.all, 'id', lobbyId] as const,
};
