import type { Lobby, LobbyType } from '@/model/lobby.ts';
import api from '@/lib/api.ts';

export const addLobby = (gameId: string, lobbyType: LobbyType) => {
  return api.post('/lobbies', {
    gameId,
    type: lobbyType,
  });
};

export async function getLobby() {
  const { data } = await api.get<Lobby>(`/lobbies/current`);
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

export async function addAiPlayer() {
  const { data } = await api.post<Lobby>(`/lobbies/current/ai-player`);
  return data;
}
