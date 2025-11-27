import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import { CheckIcon, XIcon } from 'lucide-react';
import { Button } from '@/components/ui/button.tsx';
import { Skeleton } from '@/components/ui/skeleton.tsx';

interface FriendCardProps {
  username?: string;
  avatarUrl?: string;
  variant?: 'default' | 'incoming-request' | 'outgoing-request';

  shouldShowSkeleton: boolean;

  onAccept?: () => void;
  onDecline?: () => void;
  onCancel?: () => void;
}

export function FriendCard({
  username,
  avatarUrl,
  variant = 'default',
  shouldShowSkeleton,
  onAccept,
  onDecline,
  onCancel,
}: FriendCardProps) {
  if (shouldShowSkeleton) {
    return (
      <div className="flex justify-between items-center w-full">
        <div className="flex items-center gap-4">
          <Skeleton className="w-10 h-10 rounded-full bg-muted" />
          <Skeleton className="h-4 w-40 bg-muted rounded" />
        </div>

        <div className="flex items-center gap-1.5">
          {variant === 'incoming-request' && (
            <>
              <Skeleton className="w-7 h-7 rounded bg-muted" />
              <Skeleton className="w-7 h-7 rounded bg-muted" />
            </>
          )}

          {variant === 'outgoing-request' && (
            <Skeleton className="w-7 h-7 rounded bg-muted" />
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="flex justify-between items-center w-full">
      <div className="flex items-center gap-4">
        <Avatar className="w-10 h-10">
          <AvatarImage src={avatarUrl} alt={`${username} avatar`} />
          <AvatarFallback>{username[0]}</AvatarFallback>
        </Avatar>

        <h5 className="text-foreground font-medium text-sm">{username}</h5>
      </div>

      {/* Action buttons */}
      <div className="flex items-center gap-1.5">
        {variant === 'incoming-request' && (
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

        {variant === 'outgoing-request' && (
          <Button
            variant="outline"
            size="icon"
            className="w-7 h-7 hover:!border-destructive hover:!text-destructive"
            onClick={onCancel}
          >
            <XIcon className="h-3 w-3" />
          </Button>
        )}
      </div>
    </div>
  );
}
