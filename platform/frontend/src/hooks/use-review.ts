import { gameQueries } from "@/api/queries/game";
import { lobbyQueries } from "@/api/queries/lobby";
import { useQuery } from "@tanstack/react-query";
import { toast } from "sonner";
import { useTicket } from "./use-ticket";

export function useReview(gameId: string, lobbyId: string) {
  // Fetch game
  const gameQuery = useQuery({
    ...gameQueries.byId(gameId!),
    enabled: !!gameId,
  });

  // Fetch lobby
  const lobbyQuery = useQuery(lobbyQueries.byId(lobbyId));

  // Fetch ticket
  const shouldFetchTicket = !!gameQuery.data && !!lobbyQuery.data;

  const ticketQuery = useTicket(gameId, lobbyQuery.data?.matchId, shouldFetchTicket);

  // Derive state
  const isLoading =
    gameQuery.isLoading ||
    lobbyQuery.isLoading ||
    ticketQuery.isLoading;

  const isError =
    gameQuery.isError ||
    lobbyQuery.isError ||
    ticketQuery.isError;

  if (isError) {
    toast.error("Failed to load review data. Please try again later.");
  }

  let gameUrl;
  if (!isLoading && !isError) {
    gameUrl = `${gameQuery.data!.frontendPlayMountUrl}/${ticketQuery.ticket}/review`;
  }

  return {
    // Data
    game: gameQuery.data,
    lobby: lobbyQuery.data,
    ticket: ticketQuery.ticket,
    gameUrl: gameUrl || null,
    
    // State
    isLoading,
    isError,
  }
}