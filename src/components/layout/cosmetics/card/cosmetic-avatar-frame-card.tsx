import { Skeleton } from '@/components/ui/skeleton.tsx';
import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import type { CosmeticCardProps } from '@/components/layout/cosmetics/cosmetic-list.tsx';
import { CosmeticBuyDialog } from '@/components/layout/cosmetics/cosmetic-buy-dialog.tsx';
import { useState } from 'react';
import { CosmeticCardInfo } from '@/components/layout/cosmetics/card/layout/cosmetic-card-info.tsx';
import { CosmeticCardButton } from '@/components/layout/cosmetics/card/layout/cosmetic-card-button.tsx';
import { CosmeticCardImageLayers } from '@/components/layout/cosmetics/card/layout/cosmetic-card-image-layers.tsx';
import { CosmeticCardWrapper } from '@/components/layout/cosmetics/card/layout/cosmetic-card-wrapper.tsx';
import { CosmeticCardBadge } from '@/components/layout/cosmetics/card/layout/cosmetic-card-badge.tsx';

export default function CosmeticAvatarFrameCard({
  cosmetic,
  onBuy,
  isLoadingPurchase,
  isLoadingActivate,
  shouldShowSkeleton,
  onActivate,
  loggedInUser,
}: CosmeticCardProps) {
  const [showBuyDialog, setShowBuyDialog] = useState(false);

  if (shouldShowSkeleton) {
    return (
      <div className="aspect-square rounded-lg border-2 border-cosmetic-card-border">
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

  const avatarBackground = (
    <div className="w-[130px] h-[130px] relative z-0">
      <Avatar className="w-full h-full rounded-full bg-muted group-hover:opacity-0 transition-opacity duration-400">
        <AvatarImage />
        <AvatarFallback></AvatarFallback>
      </Avatar>
      <Avatar className="w-full h-full opacity-0 group-hover:opacity-100 transition-opacity duration-400 absolute inset-0">
        <AvatarImage
          src={loggedInUser?.profile?.avatarUrl}
          alt={`${loggedInUser?.username} avatar`}
        />
        <AvatarFallback></AvatarFallback>
      </Avatar>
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
          backgroundElement={avatarBackground}
          containerClassName="flex items-center justify-center w-[156px] h-[156px]"
          imageClassName="w-[156px] h-[156px]"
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
