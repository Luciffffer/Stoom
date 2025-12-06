import type { Conversation } from '@/model/chat/conversation.ts';
import { ChatCard } from '@/components/layout/social/messages/overview/chat-card.tsx';
import { getOtherParticipant } from '@/lib/chat-helpers.ts';

interface ChatListProps {
  conversations?: Conversation[];
  loggedInUserId?: string;
  onChatClick?: (conversationId: string) => void;
}

export function ChatList({
  conversations,
  loggedInUserId,
  onChatClick,
}: ChatListProps) {
  return (
    <div className="flex flex-col gap-1">
      {conversations && conversations.length > 0 ? (
        conversations.map(conversation => {
          const otherParticipant = getOtherParticipant(
            conversation.participants,
            loggedInUserId
          );

          // Skip if no valid participant found
          if (!otherParticipant) return null;

          return (
            <ChatCard
              key={conversation.id}
              user={otherParticipant}
              onClick={() => onChatClick?.(conversation.id)}
            />
          );
        })
      ) : (
        <p>No conversations yet.</p>
      )}
    </div>
  );
}
