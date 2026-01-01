import {
  Avatar,
  AvatarFallback,
  AvatarImage,
} from '@/components/ui/avatar.tsx';
import type { User } from '@/model/user.ts';

interface UserAvatarProps {
  user?: User;
  size?: 'sm' | 'md' | 'lg';
}

const sizeConfig = {
  sm: {
    container: 'w-[52px] h-[52px]',
    avatar: 'w-[43px] h-[43px]',
    frame: 'w-[52px] h-[52px]',
  },
  md: {
    container: 'w-[104px] h-[104px]',
    avatar: 'w-[87px] h-[87px]',
    frame: 'w-[104px] h-[104px]',
  },
  lg: {
    container: 'w-[156px] h-[156px]',
    avatar: 'w-[130px] h-[130px]',
    frame: 'w-[156px] h-[156px]',
  },
};

export default function UserAvatar({ user, size = 'md' }: UserAvatarProps) {
  const sizes = sizeConfig[size];

  return (
    <div
      className={`relative ease-in-out flex items-center justify-center user-select-none ${sizes.container}`}
    >
      {/* Background layer (optional) */}
      <div className={`${sizes.avatar} relative z-0`}>
        <Avatar className="w-full h-full">
          <AvatarImage
            className="h-full w-full pointer-events-none"
            src={user?.profile?.avatarUrl}
            alt={`${user?.username} avatar`}
          />
          <AvatarFallback></AvatarFallback>
        </Avatar>
      </div>

      {user?.avatarFrameUrl != null && (
        <img
          src={user.avatarFrameUrl}
          alt="Cosmetic"
          className={`object-contain absolute z-20 pointer-events-none user-select-none ${sizes.frame}`}
        />
      )}
    </div>
  );
}
