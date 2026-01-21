import type { UseQueryOptions } from "@tanstack/react-query";
import { ticketKeys } from "../keys/ticket";
import api from "@/lib/api";

export const ticketQueries = {
  getTicket: (gameId: string, matchId: string, enabled = true): UseQueryOptions => ({
    queryKey: ticketKeys.single(gameId, matchId),
    queryFn: async (): Promise<string> => {
      const { data } = await api.get(`/games/${gameId}/matches/${matchId}/ticket`);
      return data.ticket;
    },
    enabled: !!gameId && !!matchId && enabled,
    gcTime: 0,
    staleTime: 0,
    retry: false
  })
}