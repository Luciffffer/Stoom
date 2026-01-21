import { useMutation } from '@tanstack/react-query';
import { trackGamePageView } from '@/services/analytics/AnalyticsService.ts';

export function useGamePageView() {
  return useMutation({
    mutationFn: (gameId: string) => trackGamePageView(gameId),

    // analytics should not cause errors in the app
    onError: () => {
      // ignore errors
    },
  });
}
