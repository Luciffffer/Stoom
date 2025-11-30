import { gameQueries } from '@/api/queries/game';
import ImageSelect from '@/components/layout/image-select';
import { toSentenceCase } from '@/lib/strings';
import { Gamepad2, Play, ShoppingCart } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { useQuery } from '@tanstack/react-query';
import { toast } from 'sonner';
import { LobbyDialog } from '@/components/layout/lobby/lobby-dialog.tsx';
import { useContext, useEffect, useState } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import AchievementsList from '@/components/layout/game/achievements-list';
import { OrderConfirmationDialog } from '@/components/layout/order/OrderConfirmationDialog.tsx';
import { useParams, useSearchParams } from 'react-router';
import { orderQueries } from '@/api/queries/order.ts';

function GameDetail() {
  const { id } = useParams();
  const [searchParams] = useSearchParams();
  const orderId = searchParams.get('orderId');

  const [isLobbyDialogOpen, setIsLobbyDialogOpen] = useState(false);
  const [isOrderDialogOpen, setIsOrderDialogOpen] = useState(false);

  const {
    data: game,
    isLoading,
    isError,
    refetch: refetchGame,
  } = useQuery(gameQueries.byId(id!));

  const { isAuthenticated, loggedInUser } = useContext(SecurityContext);

  const {
    data: ownership,
    isLoading: isLoadingOwnership,
    isError: isErrorOwnership,
  } = useQuery(gameQueries.ownership(id!));

  const {
    data: order,
    isLoading: isLoadingOrder,
    isError: isErrorOrder,
  } = useQuery(orderQueries.byId(orderId!));

  if (isError) {
    toast.error('Failed to load game details. Please try again later.');
  }

  if (isErrorOrder) {
    toast.error('Failed to fetch order');
  }

  useEffect(() => {
    if (!isLoadingOrder && order) {
      // TODO: search for better fix
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setIsOrderDialogOpen(true);
    }
  }, [isLoadingOrder, order]);

  const allImages = game
    ? [game.gameSpecs.coverImageUrl, ...game.gameSpecs.screenshotUrls]
    : [];

  function handlePlayButtonClicked() {
    console.log('Play button clicked');
    setIsLobbyDialogOpen(true);
  }

  function handleBuyButtonClicked() {
    console.log('Buy button clicked');
    // refetchGame information to display newest data
    refetchGame();

    setIsOrderDialogOpen(true);
  }

  return (
    <>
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
                <p
                  aria-label="publisher"
                  className="text-muted-foreground mt-2"
                >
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

              {ownership?.owns ? (
                // --- PLAY BUTTON ---
                <Button
                  className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto"
                  size="lg"
                  onClick={handlePlayButtonClicked}
                  disabled={!isAuthenticated()}
                >
                  <Play className="w-4 h-4" />
                  Play
                </Button>
              ) : (
                // --- BUY NOW BUTTON ---
                <Button
                  className="sm:w-52 h-12 text-base font-medium w-full transition-colors ml-auto"
                  size="lg"
                  onClick={handleBuyButtonClicked}
                  disabled={!isAuthenticated()}
                >
                  <ShoppingCart className="w-4 h-4" />
                  Buy Now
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

      {game && (
        <>
          <LobbyDialog
            open={isLobbyDialogOpen}
            onOpenChange={setIsLobbyDialogOpen}
            game={game}
          />

          <OrderConfirmationDialog
            isOpen={isOrderDialogOpen}
            setIsOpen={setIsOrderDialogOpen}
            loggedInUser={loggedInUser!}
            game={game}
            order={order}
            shouldShowSkeleton={isLoading}
          />
        </>
      )}
    </>
  );
}

export default GameDetail;
