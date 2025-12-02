import { gameQueries } from '@/api/queries/game';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import securityContext from '@/context/security/security-context';
import { useLastLobby } from '@/hooks/use-lobby';
import { useQuery } from '@tanstack/react-query';
import { AlertCircle, RefreshCw } from 'lucide-react';
import { useContext, useEffect, useState } from 'react';
import { Link, Navigate, useParams } from 'react-router';
import { toast } from 'sonner';

function Play() {
  const { isAuthenticated, isInitialised } = useContext(securityContext);
  const { id } = useParams();

  // state to track iframe health
  const [iframeError, setIframeError] = useState(false);
  const [iframeKey, setIframeKey] = useState(0);

  // Fetch game to verify online status and get details
  const {
    data: game,
    isLoading: isLoadingGame,
    isError: isErrorGame,
  } = useQuery(gameQueries.byId(id!));

  // Get last lobby for the game
  const {
    lastLobby,
    isLoading: isLoadingLastLobby,
    isError: isErrorLastLobby,
  } = useLastLobby(id);

  const isLoading = isLoadingGame || isLoadingLastLobby;
  const isError = isErrorGame || isErrorLastLobby;

  if (isError) {
    toast.error('Failed to load game details. Please try again later.');
  }

  const gameUrl =
    game && lastLobby
      ? `${game.frontendPlayMountUrl}/${lastLobby?.sessionId || ''}`
      : null;

  // Check if the server is reachable
  useEffect(() => {
    if (!gameUrl) return;

    // eslint-disable-next-line react-hooks/set-state-in-effect
    setIframeError(false);

    fetch(gameUrl, { mode: 'no-cors' })
      .then(() => setIframeError(false))
      .catch(() => setIframeError(true));
  }, [gameUrl, iframeKey]);

  if (isInitialised && !isAuthenticated()) {
    return <Navigate to="/" replace />;
  }

  const handleRetry = () => {
    setIframeError(false);
    setIframeKey(prevKey => prevKey + 1);
  };

  return (
    <div className="px-6">
      <div className="max-w-7xl mx-auto grid grid-cols-1 lg:grid-cols-4 gap-9 py-9 min-h-[calc(100vh-4.5rem)]">
        <section className="lg:col-span-3 flex justify-center items-center h-full w-full bg-muted rounded-lg">
          {isLoading || isError ? (
            <Skeleton className="w-full h-full" />
          ) : iframeError ? (
            <div
              className="w-full h-full bg-muted rounded-lg flex flex-col items-center justify-center 
                text-muted-foreground p-6 text-center border-2 border-dashed"
            >
              <AlertCircle className="w-12 h-12 mb-4 text-destructive" />
              <h3 className="text-xl font-bold text-foreground mb-4">
                Connection Failed
              </h3>
              <p className="mb-6 max-w-md">
                We couldn't connect to the game server. It might be offline or
                blocked by your network.
              </p>
              <Button onClick={handleRetry} variant="outline">
                <RefreshCw className="w-4 h-4 mr-2" />
                Try Again
              </Button>
            </div>
          ) : (
            <iframe
              key={iframeKey}
              src={gameUrl || ''}
              title="Game Play"
              className="w-full h-full border-0 rounded-lg bg-muted"
              allow="fullscreen; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
              allowFullScreen
            />
          )}
        </section>
        <aside className="h-full flex flex-col gap-6">
          {lastLobby?.status === 'ENDED' && (
            <div className="p-6 bg-muted rounded-md">
              <h2 className="text-2xl font-bold text-center">Game Over</h2>
              <p className="text-muted-foreground mt-3 text-sm">
                Your last game has ended. You can start a new game from the game
                page.
              </p>
              <Button className="mt-6 w-full">
                <Link to={`/games/${id}`}>Go to Game Page</Link>
              </Button>
            </div>
          )}
          <Skeleton className="w-full h-full"></Skeleton>
        </aside>
      </div>
    </div>
  );
}

export default Play;
