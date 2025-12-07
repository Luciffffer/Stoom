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
import { toast } from 'sonner';

export interface ChatProps {
  conversationId: string;
  onNavigateBack: () => void;
}
export function Chat({ conversationId, onNavigateBack }: ChatProps) {
  const { loggedInUser } = useContext(SecurityContext);
  const { conversation, isLoading, isError } = useConversation(conversationId);
  // Only make it max-height 88% on tablet to fit within the drawer
  const isTablet = useIsTablet();

  const {
    messages,
    isLoading: isLoadingMessages,
    isError: isErrorMessages,
  } = useConversationMessages(conversationId);
  // Only make it max-height 88% on tablet to fit within the drawer

  if (isError || isErrorMessages) {
    toast.error('Failed to load conversation. Please try again later.');
  }

  if (conversation === undefined || loggedInUser === undefined) {
    return null;
  }

  return (
    <div className={`flex flex-col h-full ${isTablet ? 'max-h-[97%]' : ''}`}>
      <ChatHeader
        conversation={conversation}
        loggedInUserId={loggedInUser?.id}
        onNavigateBack={() => onNavigateBack()}
        shouldShowSkeleton={isLoading}
      />
      <ChatBody
        messages={messages}
        conversation={conversation}
        loggedInUser={loggedInUser}
        shouldShowSkeleton={isLoadingMessages}
      />
      <ChatFooter isLoading={isLoading} />
    </div>
  );
}
