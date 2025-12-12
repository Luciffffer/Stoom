export type LobbyType = 'PUBLIC' | 'PRIVATE' | 'AI';
export type LobbyStatus = 'PREGAME' | 'INGAME' | 'ENDED' | 'START_REQUESTED';

export interface AiPlayer {
  playerId: string;
  difficulty: string;
}

export interface HumanPlayer {
  playerId: string;
  isReady: boolean;
}

export interface Lobby {
  lobbyId: string;
  matchId?: string;
  gameId: string;
  type: LobbyType;
  errorMessage?: string;
  maxPlayers: number;
  status: LobbyStatus;
  inviteCode: string;
  humanPlayers: HumanPlayer[];
  aiPlayers: AiPlayer[];
  conversationId?: string;
}

export interface CreateLobbyPayload {
  gameId: string;
  type: LobbyType;
}
