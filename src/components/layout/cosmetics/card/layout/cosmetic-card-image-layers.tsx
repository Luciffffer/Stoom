import type { ReactNode } from 'react';

interface CosmeticImageLayersProps {
  previewImageUrl?: string;
  imageUrl?: string;
  backgroundElement?: ReactNode;
  containerClassName?: string;
  imageClassName?: string;
}

export function CosmeticCardImageLayers({
  previewImageUrl,
  imageUrl,
  backgroundElement,
  containerClassName = '',
  imageClassName = '',
}: CosmeticImageLayersProps) {
  return (
    <div
      className={`relative transition-transform duration-400 ease-in-out group-hover:translate-y-[-8px] ${containerClassName}`}
    >
      {/* Background layer (optional) */}
      {backgroundElement}

      {/* Preview image (visible by default, hidden on hover) */}
      <img
        loading="lazy"
        src={previewImageUrl}
        alt="Cosmetic preview"
        className={`object-contain transition-opacity duration-400 absolute group-hover:opacity-0 z-10 pointer-events-none ${imageClassName}`}
      />

      {/* Full image (hidden by default, visible on hover) */}
      <img
        loading="lazy"
        src={imageUrl}
        alt="Cosmetic"
        className={`object-contain transition-opacity duration-400 opacity-0 group-hover:opacity-100 absolute z-20 pointer-events-none ${imageClassName}`}
      />
    </div>
  );
}
