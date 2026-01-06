import api from '@/lib/api.ts';

export async function trackGamePageView(gameId: string): Promise<void> {
  await api.post('/analytics/game-view', {
    gameId,
  });
}
