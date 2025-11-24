export interface GameSpecs {
  title: string;
  description: string;
}

export interface Game {
  id: string;
  version: number;
  gameSpecs: GameSpecs;
}