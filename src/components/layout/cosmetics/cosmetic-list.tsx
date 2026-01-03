import { useCosmetics } from '@/hooks/cosmetic/use-cosmetic.ts';
import { toast } from 'sonner';
import CosmeticAvatarFrameCard from '@/components/layout/cosmetics/card/cosmetic-avatar-frame-card.tsx';
import type { Cosmetic } from '@/model/cosmetic.ts';
import { type ComponentType, useContext, useState } from 'react';
import CosmeticGameFrameCard from '@/components/layout/cosmetics/card/cosmetic-game-frame-card.tsx';
import {
  Pagination,
  PaginationContent,
  PaginationEllipsis,
  PaginationItem,
  PaginationLink,
  PaginationNext,
  PaginationPrevious,
} from '@/components/ui/pagination';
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
    itemsPerPage: number;
  }
> = {
  AVATAR_FRAME: {
    component: CosmeticAvatarFrameCard,
    title: 'Avatar Frames',
    gridClassName:
      'grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-4 w-full',
    itemsPerPage: 10,
  },
  GAME_FRAME: {
    component: CosmeticGameFrameCard,
    title: 'Game Frames',
    gridClassName:
      'grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 w-full',
    itemsPerPage: 6,
  },
};

export default function CosmeticList() {
  const { cosmetics, isLoading, isError } = useCosmetics();
  const { loggedInUser } = useContext(SecurityContext);
  const [currentPages, setCurrentPages] = useState<Record<string, number>>({});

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

  // Group cosmetics by type and sort by active status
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

  // Sort each type to show active cosmetics first
  if (cosmeticsByType) {
    Object.keys(cosmeticsByType).forEach(type => {
      cosmeticsByType[type].sort((a, b) => {
        if (a.active && !b.active) return -1;
        if (!a.active && b.active) return 1;
        return 0;
      });
    });
  }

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

  const handlePageChange = (type: string, page: number) => {
    setCurrentPages(prev => ({ ...prev, [type]: page }));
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

  // Render pagination
  const renderPagination = (type: string, totalPages: number) => {
    const currentPage = currentPages[type] || 1;

    if (totalPages <= 1) return null;

    const getPageNumbers = () => {
      const pages = [];
      const showEllipsis = totalPages > 7;

      if (!showEllipsis) {
        for (let i = 1; i <= totalPages; i++) {
          pages.push(i);
        }
        return pages;
      }

      // Always show first page
      pages.push(1);

      if (currentPage > 3) {
        pages.push('ellipsis-start');
      }

      // Show pages around current page
      for (
        let i = Math.max(2, currentPage - 1);
        i <= Math.min(totalPages - 1, currentPage + 1);
        i++
      ) {
        pages.push(i);
      }

      if (currentPage < totalPages - 2) {
        pages.push('ellipsis-end');
      }

      // Always show last page
      if (totalPages > 1) {
        pages.push(totalPages);
      }

      return pages;
    };

    return (
      <Pagination className="mt-6">
        <PaginationContent>
          <PaginationItem>
            <PaginationPrevious
              onClick={() =>
                currentPage > 1 && handlePageChange(type, currentPage - 1)
              }
              className={
                currentPage === 1
                  ? 'pointer-events-none opacity-50'
                  : 'cursor-pointer'
              }
            />
          </PaginationItem>

          {getPageNumbers().map((page, idx) => {
            if (typeof page === 'string') {
              return (
                <PaginationItem key={`${page}-${idx}`}>
                  <PaginationEllipsis />
                </PaginationItem>
              );
            }

            return (
              <PaginationItem key={page}>
                <PaginationLink
                  onClick={() => handlePageChange(type, page)}
                  isActive={currentPage === page}
                  className="cursor-pointer"
                >
                  {page}
                </PaginationLink>
              </PaginationItem>
            );
          })}

          <PaginationItem>
            <PaginationNext
              onClick={() =>
                currentPage < totalPages &&
                handlePageChange(type, currentPage + 1)
              }
              className={
                currentPage === totalPages
                  ? 'pointer-events-none opacity-50'
                  : 'cursor-pointer'
              }
            />
          </PaginationItem>
        </PaginationContent>
      </Pagination>
    );
  };

  // Render skeleton state
  if (isLoading || isError) {
    return (
      <div className="space-y-8">
        {Object.entries(COSMETIC_TYPE_CONFIG).map(([type, config]) => (
          <div key={type}>
            <h2 className="text-lg font-medium mb-3">{config.title}</h2>
            <div className={config.gridClassName}>
              {Array.from({ length: config.itemsPerPage }).map((_, i) => (
                <div key={i}>
                  {renderCard(config.component, undefined, true)}
                </div>
              ))}
            </div>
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

        const currentPage = currentPages[type] || 1;
        const totalPages = Math.ceil(
          cosmeticsForType.length / config.itemsPerPage
        );
        const startIndex = (currentPage - 1) * config.itemsPerPage;
        const paginatedCosmetics = cosmeticsForType.slice(
          startIndex,
          startIndex + config.itemsPerPage
        );

        return (
          <div key={type}>
            <h2 className="text-lg font-medium mb-3">{config.title}</h2>
            <div className={config.gridClassName}>
              {paginatedCosmetics.map(cosmetic => (
                <div key={cosmetic.id}>
                  {renderCard(config.component, cosmetic)}
                </div>
              ))}
            </div>
            {renderPagination(type, totalPages)}
          </div>
        );
      })}
    </div>
  );
}
