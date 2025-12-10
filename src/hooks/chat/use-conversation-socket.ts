import { useEffect, useState, useCallback } from 'react';
import type { Message } from '@/model/chat/message';
import type { ChatMessage } from '@/model/chat/chatMessage.ts';
import { useWebSocket } from '@/context/websockets';

export function useConversationSocket(
  conversationId: string,
  senderId: string
) {
  const { subscribe, publish, isConnected } = useWebSocket();
  const [wsMessages, setWsMessages] = useState<Message[]>([]);

  // Add WS message
  const addMessage = useCallback((msg: Message) => {
    setWsMessages(prev => {
      const next = [...prev, msg];
      next.sort(
        // sort by sentAt
        (a, b) => new Date(a.sentAt).getTime() - new Date(b.sentAt).getTime()
      );
      return next;
    });
  }, []);

  // Send message
  const sendMessage = useCallback(
    (content: string) => {
      console.log(
        'Sending message to conversation',
        conversationId,
        'with content:',
        content
      );
      publish<ChatMessage>(`/app/conversation.${conversationId}.send`, {
        content,
      });
    },
    [publish, conversationId, senderId]
  );

  // Subscribe from backend
  useEffect(() => {
    if (!isConnected) return;

    const sub = subscribe(`/topic/conversation.${conversationId}`, payload => {
      try {
        const receivedMessage: Message = JSON.parse(payload.body);
        addMessage(receivedMessage);
        console.log(receivedMessage);
      } catch (e) {
        console.error('Failed to parse message:', e);
      }
    });

    return () => {
      // console.log('[WS] Unsubscribing from conversation', conversationId);
      sub?.unsubscribe();
    };
  }, [isConnected, subscribe, conversationId, addMessage]);

  return { wsMessages, sendMessage, isConnected };
}
