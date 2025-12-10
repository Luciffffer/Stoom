import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import { CheckIcon, XIcon, EllipsisVerticalIcon } from 'lucide-react';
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

interface FriendCardProps {
  userId?: string;
  username?: string;
  avatarUrl?: string;
  variant?: 'default' | 'received-request' | 'sent-request';

  shouldShowSkeleton: boolean;

  onAccept?: () => void;
  onDecline?: () => void;
  onCancel?: () => void;
  onRemoveFriend?: () => void;
  onSendMessage?: () => void;
}

export function FriendCard({
  userId,
  username,
  avatarUrl,
  variant = 'default',
  shouldShowSkeleton,
  onAccept,
  onDecline,
  onCancel,
  onRemoveFriend,
  onSendMessage,
}: FriendCardProps) {
  if (shouldShowSkeleton) {
    return (
      <div className="flex justify-between items-center w-full p-2">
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
        </div>
      </div>
    );
  }

  return (
    <div className="flex justify-between items-center w-full p-2">
      <Link to={`/profile/${userId}`} className="flex items-center gap-4 group">
        <Avatar className="w-10 h-10">
          <AvatarImage src={avatarUrl} alt={`${username} avatar`} />
          <AvatarFallback>{username?.[0]}</AvatarFallback>
        </Avatar>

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

        {variant === 'default' && (
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button
                variant="ghost"
                size="icon"
                className="w-7 h-7"
                onClick={onCancel}
              >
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
