import { Skeleton } from '@/components/ui/skeleton.tsx';
import type { CosmeticCardProps } from '@/components/layout/cosmetics/cosmetic-list.tsx';
import { useState } from 'react';
import { CosmeticBuyDialog } from '@/components/layout/cosmetics/cosmetic-buy-dialog.tsx';
import { CosmeticCardInfo } from '@/components/layout/cosmetics/card/layout/cosmetic-card-info.tsx';
import { CosmeticCardButton } from '@/components/layout/cosmetics/card/layout/cosmetic-card-button.tsx';
import { CosmeticCardImageLayers } from '@/components/layout/cosmetics/card/layout/cosmetic-card-image-layers.tsx';
import { CosmeticCardWrapper } from '@/components/layout/cosmetics/card/layout/cosmetic-card-wrapper.tsx';
import { CosmeticCardBadge } from '@/components/layout/cosmetics/card/layout/cosmetic-card-badge.tsx';

export default function CosmeticGameFrameCard({
  cosmetic,
  onBuy,
  onActivate,
  isLoadingActivate,
  isLoadingPurchase,
  shouldShowSkeleton,
  loggedInUser,
}: CosmeticCardProps) {
  const [showBuyDialog, setShowBuyDialog] = useState(false);

  if (shouldShowSkeleton) {
    return (
      <div className="aspect-[6/5] rounded-lg border-2 border-cosmetic-card-border">
        <Skeleton className="w-full h-full rounded-lg" />
      </div>
    );
  }

  const handleButtonClick = () => {
    if (cosmetic?.owned) {
      onActivate?.();
    } else {
      setShowBuyDialog(true);
    }
  };

  const gamePreviewBackground = (
    <div className="w-full h-full relative z-0">
      <div className="bg-accent w-full h-full rounded-lg overflow-hidden opacity-0 group-hover:opacity-50 transition-opacity duration-400">
        <img
          src="/img/game-preview.png"
          className="object-cover w-full h-full"
        />
      </div>
      <div className="bg-accent w-full h-full rounded-lg group-hover:opacity-0 transition-opacity duration-400 absolute inset-0"></div>
    </div>
  );

  return (
    <>
      <CosmeticCardWrapper
        isActive={cosmetic?.active}
        isOwned={cosmetic?.owned}
        className="aspect-square"
      >
        <CosmeticCardBadge isActive={cosmetic?.active} />

        <CosmeticCardImageLayers
          previewImageUrl={`/img/${cosmetic?.previewImageUrl}`}
          imageUrl={`/img/${cosmetic?.imageUrl}`}
          backgroundElement={gamePreviewBackground}
          containerClassName="w-[70%] aspect-[6/5]"
          imageClassName="w-[100%] aspect-[6/5] object-cover rounded-full top-0 left-0"
        />

        <CosmeticCardInfo
          name={cosmetic?.name}
          isActive={cosmetic?.active}
          isOwned={cosmetic?.owned}
          tokenPrice={cosmetic?.tokenPrice}
        />

        <CosmeticCardButton
          isActive={cosmetic?.active}
          isOwned={cosmetic?.owned}
          isLoading={isLoadingPurchase || isLoadingActivate}
          tokenPrice={cosmetic?.tokenPrice}
          onClick={handleButtonClick}
        />
      </CosmeticCardWrapper>

      {cosmetic && (
        <CosmeticBuyDialog
          cosmetic={cosmetic}
          open={showBuyDialog}
          onOpenChange={setShowBuyDialog}
          onConfirm={() => onBuy?.()}
          userTokenBalance={loggedInUser?.tokenBalance}
        />
      )}
    </>
  );
}
