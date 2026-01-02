import {
  Avatar,
  AvatarFallback,
  AvatarImage,
} from '@/components/ui/avatar.tsx';

interface UserAvatarProps {
  username?: string;
  avatarUrl?: string;
  avatarFrameUrl?: string;
  size?: 'xs' | 'sm' | 'md' | 'lg' | 'custom';
  customSize?: number; // width in pixels for custom size
}

const presetSizes = {
  xs: 38,
  sm: 48,
  md: 104,
  lg: 156,
};

export default function UserAvatar({
  username,
  avatarUrl,
  avatarFrameUrl,
  size = 'lg',
  customSize,
}: UserAvatarProps) {
  // Get the container width
  const containerWidth =
    size === 'custom' && customSize
      ? customSize
      : presetSizes[size as keyof typeof presetSizes] || presetSizes.lg;

  // Calculate avatar size (83.33% of container)
  const avatarSize = Math.round(containerWidth * 0.833);

  const fontSize = Math.round(avatarSize * 0.4);

  return (
    <div
      className="relative ease-in-out flex items-center justify-center user-select-none"
      style={{
        width: `${containerWidth}px`,
        height: `${containerWidth}px`,
      }}
    >
      {/* Background layer (optional) */}
      <div
        className="relative z-0"
        style={{
          width: `${avatarSize}px`,
          height: `${avatarSize}px`,
        }}
      >
        <Avatar className="w-full h-full">
          <AvatarImage
            className="h-full w-full pointer-events-none"
            src={avatarUrl}
            alt={`${username} avatar`}
          />
          <AvatarFallback style={{ fontSize: `${fontSize}px` }}>
            {username?.charAt(0).toUpperCase() || 'U'}
          </AvatarFallback>
        </Avatar>
      </div>

      {/* Preview image (visible by default, hidden on hover) */}
      {avatarFrameUrl && (
        <img
          src={`/img/${avatarFrameUrl}`}
          alt="Cosmetic"
          className="object-contain absolute z-5 pointer-events-none user-select-none"
          style={{
            width: `${containerWidth}px`,
            height: `${containerWidth}px`,
          }}
        />
      )}
    </div>
  );
}
