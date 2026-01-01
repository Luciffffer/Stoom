export type CosmeticType = 'AVATAR_FRAME' | 'GAME_FRAME';

export interface Cosmetic {
  id: string;
  name: string;
  description: string;
  imageUrl: string;
  previewImageUrl: string;
  tokenPrice: number;
  cosmeticType: CosmeticType;
  owned: boolean;
  active: boolean;
}
