import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import { Skeleton } from '@/components/ui/skeleton.tsx';
import type { Conversation } from '@/model/chat/conversation.ts';
import { getOtherParticipant } from '@/lib/chat-helpers.ts';
import { ChatAvatar } from '@/components/layout/social/messages/chat-avatar.tsx';

interface ChatCardProps {
  user?: ChatUser[];
  conversation?: Conversation;
  loggedInUserId?: string;
  onClick: () => void;
  shouldShowSkeleton?: boolean;
}

export function ChatCard({
  user,
  conversation,
  loggedInUserId,
  onClick,
  shouldShowSkeleton,
}: ChatCardProps) {
  const otherParticipants = getOtherParticipant(
    conversation?.participants,
    loggedInUserId
  );

  const firstParticipant = otherParticipants[0];
  const loggedInUser =
    conversation?.participants.find(p => p.id === loggedInUserId) || null;
  const isDirect = conversation?.type === 'DIRECT';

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

  if (conversation) {
    return (
      <div
        className="group/card flex justify-between items-center w-full p-1 rounded-md hover:cursor-pointer hover:bg-muted transition-all duration-300 ease-in-out"
        onClick={onClick}
      >
        <div className="flex gap-4 items-center">
          <ChatAvatar
            otherParticipants={otherParticipants}
            loggedInUser={loggedInUser || undefined}
            conversationType={conversation.type as 'DIRECT' | 'GROUP'}
            avatarSize="sm"
          />

          <h5 className="text-muted-foreground group-hover/card:text-foreground transition-all duration-300 ease-in-out font-medium text-sm mb-0!">
            {isDirect
              ? firstParticipant.username
              : otherParticipants.map((p: ChatUser) => p.username).join(', ')}
          </h5>
        </div>
        {conversation.gameId && conversation.gameCoverImageUrl && (
          <img
            src={conversation.gameCoverImageUrl}
            alt="Game cover"
            className="w-8 h-8 aspect-square object-cover rounded-md"
          />
        )}
      </div>
    );
  }
  // Fallback to single user display if no conversation is provided
  return (
    <div
      className="group/card flex justify-between items-center w-full p-2 rounded-md hover:cursor-pointer hover:bg-muted transition-all duration-300 ease-in-out"
      onClick={onClick}
    >
      {user && (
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
      )}
    </div>
  );
}
