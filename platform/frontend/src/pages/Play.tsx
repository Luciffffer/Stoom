import ErrorState from '@/components/layout/play/error-state';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import securityContext from '@/context/security/security-context';
import { usePlay } from '@/hooks/use-play';
import { useContext, useEffect, useState } from 'react';
import { Link, Navigate, useParams } from 'react-router';
import { toast } from 'sonner';
import { Chat } from '@/components/layout/social/messages/chat/chat.tsx';
import { LayoutContext } from '@/context/layout/layout-context.tsx';
import { BotMessageSquareIcon, MessageSquareMore, Monitor } from 'lucide-react';
import { useLobbySocket } from '@/hooks/use-lobby-socket.ts';
import { useSendAiMessage } from '@/hooks/chat/use-send-message.ts';

function Play() {
  const { isAuthenticated, isInitialised, loggedInUser } =
    useContext(securityContext);
  const { id } = useParams();

  const { gameUrl, lobby, game, isLoading, isError } = usePlay(id);

  const { isConnected } = useLobbySocket({
    lobbyId: lobby?.lobbyId,
    gameId: id,
    queryType: 'last',
  });

  // state to track iframe health
  const [iframeError, setIframeError] = useState(false);
  const [iframeKey, setIframeKey] = useState(0);

  const { openConversation } = useContext(LayoutContext);
  const { handleSendAiBotMessage } = useSendAiMessage();

  useEffect(() => {
    if (isError) {
      toast.error('Failed to load game details. Please try again later.');
    }
  }, [isError]);

  useEffect(() => {
    if (!isConnected && lobby?.matchId) {
      toast.loading('Reconnecting to lobby...', { id: 'game-connection' });
    } else {
      toast.dismiss('game-connection');
    }
  }, [isConnected, lobby?.matchId]);

  // Check if the server is reachable
  useEffect(() => {
    if (!gameUrl) return;

    // eslint-disable-next-line react-hooks/set-state-in-effect
    setIframeError(false);
    fetch(gameUrl, { mode: 'no-cors' })
      .then(() => setIframeError(false))
      .catch(() => setIframeError(true));
  }, [gameUrl, iframeKey]);

  useEffect(() => {
    if (lobby?.matchIntegrityViolation) {
      toast.warning(lobby?.matchIntegrityViolationMessage, {
        id: 'match-integrity',
        duration: Infinity,
      });
    } else {
      toast.dismiss('match-integrity');
    }
  }, [lobby?.matchIntegrityViolation, lobby?.matchIntegrityViolationMessage]);

  // Auth check
  if (isInitialised && !isAuthenticated()) {
    return <Navigate to="/" replace />;
  }

  const handleRetry = () => {
    setIframeError(false);
    setIframeKey(prevKey => prevKey + 1);
  };

  const isLocalGame = game?.multiplayerType === 'LOCAL';
  const isHost = lobby?.humanPlayers?.[0]?.playerId === loggedInUser?.id;

  return (
    <div className="px-6">
      <div className="max-w-7xl mx-auto grid grid-cols-1 lg:grid-cols-4 gap-9 py-9 min-h-[calc(100vh-4.5rem)] lg:max-h-[calc(100vh-4.5rem)] grid-rows-[minmax(0,1fr)]">
        <section className="order-2 lg:order-1  lg:col-span-3 flex justify-center items-center h-full w-full bg-muted rounded-lg lg:min-h-full  min-h-[calc(100vh-4.5rem)]">
          {isLoading || isError ? (
            <Skeleton className="w-full h-full" />
          ) : iframeError || !gameUrl ? (
            <ErrorState handleRetry={handleRetry} />
          ) : isLocalGame && !isHost ? (
            <div className="flex flex-col items-center justify-center p-12 text-center bg-muted rounded-lg h-full w-full">
              <div className="bg-primary/10 p-4 rounded-full mb-6">
                <Monitor className="h-12 w-12 text-primary" />
              </div>
              <h2 className="text-2xl font-bold mb-2">
                Local Match in Progress
              </h2>
              <p className="text-muted-foreground max-w-md">
                This game is being played locally on the host's computer. You
                can still chat with other players while you play!
              </p>
            </div>
          ) : (
            <iframe
              key={iframeKey}
              src={gameUrl}
              title="Game Play"
              className="w-full h-full border-0 rounded-lg bg-muted"
              allow="fullscreen; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
              allowFullScreen
            />
          )}
        </section>

        <aside className="order-1 lg:order-2 h-full flex flex-col gap-6">
          {lobby?.status === 'ENDED' && (
            <div className="p-6 bg-muted rounded-md">
              <h2 className="text-2xl font-bold text-center">Game Over</h2>
              <p className="text-muted-foreground mt-3 text-sm text-center">
                Your last game has ended. You can start a new game from the game
                page.
              </p>
              <Button className="mt-6 w-full" asChild>
                <Link to={`/games/${id}`}>Go to Game Page</Link>
              </Button>
            </div>
          )}
          <div className="hidden lg:block w-full">
            <Button
              variant="outline"
              size="lg"
              className="w-full"
              onClick={handleSendAiBotMessage}
            >
              Help
              <BotMessageSquareIcon />
            </Button>
          </div>

          {lobby?.humanPlayers &&
            lobby?.humanPlayers.length > 1 &&
            (lobby?.conversationId ? (
              <>
                <div className="flex-1 hidden lg:flex max-h-full lg:min-h-0 overflow-y-auto flex-col gap-4 px-5 py-5 lg:bg-transparent bg-sidebar rounded-md">
                  <Chat conversationId={lobby.conversationId} />
                </div>
                <div className="lg:hidden flex justify-center w-full gap-4">
                  <Button
                    variant="outline"
                    className="h-15 rounded-md px-10! gap-5 text-md"
                    onClick={() => openConversation(lobby.conversationId!)}
                  >
                    <MessageSquareMore className="h-6! w-6!" />
                    Open chat
                  </Button>
                  <Button
                    variant="outline"
                    className="h-15 rounded-md px-10! gap-5 text-md"
                    onClick={handleSendAiBotMessage}
                  >
                    <BotMessageSquareIcon className="h-6! w-6!" />
                    Help
                  </Button>
                </div>
              </>
            ) : (
              <Skeleton className="w-full h-full" />
            ))}
        </aside>
      </div>
    </div>
  );
}

export default Play;
