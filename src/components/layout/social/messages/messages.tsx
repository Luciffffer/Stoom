import { useState } from 'react';
import { ChatOverview } from '@/components/layout/social/messages/overview/chat-overview.tsx';
import { Chat } from '@/components/layout/social/messages/chat/chat.tsx';

export function Messages() {
  const [conversationId, setConversationId] = useState<string | null>(null);

  function openChat(id: string) {
    console.log('openChat', id);
    setConversationId(id);
  }

  if (conversationId) {
    console.log('render chat with ID:', conversationId);
    return (
      <Chat
        conversationId={conversationId}
        onNavigateBack={() => {
          setConversationId(null);
        }}
      />
    );
  }

  console.log('render overview');
  return <ChatOverview onOpenChat={openChat} />;
}
