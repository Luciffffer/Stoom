import { useCosmetics } from '@/hooks/cosmetic/use-cosmetic.ts';
import { toast } from 'sonner';
import CosmeticAvatarFrameCard from '@/components/layout/cosmetics/card/cosmetic-avatar-frame-card.tsx';
import type { Cosmetic } from '@/model/cosmetic.ts';
import { type ComponentType, useContext } from 'react';
import CosmeticGameFrameCard from '@/components/layout/cosmetics/card/cosmetic-game-frame-card.tsx';
import {
  Carousel,
  CarouselContent,
  CarouselItem,
  CarouselNext,
  CarouselPrevious,
} from '@/components/ui/carousel';
import {
  useActivateCosmetic,
  usePurchaseCosmetic,
} from '@/hooks/cosmetic/use-user-cosmetic.ts';
import SecurityContext from '@/context/security/security-context.ts';
import type { User } from '@/model/user.ts';

export interface CosmeticListProps {
  title?: string;
}

export interface CosmeticCardProps {
  cosmetic?: Cosmetic;
  isLoadingPurchase?: boolean;
  isLoadingActivate?: boolean;
  onBuy?: () => void;
  onActivate?: () => void;
  shouldShowSkeleton?: boolean;
  loggedInUser?: User;
}

const COSMETIC_TYPE_CONFIG: Record<
  string,
  {
    component: ComponentType<CosmeticCardProps>;
    title: string;
    gridClassName: string;
    useCarousel?: boolean;
  }
> = {
  AVATAR_FRAME: {
    component: CosmeticAvatarFrameCard,
    title: 'Avatar Frames',
    gridClassName:
      'grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4 w-full',
    useCarousel: true,
  },
  GAME_FRAME: {
    component: CosmeticGameFrameCard,
    title: 'Game Frames',
    gridClassName:
      'grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 w-full',
    useCarousel: false,
  },
};

export default function CosmeticList() {
  const { cosmetics, isLoading, isError } = useCosmetics();
  const { loggedInUser } = useContext(SecurityContext);

  const {
    mutate: purchaseCosmetic,
    isError: isErrorPurchase,
    isPending: isLoadingPurchase,
  } = usePurchaseCosmetic(loggedInUser?.id);

  const {
    mutate: activateCosmetic,
    isError: isErrorActivate,
    isPending: isLoadingActivate,
  } = useActivateCosmetic(loggedInUser?.id);

  if (isError) {
    toast.error('Failed to load cosmetics, please try again later.');
  }

  if (isErrorPurchase) {
    toast.error('Failed to purchase cosmetic, please try again later.');
  }

  if (isErrorActivate) {
    toast.error('Failed to activate cosmetic, please try again later.');
  }

  // Group cosmetics by type
  const cosmeticsByType = cosmetics?.reduce(
    (acc, cosmetic) => {
      if (!acc[cosmetic.cosmeticType]) {
        acc[cosmetic.cosmeticType] = [];
      }
      acc[cosmetic.cosmeticType].push(cosmetic);
      return acc;
    },
    {} as Record<string, Cosmetic[]>
  );

  // Common handlers
  const handleActivate = (cosmetic: Cosmetic) => {
    console.log('activating cosmetic', cosmetic.id);
    activateCosmetic({
      cosmeticId: cosmetic.id,
      active: !cosmetic.active,
    });
  };

  const handleBuy = (cosmeticId: string) => {
    purchaseCosmetic(cosmeticId);
  };

  // Render a single card with common props
  const renderCard = (
    CardComponent: ComponentType<CosmeticCardProps>,
    cosmetic?: Cosmetic,
    shouldShowSkeleton = false
  ) => (
    <CardComponent
      cosmetic={cosmetic}
      isLoadingPurchase={isLoadingPurchase}
      isLoadingActivate={isLoadingActivate}
      loggedInUser={loggedInUser}
      shouldShowSkeleton={shouldShowSkeleton}
      onActivate={cosmetic ? () => handleActivate(cosmetic) : undefined}
      onBuy={cosmetic ? () => handleBuy(cosmetic.id) : undefined}
    />
  );

  // Render skeleton state
  if (isLoading || isError) {
    return (
      <div className="space-y-8">
        {Object.entries(COSMETIC_TYPE_CONFIG).map(([type, config]) => (
          <div key={type}>
            <h2 className="text-lg font-medium mb-3">{config.title}</h2>
            {config.useCarousel ? (
              <Carousel
                className="w-full"
                opts={{
                  align: 'start',
                  slidesToScroll: 'auto',
                }}
              >
                <CarouselContent>
                  {Array.from({ length: 8 }).map((_, i) => (
                    <CarouselItem
                      key={i}
                      className="basis-1/2 md:basis-1/3 lg:basis-1/5"
                    >
                      {renderCard(config.component, undefined, true)}
                    </CarouselItem>
                  ))}
                </CarouselContent>
                <CarouselPrevious />
                <CarouselNext />
              </Carousel>
            ) : (
              <div className={config.gridClassName}>
                {Array.from({ length: 8 }).map((_, i) => (
                  <div key={i}>
                    {renderCard(config.component, undefined, true)}
                  </div>
                ))}
              </div>
            )}
          </div>
        ))}
      </div>
    );
  }

  if (!cosmetics || cosmetics.length === 0) {
    return (
      <p className="text-center text-muted-foreground py-32">
        No cosmetics available.
      </p>
    );
  }

  return (
    <div className="space-y-8">
      {Object.entries(COSMETIC_TYPE_CONFIG).map(([type, config]) => {
        const cosmeticsForType = cosmeticsByType?.[type] || [];
        if (cosmeticsForType.length === 0) {
          return null;
        }

        return (
          <div key={type}>
            <h2 className="text-lg font-medium mb-3">{config.title}</h2>
            {config.useCarousel ? (
              <Carousel
                className="w-full"
                opts={{
                  align: 'start',
                  slidesToScroll: 'auto',
                }}
              >
                <CarouselContent>
                  {cosmeticsForType.map(cosmetic => (
                    <CarouselItem
                      key={cosmetic.id}
                      className="basis-1/2 md:basis-1/3 lg:basis-1/5"
                    >
                      {renderCard(config.component, cosmetic)}
                    </CarouselItem>
                  ))}
                </CarouselContent>
                <CarouselPrevious />
                <CarouselNext />
              </Carousel>
            ) : (
              <div className={config.gridClassName}>
                {cosmeticsForType.map(cosmetic => (
                  <div key={cosmetic.id}>
                    {renderCard(config.component, cosmetic)}
                  </div>
                ))}
              </div>
            )}
          </div>
        );
      })}
    </div>
  );
}
