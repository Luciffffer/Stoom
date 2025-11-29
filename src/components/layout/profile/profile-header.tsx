import type { User } from '@/model/user.ts';
import {
  Avatar,
  AvatarFallback,
  AvatarImage,
} from '@/components/ui/avatar.tsx';
import { Button } from '@/components/ui/button.tsx';
import FriendButton from '@/components/layout/profile/friend-button.tsx';

interface ProfileHeaderProps {
  user?: User;
}

export function ProfileHeader({ user }: ProfileHeaderProps) {
  return (
    <div className="w-full mt-[125px]">
      <div className="flex justify-between items-center mb-10">
        <div className="flex items-center gap-6">
          <Avatar className="w-30 h-30">
            <AvatarImage
              src={user?.profile?.avatarUrl}
              alt={`${user?.username} avatar`}
            />
            <AvatarFallback>{user?.username?.[0]}</AvatarFallback>
          </Avatar>
          <div>
            <h2 className="text-3xl font-medium mb-1">
              {' '}
              {user?.firstName} {user?.lastName}
            </h2>
            <h5 className="text-sm text-muted-foreground">@{user?.username}</h5>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <Button>Message</Button>

          <FriendButton />
        </div>
      </div>
      <div className="max-w-[800px]">
        <p className="text-muted-foreground">{user?.profile?.bio}</p>
      </div>
    </div>
  );
}
