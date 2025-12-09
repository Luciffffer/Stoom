import { ticketQueries } from "@/api/queries/ticket";
import { useQuery } from "@tanstack/react-query";

export function useTicket(gameId?: string, matchId?: string, enabled = false) {
  const {
    data: ticket,
    isLoading,
    isError,
    status
  } = useQuery(
    ticketQueries.getTicket(gameId!, matchId!, enabled)
  );

  return {
    ticket,
    isLoading,
    isError,
    status
  }
}