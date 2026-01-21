import { gameQueries } from '@/api/queries/game';
import { achievementQueries } from '@/api/queries/achievement';
import ImageSelect from '@/components/layout/image-select';
import { toSentenceCase } from '@/lib/strings';
import { Skeleton } from '@/components/ui/skeleton';
import { useQuery } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useContext, useEffect, useMemo, useRef, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import AchievementsList from '@/components/layout/game/achievements-list';
import { BuyButton } from '@/components/layout/game/buy-button';
import PlayButton from '@/components/layout/game/play-button';
import { useParams, useSearchParams } from 'react-router';
import FavouriteButton from '@/components/layout/game/favourite-button.tsx';
import { OrderConfirmationDialog } from '@/components/layout/order/order-confirmation-dialog.tsx';
import { Button } from '@/components/ui/button.tsx';
import { useGamePageView } from '@/hooks/analytics/useGamePageView.ts';
import Leaderboard from '@/components/layout/game/leaderboard';
import LobbyHistory from '@/components/layout/game/lobby-history';

function GameDetail() {
  const { id } = useParams();

  const { isAuthenticated, loggedInUser, isInitialised, login } =
    useContext(SecurityContext);

  const {
    data: game,
    isLoading,
    isError,
    refetch: refetchGame,
  } = useQuery(gameQueries.byId(id!, isInitialised));

  const [searchParams, setSearchParams] = useSearchParams();

  const orderId = searchParams.get('orderId');
  const [isOrderDialogOpen, setIsOrderDialogOpen] = useState(orderId != null);
  const canShowDialog = loggedInUser && game;

  const { mutate: trackGamePageView } = useGamePageView();

  const hasTrackedView = useRef(false);

  useEffect(() => {
    if (!isInitialised) return;
    if (!id) return;
    if (hasTrackedView.current) return;

    trackGamePageView(id);
    hasTrackedView.current = true;
  }, [id, isInitialised, trackGamePageView]);

  const { data: ownership, isLoading: isLoadingOwnership } = useQuery({
    ...gameQueries.ownership(id!),
    enabled: isInitialised && isAuthenticated(),
  });

  const { data: userAchievements } = useQuery({
    ...achievementQueries.byUserId(loggedInUser?.id ?? ''),
    enabled: isInitialised && !!loggedInUser?.id,
  });

  // Filter user achievements to only include those from the current game
  const unlockedAchievementIds = useMemo(() => {
    if (!userAchievements || !id) return undefined;
    return userAchievements
      .filter(ua => ua.gameId === id)
      .map(ua => ua.achievementId);
  }, [userAchievements, id]);

  if (isError) {
    toast.error('Failed to load game details. Please try again later.');
  }

  const allImages = game
    ? [game.gameSpecs.coverImageUrl, ...game.gameSpecs.screenshotUrls]
    : [];

  return (
    <>
      <div className="px-6 mt-9 pb-12">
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
                <div className="text-muted-foreground mt-2">
                  {isLoading || isError ? (
                    <Skeleton className="h-6 w-32 mt-2" />
                  ) : (
                    <p aria-label="publisher">by {game?.gameSpecs.publisher}</p>
                  )}
                </div>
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

              {(isLoading || isError) && <Skeleton className="h-12 w-52" />}

              <div className="flex items-center gap-1 sm:items-center">
                {isLoading || isLoadingOwnership || isError ? (
                  <Skeleton className="h-12 w-52" />
                ) : !isAuthenticated() ? (
                  <Button
                    className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto"
                    size="lg"
                    onClick={login}
                    disabled={!isInitialised}
                  >
                    Login
                  </Button>
                ) : ownership?.owns ? (
                  <PlayButton game={game!} />
                ) : (
                  <BuyButton
                    refetchGame={refetchGame}
                    game={game!}
                    isLoadingGame={isLoading}
                    isOrderDialogOpen={isOrderDialogOpen}
                    setIsOrderDialogOpen={setIsOrderDialogOpen}
                  />
                )}

                {canShowDialog && (
                  <OrderConfirmationDialog
                    isOpen={isOrderDialogOpen}
                    setIsOpen={setIsOrderDialogOpen}
                    loggedInUser={loggedInUser}
                    game={game}
                    orderId={orderId ?? undefined}
                    shouldShowSkeleton={isLoading}
                    removeOrderIdFromUrl={() => {
                      // Remove orderId so it does not reopen the dialog on refresh
                      const newParams = new URLSearchParams(searchParams);
                      newParams.delete('orderId');
                      setSearchParams(newParams, { replace: true });
                    }}
                  />
                )}

                {isAuthenticated() && (
                  <FavouriteButton game={game} key={game?.id} />
                )}
              </div>
            </div>
            <div className="mt-12 md:mt-6 text-muted-foreground">
              {isLoading || isError ? (
                <div className="flex flex-col gap-2">
                  <Skeleton className="h-6 w-full max-w-3xl" />
                  <Skeleton className="h-6 w-full max-w-4/5" />
                  <Skeleton className="h-6 w-full max-w-3/5" />
                </div>
              ) : (
                <p>{game?.gameSpecs.description}</p>
              )}
            </div>

            {game && game.online && game.supportsPlayerStats && (
              <Leaderboard game={game} />
            )}

            {game &&
              game.online &&
              game.supportedAiBots &&
              isInitialised &&
              ownership?.owns &&
              isAuthenticated() && <LobbyHistory game={game} />}
          </div>
          <aside className="col-span-1 lg:col-span-2">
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
              unlockedAchievementIds={unlockedAchievementIds}
            />
          </aside>
        </section>
      </div>
    </>
  );
}

export default GameDetail;
