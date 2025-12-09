import { gameQueries } from "@/api/queries/game";
import { useQuery } from "@tanstack/react-query";
import { useLastLobby } from "./use-lobby";
import { useTicket } from "./use-ticket";

export function usePlay(gameId?: string) {

  // Fetch game
  const gameQuery = useQuery({
    ...gameQueries.byId(gameId!),
    enabled: !!gameId,
  });

  // Fetch lobby
  const lobbyQuery = useLastLobby(gameId);

  const shouldFetchTicket = !!gameQuery.data && !!lobbyQuery.lastLobby;

  const ticketQuery = useTicket(gameId, lobbyQuery.lastLobby?.matchId, shouldFetchTicket);

  // Derive state
  const isLoading =
    gameQuery.isLoading ||
    lobbyQuery.isLoading ||
    ticketQuery.isLoading;

  const isError =
    gameQuery.isError ||
    lobbyQuery.isError ||
    ticketQuery.isError;

  // Construct game URL
  const gameUrl =
    gameQuery.data && ticketQuery.ticket
      ? `${gameQuery.data.frontendPlayMountUrl}/${ticketQuery.ticket}`
      : null;
  
  return {
    // Data
    game: gameQuery.data,
    lobby: lobbyQuery.lastLobby,
    ticket: ticketQuery.ticket,
    gameUrl,

    // State
    isLoading,
    isError,
  }

}