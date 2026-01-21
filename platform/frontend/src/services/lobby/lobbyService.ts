import type { Lobby, LobbyType } from '@/model/lobby.ts';
import api from '@/lib/api.ts';

export const addLobby = (gameId: string, lobbyType: LobbyType) => {
  return api.post('/lobbies', {
    gameId,
    type: lobbyType,
  });
};

export async function getLobby(gameId: string) {
  const { data } = await api.get<Lobby>(`/lobbies/current/game/${gameId}`);
  return data;
}

export async function getLastLobby(gameId: string) {
  const { data } = await api.get<Lobby>(`/lobbies/last/game/${gameId}`);
  return data;
}

export async function getEndedLobbies(gameId: string, limit = 10, offset = 0) {
  const { data } = await api.get<Lobby[]>(`/lobbies/ended/game/${gameId}?limit=${limit}&offset=${offset}`);
  return data;
}

export async function getLobbyById(lobbyId: string) {
  const { data } = await api.get<Lobby>(`/lobbies/${lobbyId}`);
  return data;
}

export async function leaveLobby(gameId: string) {
  return api.patch(`/lobbies/current/game/${gameId}/leave`);
}

export async function joinLobby(inviteCode: string) {
  const { data } = await api.post<Lobby>(
    `/lobbies/join-by-code?inviteCode=${inviteCode}`
  );
  return data;
}

export async function createInviteForFriend(gameId: string, friendId: string) {
  await api.post<Lobby>(`/lobbies/current/game/${gameId}/invitations`, {
    friendId,
  });
}

export async function addAiPlayer(gameId: string, aiTypeId: string) {
  const { data } = await api.post<Lobby>(
    `/lobbies/current/game/${gameId}/ai-player`,
    {
      aiTypeId,
    }
  );
  return data;
}

export async function updatePlayerReadyStatus(
  gameId: string,
  isReady: boolean
) {
  const { data } = await api.patch<Lobby>(
    `lobbies/current/game/${gameId}/ready`,
    {
      isReady,
    }
  );
  return data;
}
