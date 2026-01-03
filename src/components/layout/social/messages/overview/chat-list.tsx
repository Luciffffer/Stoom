import type { Conversation } from '@/model/chat/conversation.ts';
import { ChatCard } from '@/components/layout/social/messages/overview/chat-card.tsx';
import { getOtherParticipant } from '@/lib/chat-helpers.ts';
import EmptyStateMessage from '@/components/layout/empty-state-message.tsx';
import { MessageCircleMore } from 'lucide-react';

interface ChatListProps {
  conversations?: Conversation[];
  loggedInUserId?: string;
  onChatClick?: (conversationId: string) => void;
  shouldShowSkeleton?: boolean;
}

export function ChatList({
  conversations,
  loggedInUserId,
  onChatClick,
  shouldShowSkeleton,
}: ChatListProps) {
  const skeletons = Array.from({ length: 8 }).map((_, index) => (
    <ChatCard
      key={index}
      shouldShowSkeleton={true}
      user={[]}
      onClick={() => {}}
    />
  ));
  if (shouldShowSkeleton) {
    return <div className="flex flex-col gap-1">{skeletons}</div>;
  }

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
              conversation={conversation}
              loggedInUserId={loggedInUserId}
              onClick={() => onChatClick?.(conversation.id)}
            />
          );
        })
      ) : (
        <EmptyStateMessage
          icon={MessageCircleMore}
          title="No Conversations Yet"
          description="Start messaging your friends!"
          size="sm"
        />
      )}
    </div>
  );
}
