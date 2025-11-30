import { gameQueries } from '@/api/queries/game';
import ImageSelect from '@/components/layout/image-select';
import { toSentenceCase } from '@/lib/strings';
import { Gamepad2, Play, WifiOff } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { useQuery } from '@tanstack/react-query';
import { useParams } from 'react-router';
import { toast } from 'sonner';
import { LobbyDialog } from '@/components/layout/lobby/lobby-dialog.tsx';
import { useContext, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useLobby } from '@/hooks/use-lobby.ts';
import AchievementsList from '@/components/layout/game/achievements-list';

function GameDetail() {
  const { id } = useParams();

  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const { data: game, isLoading, isError } = useQuery(gameQueries.byId(id!));
  const { isAuthenticated } = useContext(SecurityContext);
  const { lobby } = useLobby();

  if (isError) {
    toast.error('Failed to load game details. Please try again later.');
  }

  const allImages = game
    ? [game.gameSpecs.coverImageUrl, ...game.gameSpecs.screenshotUrls]
    : [];

  return (
    <div className="px-6 mt-9 pb-24">
      <section className="max-w-7xl mx-auto grid grid-cols-1 lg:grid-cols-7 gap-12 lg:gap-6">
        <div className="lg:col-span-5">
          <ImageSelect images={allImages.map(url => ({ url }))} />
          <div className="flex flex-col md:flex-row gap-12 md:gap-6 justify-between mt-6">
            <div className="w-full">
              <h1 className="text-4xl font-bold">
                {isLoading || isError ? (
                  <Skeleton className="h-12 w-full max-w-lg" />
                ) : (
                  game?.gameSpecs.title
                )}
              </h1>
              <p aria-label="publisher" className="text-muted-foreground mt-2">
                {isLoading || isError ? (
                  <Skeleton className="h-6 w-32 mt-2" />
                ) : (
                  `by ${game?.gameSpecs.publisher}`
                )}
              </p>
              <ul className="flex flex-wrap gap-2 mt-6">
                {(isLoading || isError) &&
                  Array.from({ length: 4 }).map((_, index) => (
                    <Skeleton
                      key={index}
                      className="h-8 w-20 rounded-full"
                    ></Skeleton>
                  ))}

                {game &&
                  !isLoading &&
                  !isError &&
                  game.gameSpecs.categories.map(category => (
                    <li
                      key={category}
                      className="border shadow-xs px-4 rounded-full h-8 flex items-center text-sm font-medium
                        hover:text-accent-foreground bg-input/30 border-input"
                    >
                      {toSentenceCase(category)}
                    </li>
                  ))}
              </ul>
            </div>
            {game && game.online ? (
              <>
                <Button
                  className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto"
                  size="lg"
                  onClick={() => setIsDialogOpen(true)}
                  disabled={!isAuthenticated()}
                >
                  {lobby ? (
                    <Gamepad2 className="w-4! h-4!" />
                  ) : (
                    <Play className="w-4! h-4!" />
                  )}
                  {lobby ? 'Current lobby' : 'Play'}
                </Button>
                {game && (
                  <LobbyDialog
                    open={isDialogOpen}
                    onOpenChange={setIsDialogOpen}
                    game={game}
                  />
                )}
              </>
            ) : (
              <Button
                className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto
                  bg-muted"
                size="lg"
                disabled
              >
                <WifiOff />
                Game is offline
              </Button>
            )}
          </div>
          <p className="mt-12 md:mt-6 text-muted-foreground">
            {isLoading || isError ? (
              <div className="flex flex-col gap-2">
                <Skeleton className="h-6 w-full max-w-3xl" />
                <Skeleton className="h-6 w-full max-w-4/5" />
                <Skeleton className="h-6 w-full max-w-3/5" />
              </div>
            ) : (
              game?.gameSpecs.description
            )}
          </p>
        </div>
        <div className="col-span-1 lg:col-span-2">
          {isLoading || isError ? (
            <Skeleton className="bg-muted rounded-lg aspect-16/5 w-full" />
          ) : (
            <img
              src={game?.gameSpecs.bannerImageUrl}
              alt="Banner"
              className="bg-muted rounded-lg"
            />
          )}
          <AchievementsList
            achievements={!isError ? game?.achievements || null : null}
          />
        </div>
      </section>
    </div>
  );
}

export default GameDetail;
