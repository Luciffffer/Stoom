interface ProfileBannerProps {
  bannerUrl?: string;
  shouldShowSkeleton: boolean;
}

export function ProfileBanner({
  bannerUrl,
  shouldShowSkeleton,
}: ProfileBannerProps) {
  return (
    <div className="mx-auto h-[500px] -mb-3 overflow-hidden absolute top-0 left-0 w-full z-[-1]">
      {!shouldShowSkeleton && bannerUrl && (
        <img
          className="
            w-full h-full object-cover
            [mask-image:linear-gradient(to_bottom,black_0%,black_70%,transparent)]
            [-webkit-mask-image:linear-gradient(to_bottom,black_0%,black_70%,transparent)]
          "
          src={bannerUrl}
          alt="Profile banner"
        />
      )}

      {shouldShowSkeleton && (
        <div
          className="w-full h-full  [mask-image:linear-gradient(to_bottom,transparent,black_0%,black_70%,transparent)]
            [-webkit-mask-image:linear-gradient(to_bottom,transparent,black_0%,black_70%,transparent)] bg-neutral-800 animate-pulse"
        />
      )}

      {/* Blur layer */}
      <div className="absolute inset-0 backdrop-blur-sm"></div>

      {/* Gradient fade-out */}
      {/*<div className="absolute inset-0 bg-gradient-to-b from-transparent to-[var(--background)]"></div>*/}
    </div>
  );
}
