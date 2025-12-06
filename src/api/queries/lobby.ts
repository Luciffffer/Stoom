import { lobbyKeys } from '@/api/keys/lobby.ts';
import type { Lobby } from '@/model/lobby.ts';
import { getLastLobby, getLobby } from '@/services/lobby/lobbyService.ts';

export const lobbyQueries = {
  current: (gameId?: string) => ({
    queryKey: lobbyKeys.current(gameId!),
    queryFn: (): Promise<Lobby> => getLobby(gameId!),
    enabled: Boolean(gameId),
  }),
  last: (gameId?: string) => ({
    queryKey: lobbyKeys.last(gameId!),
    queryFn: (): Promise<Lobby> => getLastLobby(gameId!),
    enabled: Boolean(gameId),
  }),
};
