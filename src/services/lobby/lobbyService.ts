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

export async function leaveLobby() {
  return api.patch('/lobbies/current/leave');
}

export async function startGame() {
  const { data } = await api.patch<Lobby>(`/lobbies/current/start`);
  return data;
}

export async function joinLobby(inviteCode: string) {
  const { data } = await api.post<Lobby>(
    `/lobbies/join-by-code?inviteCode=${inviteCode}`
  );
  return data;
}

export async function addAiPlayer(aiTypeId: string) {
  const { data } = await api.post<Lobby>(`/lobbies/current/ai-player`, {
    aiTypeId,
  });
  return data;
}

export async function updatePlayerReadyStatus(isReady: boolean) {
  const { data } = await api.patch<Lobby>(`/lobbies/current/ready`, {
    isReady,
  });
  return data;
}
