export const ticketKeys = {
  single: (gameId: string, matchId: string) => ['tickets', gameId, matchId] as const,
}