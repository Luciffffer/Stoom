const COSMETIC = 'COSMETICS' as const;

export const cosmeticKeys = {
  all: [COSMETIC] as const,
  byType: (type?: string) => [COSMETIC, 'TYPE', type] as const,
};
