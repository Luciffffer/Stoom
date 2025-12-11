export interface Player {
  displayName: string;
  isAi: boolean;
  profilePictureUrl: string;
  secondsLeft: number;
}

export interface MatchState {
  matchId: string;
  fen: string;
  status: 'ON_GOING';
  whitePlayer: Player;
  blackPlayer: Player;
  yourColor: 'WHITE' | 'BLACK';
}