import { trackGamePageView } from '@/services/analytics/AnalyticsService.ts';

export const analyticsMutations = {
  gamePageView: () =>
    ({
      mutationFn: (gameId: string) => trackGamePageView(gameId),
    }) as const,
};
