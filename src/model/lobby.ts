export type LobbyType = 'PUBLIC' | 'PRIVATE' | 'AI';
export type LobbyStatus = 'PREGAME' | 'INGAME' | 'ENDED' | 'START_REQUESTED';

export interface AiPlayer {
  playerId: string;
  difficulty: 'EASY' | 'MEDIUM' | 'HARD';
}

export interface HumanPlayer {
  playerId: string;
  isReady: boolean;
}

export interface Lobby {
  id: string;
  gameId: string;
  type: LobbyType;
  status: LobbyStatus;
  inviteCode: string;
  humanPlayers: HumanPlayer[];
  aiPlayers: AiPlayer[];
  sessionId?: string;
  maxPlayers: number;
}

export interface CreateLobbyPayload {
  gameId: string;
  type: LobbyType;
}
