import { toast } from 'sonner';
import {
  Navigate,
  useNavigate,
  useParams,
  useSearchParams,
} from 'react-router';
import { useLobbyAutoJoin, useLobby } from '@/hooks/use-lobby.ts';
import { useQuery } from '@tanstack/react-query';
import { gameQueries } from '@/api/queries/game.ts';
import { useEffect } from 'react';
import { LobbyHeader } from '@/components/layout/lobby/lobby-header.tsx';
import { LobbyPlayerGrid } from '@/components/layout/lobby/lobby-player-grid.tsx';
import { LobbyActions } from '@/components/layout/lobby/lobby-actions.tsx';
import { useLobbySocket } from '@/hooks/use-lobby-socket.ts';

export default function Lobby() {
  const { id: gameId } = useParams();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const lobbyCode = searchParams.get('lobby');

  const { data: game } = useQuery(gameQueries.byId(gameId!));
  const { lobby, isError: isLobbyLoadError } = useLobby(gameId!, true);

  const { isErrorJoiningLobby, joinLobbyError } = useLobbyAutoJoin(
    gameId!,
    lobbyCode
  );

  const { isConnected } = useLobbySocket({
    lobbyId: lobby?.lobbyId,
    gameId: game?.id,
    queryType: 'current',
  });

  useEffect(() => {
    if (isLobbyLoadError) {
      toast.error('Failed to load lobby. Redirecting...');
      navigate('/games');
    }
  }, [isLobbyLoadError, navigate]);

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

  // Guards

  if (lobby?.status === 'INGAME') {
    return <Navigate to={`/games/${gameId}/play`} />;
  }

  return (
    <div className="px-6 mt-9 pb-24">
      <section className="max-w-7xl mx-auto space-y-12 lg:space-y-6">
        <div>
          <LobbyHeader gameId={gameId!} />
          <LobbyPlayerGrid gameId={gameId!} />
          <LobbyActions gameId={gameId!} />
        </div>
      </section>
    </div>
  );
}
