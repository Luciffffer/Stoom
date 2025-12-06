import { ChatHeader } from '@/components/layout/social/messages/chat/chat-header.tsx';
import { ChatFooter } from '@/components/layout/social/messages/chat/chat-footer.tsx';
import { ChatBody } from '@/components/layout/social/messages/chat/chat-body.tsx';
import {
  useConversation,
  useConversationMessages,
} from '@/hooks/chat/use-conversations.ts';
import { useContext } from 'react';
import SecurityContext from '@/context/security/security-context.ts';
import { useIsTablet } from '@/hooks/use-tablet.ts';

export interface ChatProps {
  conversationId: string;
  onNavigateBack: () => void;
}
export function Chat({ conversationId, onNavigateBack }: ChatProps) {
  const { conversation, isLoading, isError } = useConversation(conversationId);
  const {
    messages,
    isLoading: isLoadingMessages,
    isError: isErrorMessages,
  } = useConversationMessages(conversationId);
  // Only make it max-height 88% on tablet to fit within the drawer
  const isTablet = useIsTablet();

  const { loggedInUser } = useContext(SecurityContext);

  if (conversation === undefined || loggedInUser === undefined) {
    return null;
  }

  return (
    <div className={`flex flex-col h-full ${isTablet ? 'max-h-[97%]' : ''}`}>
      <ChatHeader
        conversation={conversation}
        loggedInUserId={loggedInUser?.id}
        onNavigateBack={() => onNavigateBack()}
      />
      <ChatBody
        messages={messages}
        conversation={conversation}
        loggedInUser={loggedInUser}
      />
      <ChatFooter />
    </div>
  );
}
