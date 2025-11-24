export const gameKeys = {
  all: ['games'] as const,
  byId: (id: string) => [...gameKeys.all, id] as const,
}