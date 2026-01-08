import type { User } from "./user"

export interface LeaderboardEntry {
  user: User;
  score: number;
  rank: number;
}

export interface Leaderboard {
  users: LeaderboardEntry[];
  totalCount: number;
  limit: number;
  offset: number;
  requestingUser: LeaderboardEntry | null;
}