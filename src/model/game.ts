export interface GameSpecs {
    title: string;
    description: string;
    publisher: string;
    bannerImageUrl: string;
    coverImageUrl: string;
    screenshotUrls: string[];
    categories: string[];
    playerCount: number;
}

export interface Game {
    id: string;
    version: number;
    online: boolean;
    gameSpecs: GameSpecs;
    updatedAt: Date;
}