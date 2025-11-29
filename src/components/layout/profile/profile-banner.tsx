interface ProfileBannerProps {
  bannerUrl?: string;
}

export function ProfileBanner({ bannerUrl }: ProfileBannerProps) {
  return (
    <div className="mx-auto h-[500px] -mb-3 overflow-hidden absolute top-0 left-0 w-full z-[-1]">
      <img
        className="w-full h-full object-cover"
        src={
          bannerUrl && bannerUrl.trim() !== ''
            ? bannerUrl
            : 'https://i.redd.it/ey228g4k21t51.png'
        }
        alt="Profile banner"
      />

      {/* Blur layer */}
      <div className="absolute inset-0 backdrop-blur-sm"></div>

      {/* Gradient fade-out */}
      <div className="absolute inset-0 bg-gradient-to-b from-transparent to-[var(--background)]"></div>
    </div>
  );
}
