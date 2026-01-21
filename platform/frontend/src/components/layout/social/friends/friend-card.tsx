import { CheckIcon, XIcon, EllipsisVerticalIcon, UserPlusIcon } from 'lucide-react';
import { Button } from '@/components/ui/button.tsx';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import { Link } from 'react-router';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu.tsx';
import UserAvatar from '@/components/layout/user-avatar.tsx';

interface FriendCardProps {
  userId?: string;
  username?: string;
  avatarUrl?: string;
  avatarFrameUrl?: string;
  variant?: 'default' | 'received-request' | 'sent-request' | 'invite';

  shouldShowSkeleton: boolean;

  onAccept?: () => void;
  onDecline?: () => void;
  onCancel?: () => void;
  onRemoveFriend?: () => void;
  onSendMessage?: () => void;
  onInvite?: () => void;
}

export function FriendCard({
  userId,
  username,
  avatarUrl,
  avatarFrameUrl,
  variant = 'default',
  shouldShowSkeleton,
  onAccept,
  onDecline,
  onCancel,
  onRemoveFriend,
  onSendMessage,
  onInvite,
}: FriendCardProps) {
  if (shouldShowSkeleton) {
    return (
      <div className="flex justify-between items-center w-full p-1">
        <div className="flex items-center gap-4">
          <Skeleton className="w-10 h-10 rounded-full bg-muted" />
          <Skeleton className="h-4 w-40 bg-muted rounded" />
        </div>

        <div className="flex items-center gap-1.5">
          {variant === 'received-request' && (
            <>
              <Skeleton className="w-7 h-7 rounded bg-muted" />
              <Skeleton className="w-7 h-7 rounded bg-muted" />
            </>
          )}

          {variant === 'sent-request' && (
            <Skeleton className="w-7 h-7 rounded bg-muted" />
          )}

          {variant === 'invite' && (
            <Skeleton className="w-7 h-7 rounded bg-muted" />
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="flex justify-between items-center w-full p-1">
      <Link to={`/profile/${userId}`} className="flex items-center gap-4 group">
        <UserAvatar
          username={username}
          avatarFrameUrl={avatarFrameUrl}
          avatarUrl={avatarUrl}
          size="sm"
        />

        <h5 className="text-foreground font-medium text-sm">{username}</h5>
      </Link>

      {/* Action buttons */}
      <div className="flex items-center gap-1.5">
        {variant === 'received-request' && (
          <>
            <Button
              variant="outline"
              size="icon"
              className="w-7 h-7 hover:!border-success hover:!text-success"
              onClick={onAccept}
            >
              <CheckIcon className="h-3 w-3" />
            </Button>

            <Button
              variant="outline"
              size="icon"
              className="w-7 h-7 hover:!border-destructive hover:!text-destructive"
              onClick={onDecline}
            >
              <XIcon className="h-3 w-3" />
            </Button>
          </>
        )}

        {variant === 'sent-request' && (
          <Button
            variant="outline"
            size="icon"
            className="w-7 h-7 hover:!border-destructive hover:!text-destructive"
            onClick={onCancel}
          >
            <XIcon className="h-3 w-3" />
          </Button>
        )}

        {variant === 'invite' && (
          <Button
            variant="outline"
            size="icon"
            className="w-7 h-7 hover:!border-primary hover:!text-primary"
            onClick={onInvite}
          >
            <UserPlusIcon className="h-3 w-3" />
          </Button>
        )}

        {variant === 'default' && (
          <DropdownMenu modal={false}>
            <DropdownMenuTrigger asChild>
              <Button
                variant="ghost"
                size="icon"
                className="w-7 h-7">
                <EllipsisVerticalIcon className="h-3 w-3" />
              </Button>
            </DropdownMenuTrigger>

            <DropdownMenuContent className="w-40" align="start">
              <DropdownMenuItem onClick={onSendMessage}>
                Send message
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem onClick={onRemoveFriend}>
                Remove friend
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        )}
      </div>
    </div>
  );
}
