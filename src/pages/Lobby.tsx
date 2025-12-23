import { toast } from 'sonner';

import {
  Navigate,
  useNavigate,
  useParams,
  useSearchParams,
} from 'react-router';
import { useJoinLobby, useLobby } from '@/hooks/use-lobby.ts';
import { useQuery } from '@tanstack/react-query';
import { gameQueries } from '@/api/queries/game.ts';
import { useContext, useEffect } from 'react';
import securityContext from '@/context/security/security-context.ts';
import { LobbyHeader } from '@/components/layout/lobby/lobby-header.tsx';
import { LobbyPlayerGrid } from '@/components/layout/lobby/lobby-player-grid.tsx';
import { LobbyActions } from '@/components/layout/lobby/lobby-actions.tsx';
import { useLobbySocket } from '@/hooks/use-lobby-socket.ts';

function useLobbyPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { isAuthenticated } = useContext(securityContext);

  const { data: game } = useQuery(gameQueries.byId(id!));
  const { lobby, isError } = useLobby(id!, true);

  const { joinLobbyMutation, isErrorJoiningLobby, joinLobbyError } =
    useJoinLobby(game ? game.id : '');

  const { isConnected } = useLobbySocket({
    lobbyId: lobby?.lobbyId,
    gameId: game?.id,
    queryType: 'current',
  });

  const lobbyCode = searchParams.get('lobby');

  useEffect(() => {
    if (lobbyCode && isAuthenticated()) {
      // Use a small timeout to ensure everything is ready
      const timer = setTimeout(() => {
        joinLobbyMutation(lobbyCode);
      }, 0);
      return () => clearTimeout(timer);
    }
  }, [lobbyCode, isAuthenticated, joinLobbyMutation]);

  useEffect(() => {
    if (isError) {
      toast.error('Failed to load lobby. Redirecting...');
      navigate('/games');
    }
  }, [isError, navigate]);

  useEffect(() => {
    if (!isConnected && lobby?.lobbyId) {
      toast.loading('Reconnecting to lobby...', { id: 'lobby-connection' });
    } else {
      toast.dismiss('lobby-connection');
    }
  }, [isConnected, lobby?.lobbyId]);

  useEffect(() => {
    if (isErrorJoiningLobby) {
      toast.error(
        joinLobbyError?.response?.data.message ||
          'Failed to join lobby. Please try again later.'
      );
    }
  }, [isErrorJoiningLobby, joinLobbyError]);

  return {
    gameId: id!,
    isGameActive: lobby?.status === 'INGAME',
  };
}

export default function Lobby() {
  const { gameId, isGameActive } = useLobbyPage();

  if (isGameActive) {
    return <Navigate to={`/games/${gameId}/play`} />;
  }

  return (
    <div className="px-6 mt-9 pb-24">
      <section className="max-w-7xl mx-auto space-y-12 lg:space-y-6">
        <div>
          <LobbyHeader gameId={gameId} />
          <LobbyPlayerGrid gameId={gameId} />
          <LobbyActions gameId={gameId} />
        </div>
      </section>
    </div>
  );
}
