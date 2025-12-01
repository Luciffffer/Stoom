import type { Achievement } from './achievement';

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
  gameSpecs: GameSpecs;
  achievements: Achievement[];
  updatedAt: Date;
  frontendPlayMountUrl: string;
}
