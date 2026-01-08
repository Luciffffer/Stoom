import type { Achievement } from './achievement';

export type MultiplayerType = 'ONLINE' | 'LOCAL';

export interface AiBot {
  id: string;
  difficultyLevel: string;
  iconUrl: string;
  displayOrder: number;
}

export interface GameSpecs {
  title: string;
  description: string;
  publisher: string;
  bannerImageUrl: string;
  coverImageUrl: string;
  screenshotUrls: string[];
  categories: string[];
  playerCount: number;
  price: number;
}

export interface Game {
  id: string;
  version: number;
  online: boolean;
  multiplayerType: MultiplayerType;
  gameSpecs: GameSpecs;
  achievements: Achievement[];
  supportedAiBots: AiBot[];
  updatedAt: Date;
  frontendPlayMountUrl: string;
  isFavourite?: boolean;
  supportsPlayerStats: boolean;
  supportsMatchReviews: boolean;
}