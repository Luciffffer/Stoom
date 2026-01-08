import { lobbyKeys } from '@/api/keys/lobby.ts';
import type { Lobby } from '@/model/lobby.ts';
import { getEndedLobbies, getLastLobby, getLobby, getLobbyById } from '@/services/lobby/lobbyService.ts';
import type { UseQueryOptions } from '@tanstack/react-query';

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
  ended: (gameId?: string, limit = 10, offset = 0): UseQueryOptions<Lobby[]> => ({
    queryKey: lobbyKeys.ended(gameId!, limit, offset),
    queryFn: (): Promise<Lobby[]> => getEndedLobbies(gameId!, limit, offset),
    enabled: Boolean(gameId),
  }),
  byId: (lobbyId: string): UseQueryOptions<Lobby> => ({
    queryKey: lobbyKeys.id(lobbyId),
    queryFn: (): Promise<Lobby> => getLobbyById(lobbyId),
    enabled: Boolean(lobbyId),
  }),
};
