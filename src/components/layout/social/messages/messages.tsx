import { ChatOverview } from '@/components/layout/social/messages/overview/chat-overview.tsx';
import { Chat } from '@/components/layout/social/messages/chat/chat.tsx';

interface MessagesProps {
  activeConversationId: string | null;
  setActiveConversationId: (id: string | null) => void;
}

export function Messages({
  activeConversationId,
  setActiveConversationId,
}: MessagesProps) {
  function openChat(id: string) {
    console.log('openChat', id);
    setActiveConversationId(id);
  }

  if (activeConversationId) {
    console.log('render chat with ID:', activeConversationId);
    return (
      <Chat
        conversationId={activeConversationId}
        onNavigateBack={() => {
          setActiveConversationId(null);
        }}
      />
    );
  }

  console.log('render overview');
  return <ChatOverview onOpenChat={openChat} />;
}
