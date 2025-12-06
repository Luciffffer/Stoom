import { ChatCard } from '@/components/layout/social/messages/overview/chat-card.tsx';
import type { ChatUser } from '@/model/chat/ChatUser.ts';
import type { Friend } from '@/model/friend.ts';
import { useSendMessage } from '@/hooks/chat/use-send-message.ts';

interface ChatNewListProps {
  friends?: Friend[];
}

export function ChatNewList({ friends }: ChatNewListProps) {
  const { handleSendMessage, isPending } = useSendMessage();
  return (
    <div className="flex flex-col gap-1">
      {friends && friends.length > 0 ? (
        friends.map(friend => {
          const chatUser: ChatUser = {
            id: friend.userId,
            username: friend.username,
            avatarUrl: friend.avatarUrl,
          };

          return (
            <ChatCard
              key={chatUser.id}
              user={[chatUser]}
              onClick={() => handleSendMessage(chatUser.id)}
            />
          );
        })
      ) : (
        <p>No conversations yet.</p>
      )}
    </div>
  );
}
