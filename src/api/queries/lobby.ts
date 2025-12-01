import { lobbyKeys } from '@/api/keys/lobby.ts';
import type { Lobby } from '@/model/lobby.ts';
import { getLobby } from '@/services/lobbyService.ts';

export const lobbyQueries = {
  current: () => ({
    queryKey: lobbyKeys.current(),
    queryFn: (): Promise<Lobby> => getLobby(),
  }),
};
