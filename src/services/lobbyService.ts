import axios from 'axios';
import type { Lobby, LobbyType } from '@/model/lobby.ts';

export const addLobby = (gameId: string, lobbyType: LobbyType) => {
  return axios.post('/api/lobbies', {
    gameId,
    type: lobbyType,
  });
};

export async function getLobby() {
  const { data } = await axios.get<Lobby>(`/api/lobbies/current`);
  return data;
}

export async function leaveLobby() {
  return axios.patch('/api/lobbies/current/leave');
}

export async function startGame() {
  const { data } = await axios.patch<Lobby>(`/api/lobbies/current/start`);
  return data;
}

export async function joinLobby(inviteCode: string) {
  const { data } = await axios.post<Lobby>(
    `/api/lobbies/join-by-code?inviteCode=${inviteCode}`
  );
  return data;
}
