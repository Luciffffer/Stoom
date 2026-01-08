export type LobbyType = 'PUBLIC' | 'PRIVATE' | 'AI';
export type LobbyStatus = 'PREGAME' | 'INGAME' | 'ENDED' | 'START_REQUESTED';

export interface AiPlayer {
  playerId: string;
  aiTypeId: string;
}

export interface HumanPlayer {
  playerId: string;
  isReady: boolean;
  username: string;
  avatarUrl: string;
  avatarFrameUrl: string;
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
  matchIntegrityViolation: boolean;
  matchIntegrityViolationMessage?: string;
  conversationId?: string;
  lastUpdatedAt: Date;
}

export interface CreateLobbyPayload {
  gameId: string;
  type: LobbyType;
}
