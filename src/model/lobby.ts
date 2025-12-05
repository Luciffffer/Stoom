export type LobbyType = 'PUBLIC' | 'PRIVATE' | 'AI';
export type LobbyStatus = 'PREGAME' | 'INGAME' | 'ENDED' | 'START_REQUESTED';

export interface Lobby {
  id: string;
  gameId: string;
  type: LobbyType;
  status: LobbyStatus;
  inviteCode: string;
  playerIds: string[];
  sessionId?: string;
  maxPlayers: number;
}

export interface CreateLobbyPayload {
  gameId: string;
  type: LobbyType;
}
