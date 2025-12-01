const LOBBY = 'lobby' as const;

export const lobbyKeys = {
  all: [LOBBY] as const,
  current: () => [...lobbyKeys.all, 'current'] as const,
};
