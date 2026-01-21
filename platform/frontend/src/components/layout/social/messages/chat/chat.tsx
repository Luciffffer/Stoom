import { ChatHeader } from '@/components/layout/social/messages/chat/chat-header.tsx';
import { ChatFooter } from '@/components/layout/social/messages/chat/chat-footer.tsx';
import { ChatBody } from '@/components/layout/social/messages/chat/chat-body.tsx';
import {
  useConversation,
  useConversationMessages,
} from '@/hooks/chat/use-conversations.ts';
import { useContext, useMemo } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useConversationSocket } from '@/hooks/chat/use-conversation-socket.ts';
import { toast } from 'sonner';

export interface ChatProps {
  conversationId: string;
  onNavigateBack?: () => void;
}
export function Chat({ conversationId, onNavigateBack }: ChatProps) {
  const { loggedInUser } = useContext(SecurityContext);

  const { conversation, isLoading: isLoadingConversation } =
    useConversation(conversationId);

  // REST messages (initial)
  // Oldest at the top
  // Newest at the bottom
  const {
    messages: restMessages,
    hasMore,
    nextCursor,
    fetchOlderMessages,
    isLoading: isLoadingMessages,
    isError,
    isFetchingMore,
  } = useConversationMessages(conversationId);

  if (isError) {
    toast.error('Failed to load messages. Please try again later.');
  }

  // Connect to websocket for real-time messages
  const { wsMessages, sendMessage, isConnected } = useConversationSocket(
    conversationId,
    loggedInUser?.id || ''
  );

  // MERGED MESSAGES
  const allMessages = useMemo(() => {
    if (!restMessages) return wsMessages;

    const ids = new Set(restMessages.map(m => m.id));
    const newOnes = wsMessages.filter(m => !ids.has(m.id));

    return [...restMessages, ...newOnes];
  }, [restMessages, wsMessages]);

  if (!conversation || !loggedInUser) return null;

  // Load older messages when user scrolls near top
  const loadMoreMessages = () => {
    if (hasMore) fetchOlderMessages();
  };

  return (
    <div className="flex flex-col h-full">
      <ChatHeader
        conversation={conversation}
        loggedInUserId={loggedInUser.id}
        onNavigateBack={onNavigateBack ? onNavigateBack : undefined}
        shouldShowSkeleton={isLoadingConversation}
      />

      <ChatBody
        messages={allMessages}
        conversation={conversation}
        loggedInUser={loggedInUser}
        shouldShowSpinner={!isConnected}
        shouldShowSkeleton={isLoadingMessages || isError}
        hasMore={hasMore}
        nextCursor={nextCursor}
        loadMoreMessages={loadMoreMessages}
        isFetchingMore={isFetchingMore}
      />

      <ChatFooter isLoading={!isConnected} onSendMessage={sendMessage} />
    </div>
  );
}
