import { ArrowLeftIcon, ChevronRightIcon } from 'lucide-react';
import { Avatar, AvatarFallback } from '@/components/ui/avatar.tsx';
import { AvatarImage } from '@radix-ui/react-avatar';
import { Button } from '@/components/ui/button.tsx';
import { getOtherParticipant } from '@/lib/chat-helpers.ts';
import type { Conversation } from '@/model/chat/conversation.ts';
import { Link } from 'react-router';

interface ChatHeaderProps {
  conversation: Conversation;
  loggedInUserId: string;
  onNavigateBack?: () => void;
}

export function ChatHeader({
  conversation,
  loggedInUserId,
  onNavigateBack,
}: ChatHeaderProps) {
  const otherParticipants = getOtherParticipant(
    conversation.participants,
    loggedInUserId
  );
  if (otherParticipants.length === 0) {
    return null;
  }

  const firstParticipant = otherParticipants[0];

  return (
    <div className="flex gap-2 items-center pb-3 ">
      <Button variant="ghost" size="icon" onClick={onNavigateBack}>
        <ArrowLeftIcon />
      </Button>

      <Link
        to={`/profile/${firstParticipant.id}`}
        className="flex gap-3 items-center group/header hover:cursor-pointer p-2 rounded-lg -m-2"
      >
        <Avatar className="w-8 h-8">
          <AvatarImage
            src={firstParticipant.avatarUrl}
            alt={`${firstParticipant.avatarUrl} avatar`}
          />
          <AvatarFallback>{firstParticipant.username?.[0]}</AvatarFallback>
        </Avatar>
        <div className="flex items-center gap-1">
          <h5 className="text-muted-foreground font-medium text-md group-hover/header:text-foreground  transition-all duration-300 ease-in-out">
            {firstParticipant.username}
          </h5>
          <ChevronRightIcon className="!w-4 !h-4 text-muted-foreground group-hover/header:text-foreground group-hover/header:translate-x-[2px] group-hover/header:transform transition-all duration-300 ease-in-out" />{' '}
        </div>
      </Link>
    </div>
  );
}
