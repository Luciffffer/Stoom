import { ChevronRightIcon } from 'lucide-react';
import type {
  Conversation,
  ConversationType,
} from '@/model/chat/conversation.ts';
import { getOtherParticipant } from '@/lib/chat-helpers.ts';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import { ChatAvatar } from '@/components/layout/social/messages/chat-avatar.tsx';

interface ChatHeaderUsersProps {
  conversation: Conversation;
  loggedInUserId: string;
}
export function ChatHeaderUsers({
  conversation,
  loggedInUserId,
}: ChatHeaderUsersProps) {
  const otherParticipants = getOtherParticipant(
    conversation.participants,
    loggedInUserId
  );

  if (otherParticipants.length === 0 && conversation.type != 'AIBOT')
    return null;

  const firstParticipant = otherParticipants[0];

  const loggedInUser =
    conversation.participants.find(p => p.id === loggedInUserId) || null;

  const isDirect = conversation.type === 'DIRECT';
  const isAiBot = conversation.type === 'AIBOT';
  const isGroup = conversation.type === 'GROUP';

  return (
    <>
      <ChatAvatar
        otherParticipants={otherParticipants}
        loggedInUser={loggedInUser || undefined}
        conversationType={conversation.type as ConversationType}
      />

      <div className="flex items-center gap-1">
        <h5 className="text-muted-foreground font-medium text-md group-hover/header:text-foreground transition-all duration-300 ease-in-out mb-0!">
          {isDirect && (firstParticipant?.username ?? 'Unknown user')}
          {isAiBot && 'Chatbot'}
          {isGroup &&
            otherParticipants.map((p: ChatUser) => p.username).join(', ')}
        </h5>
        {isDirect && (
          <ChevronRightIcon className="!w-4 !h-4 text-muted-foreground group-hover/header:text-foreground group-hover/header:translate-x-[2px] transition-all duration-300 ease-in-out" />
        )}
      </div>
    </>
  );
}
