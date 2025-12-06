import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';

interface ChatCardProps {
  user: ChatUser[];
  onClick: () => void;
  shouldShowSkeleton?: boolean;
}

export function ChatCard({ user, onClick, shouldShowSkeleton }: ChatCardProps) {
  if (shouldShowSkeleton) {
    return (
      <div className="flex justify-between items-center w-full p-2">
        <div className="flex items-center gap-4">
          <Skeleton className="w-10 h-10 rounded-full bg-muted" />
          <Skeleton className="h-4 w-40 bg-muted rounded" />
        </div>
      </div>
    );
  }
  return (
    <div
      className="group/card flex justify-between items-center w-full p-2 rounded-md hover:cursor-pointer hover:bg-muted transition-all duration-300 ease-in-out"
      onClick={onClick}
    >
      <div className="flex gap-4 items-center">
        <Avatar className="w-10 h-10">
          <AvatarImage
            src={user[0].avatarUrl}
            alt={`${user[0].username} avatar`}
          />
          <AvatarFallback>{user[0].username[0]}</AvatarFallback>
        </Avatar>

        <h5 className="text-muted-foreground group-hover/card:text-foreground transition-all duration-300 ease-in-out font-medium text-sm mb-1">
          {user[0].username}
        </h5>
      </div>
    </div>
  );
}
