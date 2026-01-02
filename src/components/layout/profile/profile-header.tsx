import type { User } from '@/model/user.ts';
import {
  Avatar,
  AvatarFallback,
  AvatarImage,
} from '@/components/ui/avatar.tsx';
import { Button } from '@/components/ui/button.tsx';
import FriendButton from '@/components/layout/profile/friend-button.tsx';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import { Edit2Icon } from 'lucide-react';
import { useSendMessage } from '@/hooks/chat/use-send-message.ts';
import { Link } from 'react-router';

interface ProfileHeaderProps {
  user?: User;
  loggedInUser?: User;
  shouldShowSkeleton: boolean;
}

export function ProfileHeader({
  user,
  loggedInUser,
  shouldShowSkeleton,
}: ProfileHeaderProps) {
  const ownProfile = user && loggedInUser ? user.id === loggedInUser.id : false;
  const { handleSendMessage } = useSendMessage();

  if (shouldShowSkeleton) {
    return (
      <div className="w-full mt-[125px]">
        <div className="flex justify-between items-center mb-10">
          <div className="flex items-center gap-6">
            <Skeleton className="w-30 h-30 rounded-full bg-muted" />
            <div className="space-y-2">
              <Skeleton className="h-6 w-40 bg-muted rounded" />
              <Skeleton className="h-4 w-28 bg-muted rounded" />
            </div>
          </div>
          <div className="flex items-center gap-3">
            <Skeleton className="h-10 w-24 rounded-md bg-muted" />
            <Skeleton className="h-10 w-24 rounded-md bg-muted" />
          </div>
        </div>
        <Skeleton className="max-w-[800px] h-4 mt-2 bg-muted rounded" />
        <Skeleton className="max-w-[625px] h-4 mt-2 bg-muted rounded" />
        <Skeleton className="max-w-[550px] h-4 mt-2 bg-muted rounded" />
      </div>
    );
  }

  return (
    <div className="w-full mt-[125px]">
      <div className="flex justify-between items-center mb-10">
        <div className="flex items-center gap-6">
          <Avatar className="w-30 h-30">
            <AvatarImage
              src={user?.profile?.avatarUrl}
              alt={`${user?.username} avatar`}
            />
            <AvatarFallback className="text-4xl">
              {user?.username?.[0].toUpperCase()}
            </AvatarFallback>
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
          {ownProfile ? (
            <>
              <Link to={`/profile/settings`}>
                <Button variant="outline" size="icon" aria-label="Submit">
                  <Edit2Icon />
                </Button>
              </Link>
            </>
          ) : (
            <>
              {user && (
                <>
                  <Button
                    onClick={() => {
                      handleSendMessage(user.id);
                    }}
                  >
                    Message
                  </Button>
                  <FriendButton targetUserId={user.id} />
                </>
              )}
            </>
          )}
        </div>
      </div>
      <div className="max-w-[800px]">
        <p className="text-muted-foreground">{user?.profile?.bio}</p>
      </div>
    </div>
  );
}
