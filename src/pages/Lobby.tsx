import { toast } from 'sonner';
import { RippleButton } from '@/components/ui/ripple-button';

import {
  Navigate,
  useNavigate,
  useParams,
  useSearchParams,
} from 'react-router';
import { LobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card.tsx';
import { Button } from '@/components/ui/button.tsx';
import { Link2 } from 'lucide-react';
import {
  useJoinLobby,
  useLeaveLobby,
  useLobby,
  useUpdatePlayerReadyStatus,
} from '@/hooks/use-lobby.ts';
import { usePlayers } from '@/hooks/use-players.ts';
import { LoadingLobbyPlayerCard } from '@/components/layout/lobby/lobby-player-card-loading.tsx';
import { toSentenceCase } from '@/lib/strings.ts';
import { useQuery } from '@tanstack/react-query';
import { gameQueries } from '@/api/queries/game.ts';
import { useContext, useEffect } from 'react';
import securityContext from '@/context/security/security-context.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import { Spinner } from '@/components/ui/spinner.tsx';
import { useLobbySocket } from '@/hooks/use-lobby-socket.ts';

export default function Lobby() {
  const { id } = useParams();

  const [searchParams] = useSearchParams();

  // data retrieval

  const { data: game } = useQuery(gameQueries.byId(id!));

  const { lobby, isError, isLoading } = useLobby(id!, true);

  const {
    players,
    isError: hasPlayersError,
    isLoading: isLoadingPlayers,
  } = usePlayers(lobby?.humanPlayers?.map(p => p.playerId) ?? []); // Because the playerIds are inside of a humanPlayers array we first need to map them out

  // mutation

  const { leaveLobbyMutation } = useLeaveLobby(id!);

  const { joinLobbyMutation, isErrorJoiningLobby, joinLobbyError } =
    useJoinLobby(game ? game.id : '');

  const {
    updateReadyStatusMutation,
    isError: isErrorUpdatingReadyStatus,
    error: updatingReadyStatusError,
  } = useUpdatePlayerReadyStatus(game ? game.id : '');

  // security

  const { isAuthenticated, loggedInUser } = useContext(securityContext);

  // Map of playerId to isReady status for quick lookup
  const playerReadyStatusMap = new Map(
    lobby?.humanPlayers?.map(humanPlayer => [
      humanPlayer.playerId,
      humanPlayer.isReady,
    ]) ?? []
  );

  const { isConnected } = useLobbySocket({
    lobbyId: lobby?.lobbyId,
    gameId: game?.id,
  });

  const lobbyCode = searchParams.get('lobby'); // Check for ?lobby=CODE

  useEffect(
    () => {
      if (lobbyCode && isAuthenticated()) {
        console.log('Joining lobby with code:', lobbyCode);

        // Open the lobby dialog on the next tick to ensure proper rendering
        setTimeout(() => {
          joinLobbyMutation(lobbyCode);
        }, 0);
      }
    },
    [lobbyCode, isAuthenticated, joinLobbyMutation] // run effect if lobbyCode changes or auth status changes
  );

  const navigate = useNavigate();

  // useEffect(() => {
  //   if (!isLoading && isAuthenticated() && !lobbyCode && !lobby) {
  //     toast.error('No lobby found. Please join a lobby to continue.');
  //     navigate(`/games/${id}`);
  //   }
  // }, [isLoading, isAuthenticated, lobbyCode, lobby, navigate, id]);

  const handleLeaveLobby = () => {
    leaveLobbyMutation(undefined, {
      onSuccess: () => navigate(`/games/${id}`),
      onError: () => toast.error('Failed to leave lobby. Please try again.'),
    });
  };

  const handleCopyInvite = async () => {
    if (!lobby?.inviteCode) return;

    try {
      const url = new URL(window.location.href);
      url.searchParams.set('lobby', lobby.inviteCode);

      await navigator.clipboard.writeText(url.toString());
      toast.success('Invite copied to clipboard');
    } catch {
      toast.error('Failed to copy invite');
    }
  };

  if (isError) {
    toast.error('Failed to load game details. Please try again later.');
  }

  // Show reconnecting toast if disconnected
  useEffect(() => {
    if (!isConnected && lobby?.lobbyId) {
      toast.loading('Reconnecting to lobby...', { id: 'lobby-connection' });
    } else {
      toast.dismiss('lobby-connection');
    }
  }, [isConnected, lobby?.lobbyId]);

  if (isErrorJoiningLobby) {
    toast.error(
      joinLobbyError?.response?.data.message ||
        'Failed to join lobby. Please try again later.'
    );
  }

  if (isErrorUpdatingReadyStatus) {
    toast.error(
      updatingReadyStatusError?.response?.data.message ||
        'Failed to update ready status. Please try again later.'
    );
  }

  if (hasPlayersError) {
    toast.error('Failed to load players. Please try again later.');
  }

  if (lobby?.status === 'INGAME') {
    // redirect to play session
    return <Navigate to={`/games/${id}/play`} />;
  }

  const maxPlayers = lobby?.maxPlayers ?? 0;
  const filledCount = (players?.length || 0) + (lobby?.aiPlayers?.length || 0);
  const emptySlots = Math.max(0, maxPlayers - filledCount);
  const aiPlayers = lobby?.aiPlayers ?? [];

  return (
    <>
      <div className="px-6 mt-9 pb-24">
        <section className="max-w-7xl mx-auto grid grid-cols-1 lg:grid-cols-7 gap-12 lg:gap-6 ">
          <div className="lg:col-span-7">
            <div className="grid grid-cols-3 items-center gap-6 w-full">
              {isLoading || !lobby ? (
                <>
                  <Skeleton className="h-10 w-52" />
                  <Skeleton className="h-10 w-40" />
                </>
              ) : (
                <>
                  <h1 className="text-3xl font-bold">
                    {toSentenceCase(lobby?.type || '')} lobby
                  </h1>
                  <h1 className="text-3xl font-bold text-center">
                    {toSentenceCase(game?.id || '')}
                  </h1>
                </>
              )}

              <div className="flex justify-end gap-6">
                {isLoading ? (
                  <Skeleton className="h-9 w-28" />
                ) : (
                  <RippleButton
                    variant="destructive"
                    onClick={handleLeaveLobby}
                    disabled={lobby?.status != 'PREGAME'}
                  >
                    Leave lobby
                  </RippleButton>
                )}

                {lobby?.type === 'PRIVATE' && (
                  <Button variant="secondary" onClick={handleCopyInvite}>
                    <Link2 />
                    Copy invite link
                  </Button>
                )}
              </div>
            </div>

            {/*Players section*/}

            <div className="flex flex-wrap items-center justify-center gap-8 py-8 mt-6">
              {isLoadingPlayers || hasPlayersError || isLoading || !lobby ? (
                <>
                  <Skeleton className="h-68 w-44" />
                  <Skeleton className="h-68 w-44" />
                </>
              ) : (
                <>
                  {players?.map(player => (
                    <LobbyPlayerCard
                      key={player.id}
                      imageUrl={player.profile?.avatarUrl}
                      name={player.username}
                      ready={playerReadyStatusMap.get(player.id) ?? false}
                    />
                  ))}

                  {Array.from({ length: emptySlots }, (_, i) => (
                    <LoadingLobbyPlayerCard key={`empty-${i}`} />
                  ))}

                  {aiPlayers?.map(player => {
                    const aiBot = game?.supportedAiBots.find(
                      bot => bot.id === player.aiTypeId
                    );
                    return (
                      <LobbyPlayerCard
                        key={player.playerId}
                        imageUrl={aiBot?.iconUrl ?? '/img/robot.jpg'}
                        name={aiBot?.difficultyLevel ?? 'AI'}
                        ready={true}
                      />
                    );
                  })}
                </>
              )}
            </div>

            <div className="flex flex-wrap items-center justify-center gap-8 py-8">
              {isLoading || !lobby ? (
                <>
                  <Skeleton className="h-10 w-28" />
                  <Skeleton className="h-10 w-28" />
                </>
              ) : (
                <>
                  {lobby?.status === 'PREGAME' && (
                    <RippleButton
                      variant={
                        playerReadyStatusMap.get(loggedInUser?.id ?? '')
                          ? 'secondary'
                          : 'default'
                      }
                      onClick={() => {
                        const readyStatus = playerReadyStatusMap.get(
                          loggedInUser?.id ?? ''
                        );
                        if (readyStatus !== undefined) {
                          updateReadyStatusMutation(!readyStatus);
                        }
                      }}
                    >
                      {playerReadyStatusMap.get(loggedInUser?.id ?? '')
                        ? 'Not ready'
                        : 'Ready up'}
                    </RippleButton>
                  )}
                </>
              )}
              {lobby?.status === 'START_REQUESTED' && (
                <div
                  role="status"
                  aria-live="polite"
                  className="flex items-center gap-3"
                >
                  <Spinner className="w-8 h-8 text-primary" />
                  <span className="text-sm">Loading game…</span>
                </div>
              )}
            </div>
          </div>
        </section>
      </div>
    </>
  );
}
